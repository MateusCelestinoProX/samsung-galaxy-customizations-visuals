# Graph Report - samsung-galaxy-customizations-visuals  (2026-12-27)

## Corpus Check
- 46 files · ~26,345,266 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1009 nodes · 2168 edges · 63 communities (38 shown, 22 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `325274e4`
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
- .constructor
- gradlew
- .intersectMeshes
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
- ct
- De
- zt
- .draw
- .x
- .copy
- System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal
- qi
- .getRenderList
- zs
- vt
- Fs
- gr
- .copy
- .addFrustumCull
- .constructor
- ResolutionFilter
- oe
- BinauralShaderBackdrop.kt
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
8. `GlassEngine` - 33 edges
9. `resize()` - 29 edges
10. `WallpaperItem` - 29 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallApp` --references--> `MacSyncClient`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/sync/MacSyncClient.kt
- `GlassWallApp` --references--> `WallpaperApplier`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/wallpaper/WallpaperApplier.kt

## Import Cycles
- None detected.

## Communities (63 total, 22 thin omitted)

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
Nodes (58): BinauralShaderOption, BinauralShadersCatalog, AppSettings, CropMode, CENTER_CROP, SMART_WIDE, MacStatus, SyncMode (+50 more)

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
Cohesion: 0.14
Nodes (11): GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Canvas, Configuration, Engine, FrameCallback (+3 more)

### Community 12 - "GlassWallApp"
Cohesion: 0.08
Nodes (23): GlassWallApp, BroadcastReceiver, Context, Intent, IconPackAlarmReceiver, Context, Intent, PendingIntent (+15 more)

### Community 13 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval(), BaseHTTPRequestHandler

### Community 14 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 16 - ".constructor"
Cohesion: 0.18
Nodes (8): be(), gt, nn(), rn, l(), xn, h(), l()

### Community 17 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 22 - "webgl-backgrounds.js"
Cohesion: 0.07
Nodes (65): activeRafHandles, buildStrandsPalette(), cancelAnimationFrame(), easePower2InOut(), flushPendingResumeCallbacks(), getOptimizedDPR(), hexToRgb(), hexToRgbArr() (+57 more)

### Community 23 - "_"
Cohesion: 0.04
Nodes (41): _, ae(), at, bs(), ce(), dt, Ei, Et (+33 more)

### Community 24 - "U"
Cohesion: 0.05
Nodes (17): ai(), ci(), di(), gi(), hi(), ii(), li(), mi() (+9 more)

### Community 25 - "ar"
Cohesion: 0.08
Nodes (7): ar, dr(), kt(), mr, pr(), Ut(), yr

### Community 26 - "tn"
Cohesion: 0.14
Nodes (7): fr(), A(), E(), m(), p(), ns(), tn

### Community 27 - ".z"
Cohesion: 0.08
Nodes (4): Gs(), Hs(), qs(), Xs()

### Community 31 - "pt"
Cohesion: 0.10
Nodes (8): bi(), _i(), pt, Se(), Si(), Ti(), vi(), zi()

### Community 32 - "K"
Cohesion: 0.21
Nodes (3): br, K, kr

### Community 33 - "sr"
Cohesion: 0.19
Nodes (8): sr(), C(), et(), j(), L(), N(), tt(), xs()

### Community 36 - "ke"
Cohesion: 0.17
Nodes (3): er, ke, we()

### Community 37 - ".update"
Cohesion: 0.16
Nodes (4): cs, is, rr, Ys()

### Community 38 - "W"
Cohesion: 0.25
Nodes (3): on, un, W

### Community 42 - "ct"
Cohesion: 0.29
Nodes (3): ct(), fi(), ve

### Community 44 - "zt"
Cohesion: 0.24
Nodes (4): Ie(), Ne(), or, zt

### Community 47 - ".copy"
Cohesion: 0.14
Nodes (5): he(), Lt, Ot, ur(), ye()

### Community 48 - "System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal"
Cohesion: 0.22
Nodes (8): 1. Botão Lateral (`KEY_PRESS_DOUBLE` / `KEYCODE_POWER`), 2. Toque na Traseira — 3 Toques Fortes (`RegiStar > Back-Tap action`), 3. Desativação do Gesto Diagonal de Assistente, 🛠️ Comandos Úteis de Auditoria (ADB), 🔧 Detalhes Técnicos da Implementação, 📋 Estado Final Configurado, 🧠 Limitações de Arquitetura Descobertas (Android 14 / One UI 6.1 sem Root), System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal

### Community 51 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 52 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

### Community 54 - "gr"
Cohesion: 0.29
Nodes (3): As(), gr, Vr()

### Community 57 - ".constructor"
Cohesion: 0.40
Nodes (3): v(), tr, R()

### Community 58 - "ResolutionFilter"
Cohesion: 0.40
Nodes (5): ResolutionFilter, ALL, HIGH_5K, STANDARD_4K, ULTRA_8K

## Knowledge Gaps
- **78 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+73 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 235 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **22 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `.multiply`, `.constructor`, `.intersectMeshes`, `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `V`, `.sub`, `pt`, `K`, `sr`, `le`, `it`, `ke`, `.update`, `W`, `en`, `q`, `.addAttribute`, `ct`, `De`, `zt`, `.draw`, `.x`, `.copy`, `qi`, `.getRenderList`, `zs`, `vt`, `Fs`, `gr`, `.copy`, `.addFrustumCull`, `.constructor`, `oe`, `ue`, `ji`?**
  _High betweenness centrality (0.314) - this node is a cross-community bridge._
- **Why does `ks` connect `ks` to `K`, `q`, `.x`, `.getRenderList`, `webgl-backgrounds.js`, `_`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `sr`, `.update`, `De`, `zt`, `.copy`, `.constructor`, `qi`, `.sub`, `.intersectMeshes`, `webgl-backgrounds.js`, `_`, `ar`, `ji`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _78 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05128205128205128 - nodes in this community are weakly interconnected._
- **Should `IconPackRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.10077519379844961 - nodes in this community are weakly interconnected._