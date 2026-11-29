#!/usr/bin/env python3
"""
VantaIcons Theme Park Automator
Imports and applies Vanta Glass Icons to One UI Home.
"""
import subprocess
import time
import sys

ADB_DEV = "192.168.15.22:5555"

def adb(cmd, timeout=30):
    full = f"adb -s {ADB_DEV} shell \"{cmd}\""
    res = subprocess.run(full, shell=True, capture_output=True, text=True, timeout=timeout)
    return res.stdout.strip()

def tap(x, y, delay=0.5):
    adb(f"input tap {x} {y}")
    time.sleep(delay)

def main():
    print("=== [ETAPA 1/7] ABRINDO ABA ICON NO THEME PARK ===")
    adb("am force-stop com.samsung.android.themedesigner")
    time.sleep(1.0)
    adb("am start -n com.samsung.android.themedesigner/.ui.view.SplashComposeActivity")
    time.sleep(2.5)
    tap(1126, 2954, delay=1.5) # Icon tab

    print("=== [ETAPA 2/7] INICIANDO CRIAÇÃO DE PACOTE DE ÍCONES ===")
    tap(793, 2703, delay=2.0)  # Create new
    tap(382, 2785, delay=1.0)  # Current wallpaper
    tap(793, 2965, delay=2.0)  # Next
    tap(1035, 2983, delay=2.5) # Concluído (cropper)

    print("=== [ETAPA 3/7] SELECIONANDO PACOTE VANTA GLASS ICONS ===")
    tap(1173, 2960, delay=1.2) # Icon sub-tab
    tap(247, 2670, delay=1.5)  # Iconpack button
    
    # Scroll to Third Party Icon Packs
    adb("input swipe 720 2000 720 700 400")
    time.sleep(1.2)
    tap(240, 2750, delay=5.0)  # Vanta Glass Icons thumbnail

    print("=== [ETAPA 4/7] SALVANDO E COMPILANDO: VantaIcons ===")
    tap(1350, 220, delay=1.5)  # Save button
    save_cmd = (
        "input tap 720 2513 && input keyevent 123 && "
        "for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16; do input keyevent 67; done && "
        "input text VantaIcons && input keyevent 4 && sleep 0.8 && "
        "input tap 1017 2908"
    )
    adb(save_cmd)
    print("  -> Compilando overlay de ícones (aguardando 18s)...")
    time.sleep(18.0)

    print("=== [ETAPA 5/7] APLICANDO VantaIcons NA ONE UI HOME ===")
    tap(253, 740, delay=1.5)   # Click card #1
    tap(1116, 2908, delay=14.0) # Click Apply button

    print("=== [ETAPA 6/7] RETORNANDO À TELA INICIAL ===")
    adb("input keyevent 3")
    time.sleep(1.5)
    adb("am force-stop com.samsung.android.themedesigner")
    print("=== PACOTE DE ÍCONES VantaIcons APLICADO COM SUCESSO! ===")

if __name__ == "__main__":
    main()
