# Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)

Repositório oficial de engenharia visual e automação de temas customizados para a linha Samsung Galaxy (testado e validado em hardware real: **Samsung Galaxy S22 Ultra - SM-S908E**).

---

## 📸 Demonstração Visual (Amostragem em Hardware Real)

| Painel de Notificações (`VantaPro`) | Quick Settings Expandido (`VantaPro`) | One UI Home (`Vanta Glass Icons`) |
| :---: | :---: | :---: |
| ![Notificações](themes/vanta-pro/assets/notifications_vantapro_final.png) | ![Quick Settings](themes/vanta-pro/assets/settings_vantapro_final.png) | ![Home Icons](themes/vanta-pro/assets/home_icons_applied.png) |

---

## 💎 Temas Disponíveis

### 1. `VantaPro` (Pure Super AMOLED + Neon Red Glow)
O tema definitivo para telas Dynamic AMOLED 2X. Focado em consumo zero de energia para pixels pretos, contraste cirúrgico para leitura e acentos dinâmicos vibrantes.

#### Especificações de Design:
- **Fundo Global:** `#000000` (Preto Super AMOLED com 100% de desligamento de subpixels).
- **Desfoque (Blur Level):** Travado em **0% absoluto** (elimina artefatos translúcidos e vazamento de cores do papel de parede).
- **Tipografia das Notificações:**
  - Títulos e remetentes: **Branco Puro (`#FFFFFF`)** — Contraste máximo WCAG AAA (21:1).
  - Corpo da mensagem e metadados: **Prata Platina (`#CBD5E1`)** — Legibilidade cristalina e hierarquia visual perfeita.
- **Toggles Ativos (Wi-Fi, Bluetooth, Dados Móveis):**
  - Fundo do botão (Pílula): **Branco Puro (`#FFFFFF`)**.
  - Glifo / Símbolo interno: **Vermelho Neon Vibrante (`#FF0033`)**.
- **Toggles Inativos (Desligados):**
  - Fundo do botão (Pílula): **Preto Super AMOLED (`#000000`)** (círculos cinzas indesejados completamente eliminados).
  - Glifo / Símbolo interno: **Branco Puro (`#FFFFFF`)**.
- **Barra de Brilho:** Destaque em **Vermelho Neon (`#FF0033`)**.

---

### 2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`)
- **Vanta Glass Icons (`com.vantablack.glass.iconpack`):** Ícones em vidro preto translúcido AMOLED com glifos brancos e acentos vermelhos, compilados nativamente no Good Lock Theme Park para o One UI Home Launcher.
- **ReVanced Icon Pack Studio (`ginlemon.iconpackstudio`):** Integrado via ReVanced Manager Plus com desbloqueio total de recursos avançados, catálogo comunitário e estúdio de criação para icon packs temáticos (Cyber Neon Red, Amoled Minimal).
- **Fallback / Uniformização:** Ícones sem suporte direto assumem bandeja Super AMOLED com recorte squircle e glifo centralizado.

---

### 3. `GlassWall Sync` (App Android Minimalista + 37 Shaders Binaural Pro + Miniaturas Fixas + Eco)
Aplicativo nativo Kotlin + Jetpack Compose (`com.mateus.glasswallsync`, v2.3.0) otimizado para máxima economia de recursos no macOS e Android:

- **Tela `Miniaturas` (Grade 3×N com Cache WebP em Disco):** Todas as 79 miniaturas carregadas com cache `RGB_565` em disco (`<2 MB` total, decodificação limitada a 2 workers), permitindo seleção manual em 1 toque que **fixa imediatamente** o papel de parede em `Modo Manual` (parando o serviço de rotação em 2º plano -> `0%` CPU/bateria).
- **Estabilidade Zero-Glitch & Transição Suave:** Aplicação atômica única via `WallpaperManager` na resolução nativa (`1440×3088`) sem flicker de SystemUI, combinada com crossfade suave de `750ms` na UI e transição suave `0.65s` entre shaders WebGL (`shader_host.html`).
- **Economia no macOS & Android:** Ponte `mac_sync_server.py` usa `os.scandir()` + cache de `5s` + `ETag` (`304 Not Modified`), `NsdManager` é encerrado após descoberta ou fora do modo Mac, e os 37 shaders do Binaural Pro pausam em `ACTION_SCREEN_OFF` / `onPause()` / modal aberto.
- **APK Compilado no Repositório:** `android-wallpaper-mac-os/release/GlassWallSync-v2.3.0.apk` (rastreado via Git LFS).
- **Modos de Wallpaper Flexíveis:**
  - `Sincronizado ao Mac` (espelha ao vivo a tela do macOS via ponte Python + Bonjour `_wallpaperglass._tcp` na porta `8765`, com fallback autônomo).
  - `Sequencial (1 → 79)` (avança em ordem contínua preservando progresso).
  - `Aleatório Dinâmico` (rotação sem repetição imediata).
  - `Curadoria 5K / 8K / 10K` (somente mídias ultra-HD) e `Manual`.
