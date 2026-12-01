# Graph Report - samsung-galaxy-customizations-visuals  (2026-12-01)

## Corpus Check
- 42 files · ~26,337,412 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 913 nodes · 1843 edges · 67 communities (41 shown, 23 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a7ef7420`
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
- MainActivity.kt
- apply_vanta_icons.py
- IconPackRepository
- WallpaperRepository
- WallpaperSyncService
- GlassWallApp
- mac_sync_server.py
- WallpaperSyncWorker
- BootReceiver.kt
- ResolutionFilter
- gradlew
- IconPackRotationWorker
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
- .update
- sr
- le
- it
- ke
- MacSyncClient
- W
- en
- q
- .addAttribute
- As
- l
- zt
- .copy
- .x
- .scale
- .getRenderList
- MainActivity
- rr
- zs
- vt
- Fs
- gr
- St
- SyncMode
- .constructor
- .draw
- oe
- BinauralShaderBackdrop.kt
- ue
- ji
- BinauralShadersCatalog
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

## Communities (67 total, 23 thin omitted)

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

### Community 7 - "MainActivity.kt"
Cohesion: 0.25
Nodes (23): GlassWallRoot(), AppleGlassBackdrop(), AppleGlassCard(), AppleGlassDock(), AppleGlassPillButton(), AppleGlassSurface(), AppleGlassSwitch(), DockTab (+15 more)

### Community 8 - "apply_vanta_icons.py"
Cohesion: 0.70
Nodes (4): adb(), main(), VantaIcons Theme Park Automator Imports and applies Vanta Glass Icons to One UI…, tap()

### Community 9 - "IconPackRepository"
Cohesion: 0.07
Nodes (21): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationState, Context, IconPackApplier, Result (+13 more)

### Community 10 - "WallpaperRepository"
Cohesion: 0.17
Nodes (7): AppSettings, WallpaperItem, Bitmap, StateFlow, WallpaperRepository, DeterministicSyncEngine, LruCache

### Community 11 - "WallpaperSyncService"
Cohesion: 0.26
Nodes (6): Intent, WallpaperSyncService, IBinder, Job, Notification, Service

### Community 12 - "GlassWallApp"
Cohesion: 0.12
Nodes (15): CropMode, CENTER_CROP, SMART_WIDE, WallpaperTarget, BOTH, HOME, LOCK, GlassWallApp (+7 more)

### Community 13 - "mac_sync_server.py"
Cohesion: 0.22
Nodes (9): apply_icon_pack_via_adb(), BridgeHandler, detect_active_wallpaper(), find_connected_adb_device(), list_wallpapers(), GlassWall Mac Bridge: Monitors ~/Documents/wallpaper using stat(st_atime)…, Returns (filename, atime_epoch) of the most recently accessed image by macOS…, read_mac_shuffle_interval() (+1 more)

### Community 14 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 15 - "BootReceiver.kt"
Cohesion: 0.53
Nodes (4): BootReceiver, Context, Intent, BroadcastReceiver

### Community 16 - "ResolutionFilter"
Cohesion: 0.40
Nodes (5): ResolutionFilter, ALL, HIGH_5K, STANDARD_4K, ULTRA_8K

### Community 17 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 21 - "IconPackRotationWorker"
Cohesion: 0.36
Nodes (4): IconPackRotationWorker, Context, CoroutineWorker, Result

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
Cohesion: 0.07
Nodes (5): Gs(), Hs(), qs(), Xs(), Ys()

### Community 30 - ".intersectMeshes"
Cohesion: 0.18
Nodes (3): cr, Ee(), ki()

### Community 31 - "pt"
Cohesion: 0.12
Nodes (7): bi(), _i(), pt, Se(), Si(), Ti(), vi()

### Community 32 - ".update"
Cohesion: 0.15
Nodes (4): br, cs, K, kr

### Community 33 - "sr"
Cohesion: 0.17
Nodes (9): nn(), sr(), C(), et(), j(), L(), N(), tt() (+1 more)

### Community 36 - "ke"
Cohesion: 0.19
Nodes (3): er, ke, we()

### Community 37 - "MacSyncClient"
Cohesion: 0.26
Nodes (3): MacStatus, MacSyncClient, NsdManager

### Community 38 - "W"
Cohesion: 0.17
Nodes (4): Ds(), on, un, W

### Community 40 - "q"
Cohesion: 0.21
Nodes (4): p(), q, ze, zi()

### Community 42 - "As"
Cohesion: 0.20
Nodes (5): As(), ct(), fi(), ve, Vr()

### Community 43 - "l"
Cohesion: 0.24
Nodes (6): be(), gt, rn, l(), h(), l()

### Community 44 - "zt"
Cohesion: 0.24
Nodes (4): Ie(), Ne(), or, zt

### Community 47 - ".scale"
Cohesion: 0.31
Nodes (3): he(), Lt, ur()

### Community 49 - "MainActivity"
Cohesion: 0.25
Nodes (4): Bundle, MainActivity, GlassWallTheme(), ComponentActivity

### Community 51 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 52 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

### Community 56 - "SyncMode"
Cohesion: 0.33
Nodes (6): SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL, SEQUENTIAL, ULTRA_HD_ONLY

## Knowledge Gaps
- **67 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+62 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 219 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **23 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `V`, `.intersectMeshes`, `pt`, `.update`, `sr`, `le`, `it`, `ke`, `W`, `en`, `q`, `.addAttribute`, `As`, `l`, `zt`, `.copy`, `.x`, `.scale`, `.getRenderList`, `rr`, `zs`, `vt`, `Fs`, `gr`, `St`, `.constructor`, `.draw`, `oe`, `ue`, `ji`, `De`, `.copy`, `qi`?**
  _High betweenness centrality (0.377) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `De`, `sr`, `qi`, `l`, `zt`, `.copy`, `.scale`, `webgl-backgrounds.js`, `_`, `ji`, `ar`, `.intersectMeshes`, `.constructor`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Why does `ks` connect `ks` to `.update`, `q`, `.x`, `.getRenderList`, `webgl-backgrounds.js`, `_`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _67 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `IconPackRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.07467532467532467 - nodes in this community are weakly interconnected._
- **Should `GlassWallApp` be split into smaller, more focused modules?**
  _Cohesion score 0.12183908045977011 - nodes in this community are weakly interconnected._