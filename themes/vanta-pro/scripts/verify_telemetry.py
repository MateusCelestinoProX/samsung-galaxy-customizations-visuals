#!/usr/bin/env python3
"""
Telemetry & Spectral Pixel Verifier for VantaPro
Connects via ADB, expands statusbar, takes screenshots and computes pixel statistics.
"""
import subprocess
import time
import sys
from PIL import Image

ADB_DEV = "192.168.15.22:5555"

def adb(cmd):
    full = f"adb -s {ADB_DEV} shell \"{cmd}\""
    return subprocess.run(full, shell=True, capture_output=True, text=True).stdout.strip()

def main():
    print(f"[AUDIT] Auditando pixels no dispositivo: {ADB_DEV}")
    adb("cmd statusbar expand-notifications")
    time.sleep(1.5)
    subprocess.run(f"adb -s {ADB_DEV} exec-out screencap -p > /tmp/audit_notif.png", shell=True)
    
    adb("cmd statusbar expand-settings")
    time.sleep(1.5)
    subprocess.run(f"adb -s {ADB_DEV} exec-out screencap -p > /tmp/audit_settings.png", shell=True)
    adb("cmd statusbar collapse")

    notif = Image.open("/tmp/audit_notif.png")
    settings = Image.open("/tmp/audit_settings.png")

    print("\n--- 1. Painel de Notificações ---")
    colors_notif = notif.getcolors(maxcolors=200000)
    colors_notif.sort(reverse=True)
    for count, col in colors_notif[:6]:
        pct = count * 100 / (notif.width * notif.height)
        print(f"  {col}: {count} px ({pct:.2f}%)")

    print("\n--- 2. Quick Settings Expandido ---")
    colors_set = settings.getcolors(maxcolors=200000)
    colors_set.sort(reverse=True)
    for count, col in colors_set[:6]:
        pct = count * 100 / (settings.width * settings.height)
        print(f"  {col}: {count} px ({pct:.2f}%)")

if __name__ == "__main__":
    main()
