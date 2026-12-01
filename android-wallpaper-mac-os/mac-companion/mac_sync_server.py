#!/usr/bin/env python3
"""
GlassWall Mac Bridge:
Monitors ~/Documents/wallpaper using stat(st_atime) without modifying file access times,
exposes the active macOS wallpaper over HTTP + Bonjour (_wallpaperglass._tcp) on port 8765,
and serves newly added images to the GlassWall Sync Android app.
"""

from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import unquote
import json
import mimetypes
import os
import plistlib
import socket
import struct
import subprocess
import sys
import time

WALLPAPER_DIR = os.path.expanduser("~/Documents/wallpaper")
INDEX_PLIST = os.path.expanduser("~/Library/Application Support/com.apple.wallpaper/Store/Index.plist")
PORT = int(os.environ.get("GLASSWALL_PORT", "8765"))
IMAGE_EXTS = {".jpg", ".jpeg", ".png", ".webp", ".heic"}


def list_wallpapers() -> list[str]:
    if not os.path.isdir(WALLPAPER_DIR):
        return []
    files = []
    for name in os.listdir(WALLPAPER_DIR):
        if name.startswith("."):
            continue
        ext = os.path.splitext(name)[1].lower()
        if ext in IMAGE_EXTS and os.path.isfile(os.path.join(WALLPAPER_DIR, name)):
            files.append(name)
    files.sort()
    return files


def detect_active_wallpaper() -> tuple[str, float]:
    """Returns (filename, atime_epoch) of the most recently accessed image by macOS WallpaperImageExtension."""
    best_name = ""
    best_atime = -1.0
    for name in list_wallpapers():
        fpath = os.path.join(WALLPAPER_DIR, name)
        try:
            st = os.stat(fpath)
            if st.st_atime > best_atime:
                best_atime = st.st_atime
                best_name = name
        except OSError:
            continue
    return best_name, best_atime


def read_mac_shuffle_interval() -> int:
    try:
        with open(INDEX_PLIST, "rb") as f:
            data = plistlib.load(f)
        shuffle = data.get("AllSpacesAndDisplays", {}).get("Desktop", {}).get("Content", {}).get("Shuffle", {})
        dur = shuffle.get("Duration")
        if isinstance(dur, list) and len(dur) == 2 and isinstance(dur[1], int):
            val = struct.unpack("<d", struct.pack("<Q", dur[1]))[0]
            if 10.0 <= val <= 86400.0:
                return int(round(val))
    except Exception:
        pass
    return 64


class BridgeHandler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, format: str, *args) -> None:
        return

    def _send_json(self, code: int, payload: dict) -> None:
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(raw)

    def do_GET(self) -> None:
        if self.path == "/api/status":
            files = list_wallpapers()
            current_file, atime = detect_active_wallpaper()
            self._send_json(
                200,
                {
                    "ok": True,
                    "mac_hostname": socket.gethostname().replace(".local", ""),
                    "current_file": current_file,
                    "updated_at": int(atime) if atime > 0 else int(time.time()),
                    "interval_seconds": read_mac_shuffle_interval(),
                    "total_files": len(files),
                    "wallpaper_dir": WALLPAPER_DIR,
                    "files": files,
                },
            )
            return

        if self.path.startswith("/api/wallpaper/"):
            rel = unquote(self.path[len("/api/wallpaper/"):])
            safe_name = os.path.basename(rel)
            if safe_name != rel or safe_name.startswith("."):
                self._send_json(400, {"ok": False, "error": "Invalid filename"})
                return
            fpath = os.path.join(WALLPAPER_DIR, safe_name)
            if not os.path.isfile(fpath):
                self._send_json(404, {"ok": False, "error": "Not found"})
                return
            mime, _ = mimetypes.guess_type(fpath)
            size = os.path.getsize(fpath)
            self.send_response(200)
            self.send_header("Content-Type", mime or "application/octet-stream")
            self.send_header("Content-Length", str(size))
            self.end_headers()
            with open(fpath, "rb") as f:
                while True:
                    chunk = f.read(65536)
                    if not chunk:
                        break
                    self.wfile.write(chunk)
            return

        self._send_json(404, {"ok": False, "error": "Not found"})

    def do_POST(self) -> None:
        if self.path == "/api/next":
            # Restarting WallpaperAgent rotates the native image-folder wallpaper while keeping user settings
            subprocess.run(["killall", "WallpaperAgent"], check=False)
            time.sleep(0.6)
            current_file, atime = detect_active_wallpaper()
            self._send_json(
                200,
                {
                    "ok": True,
                    "current_file": current_file,
                    "updated_at": int(atime) if atime > 0 else int(time.time()),
                },
            )
            return

        self._send_json(404, {"ok": False, "error": "Not found"})


def main() -> None:
    dnssd_proc = None
    try:
        dnssd_proc = subprocess.Popen(
            ["dns-sd", "-R", "GlassWall Mac Bridge", "_wallpaperglass._tcp", "local", str(PORT)],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
    except Exception:
        pass

    server = ThreadingHTTPServer(("0.0.0.0", PORT), BridgeHandler)
    print(f"GlassWall Mac Bridge listening on 0.0.0.0:{PORT} watching {WALLPAPER_DIR}", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
        if dnssd_proc is not None:
            dnssd_proc.terminate()


if __name__ == "__main__":
    main()
