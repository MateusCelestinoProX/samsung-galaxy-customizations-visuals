# Graph Report - samsung-galaxy-customizations-visuals  (2026-12-01)

## Corpus Check
- 38 files · ~26,292,560 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 279 nodes · 582 edges · 23 communities
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4fae0721`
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
- SyncCoordinator
- IconPackAccessibilityService

## God Nodes (most connected - your core abstractions)
1. `WallpaperRepository` - 33 edges
2. `WallpaperItem` - 23 edges
3. `IconPackRepository` - 23 edges
4. `IconPackEntry` - 19 edges
5. `AppleGlassSurface()` - 15 edges
6. `GlassWallApp` - 14 edges
7. `MacSyncClient` - 14 edges
8. `AppleGlassPillButton()` - 13 edges
9. `GlassWallRoot()` - 12 edges
10. `SyncCoordinator` - 12 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallApp` --references--> `SyncCoordinator`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/sync/SyncCoordinator.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → android-wallpaper-mac-os/app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt

## Import Cycles
- None detected.

## Communities (23 total, 0 thin omitted)

### Community 0 - "apply_vanta_pro.py"
Cohesion: 0.44
Nodes (7): adb_shell(), configure_all_targets(), main(), VantaPro Quick Panel Auto-Installer One UI 6.x / Android 14 Theme Park…, set_blur_zero(), set_color_for_target(), tap()

### Community 1 - "Arquitetura Técnica: VantaPro One UI Customization"
Cohesion: 0.25
Nodes (7): 1. Visão Geral do Sistema, 2. Pilha de Tecnologia e Injeção, 3. Desafio da Ilegibilidade e Solução Estrutural, 4. Dinâmica dos Toggles (Quick Settings), 5. Auditoria de Pixels em Tempo Real, Arquitetura Técnica: VantaPro One UI Customization, Mapeamento Preciso de Camadas:

### Community 2 - "Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)"
Cohesion: 0.14
Nodes (13): 1. `VantaPro` (Pure Super AMOLED + Neon Red Glow), 2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`), 3. `GlassWall Sync` (App Android Nativo Apple Full Glassmorphism + Ponte macOS + Icon Packs 12h), 📊 Auditoria Espectral de Pixels (Telemetria ao Vivo), 📸 Demonstração Visual (Amostragem em Hardware Real), Especificações de Design:, 📂 Estrutura do Repositório, Execução em 1 Clique: (+5 more)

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
Cohesion: 0.22
Nodes (25): AppSettings, GlassWallRoot(), Bundle, MainActivity, AppleGlassBackdrop(), AppleGlassCard(), AppleGlassDock(), AppleGlassPillButton() (+17 more)

### Community 8 - "apply_vanta_icons.py"
Cohesion: 0.70
Nodes (4): adb(), main(), VantaIcons Theme Park Automator Imports and applies Vanta Glass Icons to One UI…, tap()

### Community 9 - "IconPackRepository"
Cohesion: 0.11
Nodes (15): IconPackApplier, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings, IconPackSource (+7 more)

### Community 10 - "WallpaperRepository"
Cohesion: 0.18
Nodes (6): WallpaperItem, Bitmap, StateFlow, WallpaperRepository, DeterministicSyncEngine, LruCache

### Community 11 - "WallpaperSyncService"
Cohesion: 0.16
Nodes (12): SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL, SEQUENTIAL, ULTRA_HD_ONLY, Intent, WallpaperSyncService (+4 more)

### Community 12 - "GlassWallApp"
Cohesion: 0.12
Nodes (11): CropMode, CENTER_CROP, SMART_WIDE, MacStatus, GlassWallApp, MacSyncClient, Bitmap, Result (+3 more)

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

### Community 21 - "SyncCoordinator"
Cohesion: 0.14
Nodes (11): WallpaperTarget, BOTH, HOME, LOCK, IconPackRotationWorker, Context, CoroutineWorker, Result (+3 more)

### Community 22 - "IconPackAccessibilityService"
Cohesion: 0.26
Nodes (6): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationState, Context

## Knowledge Gaps
- **37 isolated node(s):** `MAC_LIVE_SYNC`, `SEQUENTIAL`, `AUTO_SHUFFLE`, `ULTRA_HD_ONLY`, `MANUAL` (+32 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 60 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlassWallApp` connect `GlassWallApp` to `MainActivity.kt`, `IconPackRepository`, `WallpaperRepository`, `WallpaperSyncService`, `WallpaperSyncWorker`, `BootReceiver.kt`, `SyncCoordinator`?**
  _High betweenness centrality (0.167) - this node is a cross-community bridge._
- **Why does `IconPackRepository` connect `IconPackRepository` to `GlassWallApp`, `MainActivity.kt`?**
  _High betweenness centrality (0.122) - this node is a cross-community bridge._
- **Why does `WallpaperRepository` connect `WallpaperRepository` to `GlassWallApp`, `SyncCoordinator`, `MainActivity.kt`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **What connects `MAC_LIVE_SYNC`, `SEQUENTIAL`, `AUTO_SHUFFLE` to the rest of the system?**
  _37 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Should `IconPackRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.10526315789473684 - nodes in this community are weakly interconnected._
- **Should `GlassWallApp` be split into smaller, more focused modules?**
  _Cohesion score 0.12169312169312169 - nodes in this community are weakly interconnected._