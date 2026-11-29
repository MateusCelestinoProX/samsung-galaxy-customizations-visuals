#!/usr/bin/env python3
"""
Theme Park Safe Cleanup Script
Preserves VantaPro and deletes temporary test items.
"""
import subprocess
import time
import xml.etree.ElementTree as ET

ADB_DEV = "192.168.15.22:5555"

def adb(cmd, timeout=20):
    full = f"adb -s {ADB_DEV} shell \"{cmd}\""
    res = subprocess.run(full, shell=True, capture_output=True, text=True, timeout=timeout)
    return res.stdout.strip()

def dump_themes():
    adb("uiautomator dump /sdcard/tp_dump_clean.xml")
    subprocess.run(f"adb -s {ADB_DEV} pull /sdcard/tp_dump_clean.xml /tmp/tp_dump_clean.xml", shell=True, capture_output=True)
    tree = ET.parse("/tmp/tp_dump_clean.xml")
    themes = []
    ignored = {"Theme", "Keyboard", "Quick panel", "Icon", "Volume panel", "Create new", "Theme Park", "Click + button to create new item."}
    for elem in tree.iter("node"):
        text = elem.get("text", "")
        if text and text not in ignored:
            themes.append(text)
    return themes

def delete_next_card():
    adb("input tap 720 740")
    time.sleep(0.8)
    adb("input tap 324 2908")
    time.sleep(1.2)

def main():
    print("=== [CLEANUP] Limpando temas redundantes no Theme Park ===")
    adb("am force-stop com.samsung.android.themedesigner")
    time.sleep(1.0)
    adb("am start -n com.samsung.android.themedesigner/.ui.view.SplashComposeActivity")
    time.sleep(2.5)
    adb("input tap 795 2920")
    time.sleep(1.5)

    while True:
        themes = dump_themes()
        candidates = [t for t in themes if t.startswith("Vanta") and t != "VantaPro"]
        if not candidates:
            print("Lista limpa! Apenas VantaPro preservado.")
            break
        print(f"Excluindo: {candidates[0]}")
        delete_next_card()
        time.sleep(1.0)

    adb("am force-stop com.samsung.android.themedesigner")
    adb("cmd statusbar collapse")

if __name__ == "__main__":
    main()
