# Graph Report - android-wallpaper-mac-os  (2026-12-05)

## Corpus Check
- 35 files · ~26,198,648 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 921 nodes · 1977 edges · 54 communities (30 shown, 21 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c6d4011a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- webgl-backgrounds.js
- WallpaperRepository
- _
- IconPackRepository
- zt
- U
- ar
- tn
- .z
- ks
- .intersectMeshes
- it
- V
- l
- .scale
- pt
- sr
- K
- ke
- le
- .sub
- GlassEngine
- mac_sync_server.py
- q
- W
- .addAttribute
- .addFrustumCull
- .x
- .draw
- WallpaperSyncWorker
- ct
- .getRenderList
- zs
- vt
- Fs
- .update
- St
- oe
- .copy
- .constructor
- gradlew
- GlassWallApp
- ue
- ji
- IconPackAccessibilityService
- ResolutionFilter
- BinauralShaderBackdrop.kt
- .multiply
- De
- .copy
- qi

## God Nodes (most connected - your core abstractions)
1. `_` - 208 edges
2. `requestAnimationFrame()` - 42 edges
3. `U` - 35 edges
4. `getOptimizedDPR()` - 34 edges
5. `V` - 33 edges
6. `WallpaperRepository` - 33 edges
7. `resize()` - 29 edges
8. `WallpaperItem` - 28 edges
9. `IconPackAccessibilityService` - 26 edges
10. `IconPackRepository` - 26 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallApp` --references--> `WallpaperApplier`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/wallpaper/WallpaperApplier.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt

## Import Cycles
- None detected.

## Communities (54 total, 21 thin omitted)

### Community 0 - "webgl-backgrounds.js"
Cohesion: 0.06
Nodes (60): buildStrandsPalette(), easePower2InOut(), getOptimizedDPR(), hexToRgb(), hexToRgbArr(), initAcidSquares(), initAntigravity(), initAurora() (+52 more)

### Community 1 - "WallpaperRepository"
Cohesion: 0.06
Nodes (56): BinauralShaderOption, BinauralShadersCatalog, AppSettings, CropMode, CENTER_CROP, SMART_WIDE, MacStatus, SyncMode (+48 more)

### Community 2 - "_"
Cohesion: 0.04
Nodes (41): _, ae(), at, bs(), ce(), dt, Ei, Et (+33 more)

### Community 3 - "IconPackRepository"
Cohesion: 0.10
Nodes (16): IconPackApplier, Intent, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings (+8 more)

### Community 4 - "zt"
Cohesion: 0.21
Nodes (4): Ie(), Ne(), or, zt

### Community 5 - "U"
Cohesion: 0.05
Nodes (15): ai(), di(), gi(), hi(), ii(), li(), mi(), ni() (+7 more)

### Community 6 - "ar"
Cohesion: 0.08
Nodes (7): ar, dr(), kt(), mr, pr(), Ut(), yr

### Community 7 - "tn"
Cohesion: 0.14
Nodes (7): fr(), A(), E(), m(), p(), ns(), tn

### Community 8 - ".z"
Cohesion: 0.08
Nodes (4): Gs(), Hs(), qs(), Xs()

### Community 13 - "l"
Cohesion: 0.21
Nodes (7): be(), gt, nn(), rn, l(), h(), l()

### Community 14 - ".scale"
Cohesion: 0.31
Nodes (3): he(), Lt, ur()

### Community 15 - "pt"
Cohesion: 0.10
Nodes (8): bi(), _i(), pt, Se(), Si(), Ti(), vi(), zi()

### Community 16 - "sr"
Cohesion: 0.19
Nodes (9): v(), sr(), C(), et(), j(), L(), N(), tt() (+1 more)

### Community 17 - "K"
Cohesion: 0.19
Nodes (3): br, K, kr

### Community 18 - "ke"
Cohesion: 0.18
Nodes (3): er, ke, we()

### Community 21 - "GlassEngine"
Cohesion: 0.17
Nodes (10): GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Canvas, Engine, FrameCallback, Job (+2 more)

### Community 22 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): BaseHTTPRequestHandler, apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval()

### Community 23 - "q"
Cohesion: 0.09
Nodes (7): As(), en, gr, q, sn, Vr(), ze

### Community 24 - "W"
Cohesion: 0.25
Nodes (3): on, un, W

### Community 29 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 30 - "ct"
Cohesion: 0.29
Nodes (3): ct(), fi(), ve

### Community 31 - ".getRenderList"
Cohesion: 0.18
Nodes (3): ci(), nr, zr

### Community 32 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 33 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

### Community 35 - ".update"
Cohesion: 0.20
Nodes (3): cs, is, Ys()

### Community 38 - ".copy"
Cohesion: 0.18
Nodes (3): Ot, ui(), ye()

### Community 40 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 41 - "GlassWallApp"
Cohesion: 0.06
Nodes (25): GlassWallApp, BroadcastReceiver, Context, Intent, IconPackAlarmReceiver, Context, Intent, PendingIntent (+17 more)

### Community 44 - "IconPackAccessibilityService"
Cohesion: 0.15
Nodes (10): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationMode, APPLY, SCAN, IconPackAutomationState (+2 more)

### Community 45 - "ResolutionFilter"
Cohesion: 0.40
Nodes (5): ResolutionFilter, ALL, HIGH_5K, STANDARD_4K, ULTRA_8K

## Knowledge Gaps
- **52 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+47 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 199 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `zt`, `U`, `ar`, `tn`, `.z`, `ks`, `.intersectMeshes`, `it`, `V`, `l`, `.scale`, `pt`, `sr`, `K`, `ke`, `le`, `.sub`, `q`, `W`, `.addAttribute`, `.addFrustumCull`, `.x`, `.draw`, `ct`, `.getRenderList`, `zs`, `vt`, `Fs`, `.update`, `St`, `oe`, `.copy`, `.constructor`, `ue`, `ji`, `.multiply`, `De`, `.copy`, `qi`?**
  _High betweenness centrality (0.371) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `webgl-backgrounds.js`, `_`, `.update`, `zt`, `ar`, `.copy`, `.intersectMeshes`, `ji`, `l`, `.scale`, `sr`, `De`, `.sub`, `qi`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Why does `GlassWallApp` connect `GlassWallApp` to `WallpaperRepository`, `IconPackRepository`, `IconPackAccessibilityService`, `GlassEngine`, `WallpaperSyncWorker`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _52 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `webgl-backgrounds.js` be split into smaller, more focused modules?**
  _Cohesion score 0.06464883925947693 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05925417524593914 - nodes in this community are weakly interconnected._
- **Should `_` be split into smaller, more focused modules?**
  _Cohesion score 0.041742286751361164 - nodes in this community are weakly interconnected._