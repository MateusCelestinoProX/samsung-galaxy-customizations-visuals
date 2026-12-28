# Graph Report - samsung-galaxy-customizations-visuals  (2026-12-17)

## Corpus Check
- 46 files · ~26,344,083 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 993 nodes · 2099 edges · 58 communities (37 shown, 18 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c6d4011a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- apply_vanta_pro.py
- Arquitetura Técnica: VantaPro One UI Customization
- Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)
- cleanup_themes.py
- Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)
- verify_telemetry.py
- MainActivity.java
- WallpaperRepository
- apply_vanta_icons.py
- IconPackRepository
- IconPackAccessibilityService
- GlassEngine
- GlassWallApp
- mac_sync_server.py
- WallpaperSyncWorker
- .multiply
- l
- gradlew
- .computeFrenetFrames
- webgl-backgrounds.js
- _
- U
- ar
- tn
- .z
- ks
- V
- .sub
- pt
- K
- sr
- le
- it
- ke
- .update
- W
- en
- q
- .addAttribute
- As
- De
- zt
- .draw
- .x
- .copy
- System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal
- qi
- zs
- vt
- Fs
- gr
- .copy
- oe
- ue
- ji

## God Nodes (most connected - your core abstractions)
1. `_` - 208 edges
2. `requestAnimationFrame()` - 43 edges
3. `cancelAnimationFrame()` - 38 edges
4. `getOptimizedDPR()` - 36 edges
5. `U` - 35 edges
6. `V` - 33 edges
7. `WallpaperRepository` - 33 edges
8. `resize()` - 29 edges
9. `WallpaperItem` - 28 edges
10. `IconPackAccessibilityService` - 26 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallApp` --references--> `MacSyncClient`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/sync/MacSyncClient.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt

## Import Cycles
- None detected.

## Communities (58 total, 18 thin omitted)

### Community 0 - "apply_vanta_pro.py"
Cohesion: 0.44
Nodes (7): adb_shell(), configure_all_targets(), main(), VantaPro Quick Panel Auto-Installer One UI 6.x / Android 14 Theme Park…, set_blur_zero(), set_color_for_target(), tap()

### Community 1 - "Arquitetura Técnica: VantaPro One UI Customization"
Cohesion: 0.25
Nodes (7): 1. Visão Geral do Sistema, 2. Pilha de Tecnologia e Injeção, 3. Desafio da Ilegibilidade e Solução Estrutural, 4. Dinâmica dos Toggles (Quick Settings), 5. Auditoria de Pixels em Tempo Real, Arquitetura Técnica: VantaPro One UI Customization, Mapeamento Preciso de Camadas:

### Community 2 - "Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)"
Cohesion: 0.14
Nodes (13): 1. `VantaPro` (Pure Super AMOLED + Neon Red Glow), 2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`), 3. `GlassWall Sync` (App Android Minimalista + 37 Shaders Binaural Pro + Miniaturas Fixas + Eco), 📊 Auditoria Espectral de Pixels (Telemetria ao Vivo), 📸 Demonstração Visual (Amostragem em Hardware Real), Especificações de Design:, 📂 Estrutura do Repositório, Execução em 1 Clique: (+5 more)

### Community 3 - "cleanup_themes.py"
Cohesion: 0.67
Nodes (5): adb(), delete_next_card(), dump_themes(), main(), Theme Park Safe Cleanup Script Preserves VantaPro and deletes temporary test…

### Community 4 - "Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)"
Cohesion: 0.40
Nodes (4): 1. Navegação Principal, 2. Seletor de Cores (Color Picker Dialog), 3. Elementos do Quick Panel (Paleta VantaPro), Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)

### Community 5 - "verify_telemetry.py"
Cohesion: 0.67
Nodes (3): adb(), main(), Telemetry & Spectral Pixel Verifier for VantaPro Connects via ADB, expands…

### Community 6 - "MainActivity.java"
Cohesion: 0.47
Nodes (4): android.app.Activity, android.os.Bundle, Override, MainActivity

### Community 7 - "WallpaperRepository"
Cohesion: 0.05
Nodes (55): BinauralShaderOption, BinauralShadersCatalog, AppSettings, MacStatus, SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL (+47 more)

### Community 8 - "apply_vanta_icons.py"
Cohesion: 0.70
Nodes (4): adb(), main(), VantaIcons Theme Park Automator Imports and applies Vanta Glass Icons to One UI…, tap()

### Community 9 - "IconPackRepository"
Cohesion: 0.10
Nodes (16): IconPackApplier, Intent, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings (+8 more)

### Community 10 - "IconPackAccessibilityService"
Cohesion: 0.15
Nodes (10): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationMode, APPLY, SCAN, IconPackAutomationState (+2 more)

