#!/usr/bin/env python3
"""
VantaPro Quick Panel Auto-Installer
One UI 6.x / Android 14 Theme Park Automator
Applies:
- Inactive toggles: Super AMOLED Black (#000000)
- Active toggles: Pure White Background (#FFFFFF) + Glow Neon Red Icon (#FF0033)
- Notifications: Pure AMOLED Black (#000000) with Crisp White (#FFFFFF) & Silver (#CBD5E1) text
- Blur Level: 0% locked
"""
import subprocess
import time
import sys

def get_target_device():
    candidates = ["192.168.15.22:5555", "100.107.180.88:5555"]
    for dev in candidates:
        res = subprocess.run(f"adb -s {dev} shell getprop ro.product.model", shell=True, capture_output=True, text=True)
        if "SM-S908E" in res.stdout:
            return dev
    res = subprocess.run("adb devices -l", shell=True, capture_output=True, text=True)
    for line in res.stdout.strip().split("\n"):
        if "SM_S908E" in line or "SM-S908E" in line:
            return line.split()[0]
    return "192.168.15.22:5555"

ADB_DEV = get_target_device()
print(f"[ADB] Alvo selecionado: {ADB_DEV}")

def adb_shell(cmd, timeout=30):
    full = f"adb -s {ADB_DEV} shell \"{cmd}\""
    res = subprocess.run(full, shell=True, capture_output=True, text=True, timeout=timeout)
    return res.stdout.strip()

def tap(x, y, delay=0.5):
    adb_shell(f"input tap {x} {y}")
    time.sleep(delay)

def set_blur_zero():
    adb_shell("input swipe 1250 2956 70 2956 500")
    time.sleep(0.4)

def set_color_for_target(cx, cy, hex_code, desc=""):
    print(f"  -> [{desc}] ({cx}, {cy}) -> #{hex_code}")
    cmd = (
        f"input tap {cx} {cy} && sleep 0.6 && "
        f"input tap 1027 1063 && input keyevent 123 && "
        f"for i in 1 2 3 4 5 6 7 8 9 10 11 12; do input keyevent 67; done && "
        f"input text {hex_code} && input keyevent 4 && sleep 0.8 && "
        f"input tap 1017 2953"
    )
    adb_shell(cmd)
    time.sleep(0.6)

def configure_all_targets():
    targets = [
        (770, 822,   "000000", "Main Background (Pure AMOLED Black)"),
        (827, 766,   "000000", "Top Header / Time Bar (Pure Black)"),
        (522, 1682,  "000000", "Notification Card BG (Pure Black)"),
        (919, 1586,  "FFFFFF", "Notification Title / Main Text (Crisp White)"),
        (373, 1969,  "CBD5E1", "Notification Subtext / Description (Soft Silver)"),
        (398, 1108,  "FFFFFF", "Active Toggle Pill (Pure White Background)"),
        (373, 917,   "FF0033", "Active Toggle Icon (Vibrant Neon Red Glow)"),
        (1093, 1108, "000000", "Inactive Toggle Pill (Super AMOLED Black Background)"),
        (1058, 917,  "FFFFFF", "Inactive Toggle Icon (Crisp White Glyph)"),
        (572, 1252,  "FF0033", "Brightness Slider (Glow Neon Red)")
    ]
    for x, y, code, desc in targets:
        set_color_for_target(x, y, code, desc)

def main():
    theme_name = "VantaPro"
    print("=== [ETAPA 1/8] REINICIALIZANDO THEME PARK ===")
    adb_shell("am force-stop com.samsung.android.themedesigner")
    time.sleep(1.0)
    adb_shell("am start -n com.samsung.android.themedesigner/.ui.view.SplashComposeActivity")
    time.sleep(2.5)

    print("=== [ETAPA 2/8] NAVEGANDO PARA QUICK PANEL > CRIAR NOVO ===")
    tap(795, 2920, delay=1.5)  # Quick panel tab
    tap(793, 2703, delay=2.5)  # Create new button

    print("=== [ETAPA 3/8] TRAVANDO BLUR EM 0% ===")
    set_blur_zero()

    print("\n=== [ETAPA 4/8] CONFIGURANDO PALETA DAY MODE ===")
    configure_all_targets()

    print("\n=== [ETAPA 5/8] SINCRONIZANDO NIGHT MODE (SOL/LUA) ===")
    tap(1170, 220, delay=1.5)  # Switch mode
    set_blur_zero()
    configure_all_targets()

    print(f"\n=== [ETAPA 6/8] SALVANDO E COMPILANDO TEMA: {theme_name} ===")
    tap(1350, 220, delay=1.2)  # Save button
    save_cmd = (
        "input tap 720 2513 && input keyevent 123 && "
        "for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20; do input keyevent 67; done && "
        f"input text {theme_name} && input keyevent 4 && sleep 0.8 && "
        "input tap 1017 2908"
    )
    adb_shell(save_cmd)
    print("  -> Compilando assets do tema (aguardando 15s)...")
    time.sleep(15.0)

    print(f"\n=== [ETAPA 7/8] SELECIONANDO E APLICANDO {theme_name} ===")
    tap(253, 740, delay=1.5)   # Click first card
    tap(1017, 2908, delay=14.0) # Click Apply button

    print("\n=== [ETAPA 8/8] ATIVANDO NIGHT MODE NO SISTEMA & FINALIZANDO ===")
    adb_shell("cmd uimode night yes")
    adb_shell("cmd statusbar collapse")
    adb_shell("am force-stop com.samsung.android.themedesigner")
    print(f"=== TEMA {theme_name} APLICADO COM SUCESSO! ===")

if __name__ == "__main__":
    main()