- **Rotação Automática de Icon Packs a cada 12h:** Descobre pacotes instalados (`Icon Pack Studio`, `Vanta Glass Icons`, `Samsung Themes`, `Good Lock Theme Park`), permite cadastrar perfis salvos e rotaciona via `WorkManager` a cada **12h** (sequencial ou aleatório), aplicando via Ponte Mac ADB, `IconPackAccessibilityService` no dispositivo ou notificação direta.
- **Motor Anti-OOM:** Decodificação adaptativa em `ARGB_8888` para `1440×3088` (Tela Inicial, Bloqueio ou Ambas), suportando inclusive imagens 8K/10K (`10800×7200`).
- **Localização:** `android-wallpaper-mac-os/` (código-fonte Android completo, manifesto, 79 mídias e `mac-companion/`).

```bash
# Iniciar ponte macOS (porta 8765 + Bonjour)
python3 android-wallpaper-mac-os/mac-companion/mac_sync_server.py

# Compilar APK Debug
cd android-wallpaper-mac-os && ./gradlew assembleDebug
```

---

## 📊 Auditoria Espectral de Pixels (Telemetria ao Vivo)

Dados obtidos diretamente do `com.android.systemui` do Galaxy S22 Ultra via amostragem de tela 1440x3088:

```
=== PAINEL DE NOTIFICAÇÕES (VantaPro) ===
  #000000 (Preto Super AMOLED): 3.296.447 px (74.13%)
  #FFFFFF (Tipografia Nítida):    895.976 px (20.15%)
  #262626 (Bordas Sutis):         120.849 px  (2.72%)
  #FF0033 (Acentos Vermelhos):     40.355 px  (0.91%)
  #CBD5E1 (Subtextos Platina):     11.318 px  (0.25%)

=== QUICK SETTINGS EXPANDIDO (VantaPro) ===
  #000000 (Preto Super AMOLED): 4.087.033 px (91.91%)
  #383838 (Divisores):            106.851 px  (2.40%)
  #FFFFFF (Pílulas Ativas/Glifos): 94.444 px  (2.12%)
  #FF0033 (Glifos Ativos/Slider):  45.380 px  (1.02%)
```

---

## 🛠️ Instalação e Automação

### Pré-requisitos:
1. Dispositivo Samsung Galaxy com **Android 14 / One UI 6.x**.
2. App oficial **Good Lock Theme Park** (`com.samsung.android.themedesigner`) instalado.
3. Conexão ADB ativa (USB, Wireless ADB ou Tailscale VPN).

### Execução em 1 Clique:
```bash
# Aplicar o tema VantaPro automaticamente via ADB
python3 themes/vanta-pro/scripts/apply_vanta_pro.py

# Verificar auditoria espectral de pixels
python3 themes/vanta-pro/scripts/verify_telemetry.py

# Limpar temas temporários mantendo apenas o VantaPro
python3 themes/vanta-pro/scripts/cleanup_themes.py
```

---

## 📂 Estrutura do Repositório

```
samsung-galaxy-customizations-visuals/
├── README.md                              # Documentação mestre completa
├── .gitignore
├── .gitattributes                         # Git LFS para assets > 100 MB
├── android-wallpaper-mac-os/              # App Android GlassWall Sync + 79 wallpapers UHD + ponte macOS
│   ├── app/src/main/assets/wallpapers/    # 79 papéis de parede originais embutidos
│   ├── app/src/main/java/                 # UI Apple Liquid Glass (Compose) + Sync Engine
│   └── mac-companion/                     # Ponte HTTP + Bonjour para sincronização ao vivo com macOS
├── system-improvements/                   # Melhorias de sistema, botões, gestos e atalhos (One UI + Good Lock)
│   └── side-button-and-back-tap-gestures/ # Botão lateral 2x (Câmera), Back-Tap 3x (Gemini) e gesto diagonal off
└── themes/
    └── vanta-pro/
        ├── vanta_pro_config.json          # Especificação JSON completa do tema
        ├── palette.json                   # Paleta hex de cores sincronizada
        ├── docs/
        │   ├── ARCHITECTURE.md            # Arquitetura de injeção OMS/SystemUI
        │   └── COORDINATES_MAP.md         # Mapeamento milimétrico de coordenadas
        ├── scripts/
        │   ├── apply_vanta_pro.py         # Instalador autônomo via ADB
        │   ├── apply_vanta_icons.py       # Compilador e aplicador de ícones
        │   ├── verify_telemetry.py        # Auditor espectral de contraste
        │   └── cleanup_themes.py          # Limpeza segura de temas temporários
        └── assets/
            ├── notifications_vantapro_final.png
            ├── settings_vantapro_final.png
            ├── home_icons_applied.png
            ├── theme_park_icons_ui.png
            └── revanced_icon_pack_studio.png
```

---

## 🔒 Segurança e Integridade
- **Zero Root:** Opera 100% sobre APIs oficiais de Runtime Resource Overlay (RRO) da Samsung.
- **Proteção da Galaxy Store:** O processo de limpeza afeta exclusivamente temas criados dentro do Theme Park; temas oficiais adquiridos na Galaxy Themes Store permanecem intactos.
- **Persistência no Sistema:** Configurações de backup exportadas em `/sdcard/Documents/VantaThemeBackup/vanta_pro_config.json`.
