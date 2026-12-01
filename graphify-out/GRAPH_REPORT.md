# Graph Report - samsung-galaxy-customizations-visuals  (2026-12-01)

## Corpus Check
- 42 files · ~26,337,741 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 916 nodes · 1851 edges · 56 communities (34 shown, 19 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4c006fff`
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
- WallpaperSyncService
- SyncCoordinator
- mac_sync_server.py
- WallpaperSyncWorker
- BootReceiver.kt
- gradlew
- webgl-backgrounds.js
- _
- U
- ar
- tn
- .z
- ks
- V
- .intersectMeshes
- pt
- K
- sr
- le
- it
- ke
- W
- en
- q
- .addAttribute
- As
- zt
- .copy
- .x
- .scale
- .update
- zs
- vt
- Fs
- gr
- St
- oe
- ue
- ji
- De
- .copy
- qi

## God Nodes (most connected - your core abstractions)
1. `_` - 208 edges
2. `requestAnimationFrame()` - 42 edges
3. `U` - 35 edges
4. `getOptimizedDPR()` - 34 edges
5. `V` - 33 edges
6. `WallpaperRepository` - 32 edges
7. `resize()` - 29 edges
8. `ks` - 25 edges
9. `tn` - 23 edges
10. `IconPackRepository` - 23 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `SyncCoordinator`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/sync/SyncCoordinator.kt
- `GlassWallApp` --references--> `WallpaperApplier`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/wallpaper/WallpaperApplier.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt
- `IconPackAutomationState` --references--> `IconPackEntry`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackAccessibilityService.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackModels.kt

## Import Cycles
- None detected.

## Communities (56 total, 19 thin omitted)

### Community 0 - "apply_vanta_pro.py"
Cohesion: 0.44
Nodes (7): adb_shell(), configure_all_targets(), main(), VantaPro Quick Panel Auto-Installer One UI 6.x / Android 14 Theme Park…, set_blur_zero(), set_color_for_target(), tap()

### Community 1 - "Arquitetura Técnica: VantaPro One UI Customization"
Cohesion: 0.25
Nodes (7): 1. Visão Geral do Sistema, 2. Pilha de Tecnologia e Injeção, 3. Desafio da Ilegibilidade e Solução Estrutural, 4. Dinâmica dos Toggles (Quick Settings), 5. Auditoria de Pixels em Tempo Real, Arquitetura Técnica: VantaPro One UI Customization, Mapeamento Preciso de Camadas:

### Community 2 - "Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)"
Cohesion: 0.14
Nodes (13): 1. `VantaPro` (Pure Super AMOLED + Neon Red Glow), 2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`), 3. `GlassWall Sync` (App Android Minimalista + 37 Shaders Binaural Pro + Ponte macOS + Icon Packs 12h), 📊 Auditoria Espectral de Pixels (Telemetria ao Vivo), 📸 Demonstração Visual (Amostragem em Hardware Real), Especificações de Design:, 📂 Estrutura do Repositório, Execução em 1 Clique: (+5 more)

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
Cohesion: 0.06
Nodes (50): BinauralShaderOption, BinauralShadersCatalog, AppSettings, MacStatus, SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL (+42 more)

### Community 8 - "apply_vanta_icons.py"
Cohesion: 0.70
Nodes (4): adb(), main(), VantaIcons Theme Park Automator Imports and applies Vanta Glass Icons to One UI…, tap()

### Community 9 - "IconPackRepository"
Cohesion: 0.08
Nodes (19): GlassWallApp, IconPackApplier, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings (+11 more)

### Community 10 - "IconPackAccessibilityService"
Cohesion: 0.24
Nodes (6): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationState, Context

### Community 11 - "WallpaperSyncService"
Cohesion: 0.26
Nodes (6): Intent, WallpaperSyncService, IBinder, Job, Notification, Service

### Community 12 - "SyncCoordinator"
Cohesion: 0.10
Nodes (18): CropMode, CENTER_CROP, SMART_WIDE, WallpaperTarget, BOTH, HOME, LOCK, IconPackRotationWorker (+10 more)

### Community 13 - "mac_sync_server.py"
Cohesion: 0.22
Nodes (9): apply_icon_pack_via_adb(), BridgeHandler, detect_active_wallpaper(), find_connected_adb_device(), list_wallpapers(), GlassWall Mac Bridge: Monitors ~/Documents/wallpaper using stat(st_atime)…, Returns (filename, atime_epoch) of the most recently accessed image by macOS…, read_mac_shuffle_interval() (+1 more)

### Community 14 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 15 - "BootReceiver.kt"
Cohesion: 0.53
Nodes (4): BootReceiver, Context, Intent, BroadcastReceiver

### Community 17 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 22 - "webgl-backgrounds.js"
Cohesion: 0.06
Nodes (60): buildStrandsPalette(), easePower2InOut(), getOptimizedDPR(), hexToRgb(), hexToRgbArr(), initAcidSquares(), initAntigravity(), initAurora() (+52 more)

### Community 23 - "_"
Cohesion: 0.04
Nodes (41): _, ae(), at, bs(), ce(), dt, Ei, Et (+33 more)

### Community 24 - "U"
Cohesion: 0.04
Nodes (19): ai(), ci(), di(), _e(), gi(), hi(), ii(), li() (+11 more)

### Community 25 - "ar"
Cohesion: 0.08
Nodes (7): ar, dr(), kt(), mr, pr(), Ut(), yr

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
Cohesion: 0.09
Nodes (11): be(), br, gt, K, kr, nr, rn, l() (+3 more)

### Community 33 - "sr"
Cohesion: 0.11
Nodes (12): he(), ki(), nn(), sr(), C(), et(), j(), L() (+4 more)

### Community 36 - "ke"
Cohesion: 0.21
Nodes (3): er, ke, we()

### Community 38 - "W"
Cohesion: 0.17
Nodes (4): Ds(), on, un, W

### Community 40 - "q"
Cohesion: 0.19
Nodes (4): p(), q, ze, zi()

### Community 42 - "As"
Cohesion: 0.20
Nodes (5): As(), ct(), fi(), ve, Vr()

### Community 44 - "zt"
Cohesion: 0.24
Nodes (4): Ie(), Ne(), or, zt

### Community 50 - ".update"
Cohesion: 0.15
Nodes (4): cs, is, rr, Ys()

### Community 51 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 52 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

## Knowledge Gaps
- **67 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+62 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 219 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `V`, `.intersectMeshes`, `pt`, `K`, `sr`, `le`, `it`, `ke`, `W`, `en`, `q`, `.addAttribute`, `As`, `zt`, `.copy`, `.x`, `.scale`, `.update`, `zs`, `vt`, `Fs`, `gr`, `St`, `oe`, `ue`, `ji`, `De`, `.copy`, `qi`?**
  _High betweenness centrality (0.375) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `De`, `sr`, `qi`, `K`, `zt`, `.copy`, `.scale`, `.update`, `webgl-backgrounds.js`, `_`, `ji`, `ar`, `.intersectMeshes`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Why does `ks` connect `ks` to `K`, `q`, `.x`, `webgl-backgrounds.js`, `_`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _67 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06406112253893623 - nodes in this community are weakly interconnected._
- **Should `IconPackRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.07692307692307693 - nodes in this community are weakly interconnected._