### Community 11 - "GlassEngine"
Cohesion: 0.16
Nodes (10): GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Canvas, Engine, FrameCallback, Job (+2 more)

### Community 12 - "GlassWallApp"
Cohesion: 0.06
Nodes (33): CropMode, CENTER_CROP, SMART_WIDE, WallpaperTarget, BOTH, HOME, LOCK, GlassWallApp (+25 more)

### Community 13 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval(), BaseHTTPRequestHandler

### Community 14 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 16 - "l"
Cohesion: 0.27
Nodes (6): be(), gt, nn(), l(), h(), l()

### Community 17 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 22 - "webgl-backgrounds.js"
Cohesion: 0.07
Nodes (65): activeRafHandles, buildStrandsPalette(), cancelAnimationFrame(), easePower2InOut(), flushPendingResumeCallbacks(), getOptimizedDPR(), hexToRgb(), hexToRgbArr() (+57 more)

### Community 23 - "_"
Cohesion: 0.04
Nodes (44): _, ae(), at, bs(), ce(), dr(), dt, Ee() (+36 more)

### Community 24 - "U"
Cohesion: 0.05
Nodes (17): ai(), ci(), di(), gi(), hi(), ii(), li(), mi() (+9 more)

### Community 25 - "ar"
Cohesion: 0.09
Nodes (5): ar, kt(), mr, Ut(), yr

### Community 26 - "tn"
Cohesion: 0.11
Nodes (9): fr(), A(), E(), m(), v(), ns(), tn, tr (+1 more)

### Community 27 - ".z"
Cohesion: 0.08
Nodes (4): Gs(), Hs(), qs(), Xs()

### Community 31 - "pt"
Cohesion: 0.12
Nodes (7): bi(), _i(), pt, Se(), Si(), Ti(), vi()

### Community 32 - "K"
Cohesion: 0.13
Nodes (5): br, K, kr, nr, zr

### Community 33 - "sr"
Cohesion: 0.23
Nodes (7): sr(), C(), et(), L(), N(), tt(), xs()

### Community 35 - "it"
Cohesion: 0.15
Nodes (3): Ds(), it, St

### Community 36 - "ke"
Cohesion: 0.17
Nodes (4): er, ke, we(), ye()

### Community 37 - ".update"
Cohesion: 0.18
Nodes (4): cs, is, rr, Ys()

### Community 38 - "W"
Cohesion: 0.20
Nodes (4): on, rn, un, W

### Community 40 - "q"
Cohesion: 0.19
Nodes (4): p(), q, ze, zi()

### Community 42 - "As"
Cohesion: 0.20
Nodes (5): As(), ct(), fi(), ve, Vr()

### Community 44 - "zt"
Cohesion: 0.24
Nodes (4): Ie(), Ne(), or, zt

### Community 47 - ".copy"
Cohesion: 0.22
Nodes (3): he(), Ot, j()

### Community 48 - "System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal"
Cohesion: 0.22
Nodes (8): 1. Botão Lateral (`KEY_PRESS_DOUBLE` / `KEYCODE_POWER`), 2. Toque na Traseira — 3 Toques Fortes (`RegiStar > Back-Tap action`), 3. Desativação do Gesto Diagonal de Assistente, 🛠️ Comandos Úteis de Auditoria (ADB), 🔧 Detalhes Técnicos da Implementação, 📋 Estado Final Configurado, 🧠 Limitações de Arquitetura Descobertas (Android 14 / One UI 6.1 sem Root), System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal

### Community 51 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 52 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

## Knowledge Gaps
- **78 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+73 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 236 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `.multiply`, `l`, `.computeFrenetFrames`, `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `V`, `.sub`, `pt`, `K`, `sr`, `le`, `it`, `ke`, `.update`, `W`, `en`, `q`, `.addAttribute`, `As`, `De`, `zt`, `.draw`, `.x`, `.copy`, `qi`, `zs`, `vt`, `Fs`, `gr`, `.copy`, `oe`, `ue`, `ji`?**
  _High betweenness centrality (0.323) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `sr`, `.update`, `De`, `zt`, `.copy`, `l`, `qi`, `.computeFrenetFrames`, `webgl-backgrounds.js`, `_`, `ji`, `.sub`?**
  _High betweenness centrality (0.030) - this node is a cross-community bridge._
- **Why does `GlassWallApp` connect `GlassWallApp` to `WallpaperRepository`, `IconPackRepository`, `IconPackAccessibilityService`, `GlassEngine`, `WallpaperSyncWorker`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _78 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05412371134020619 - nodes in this community are weakly interconnected._
- **Should `IconPackRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.10077519379844961 - nodes in this community are weakly interconnected._