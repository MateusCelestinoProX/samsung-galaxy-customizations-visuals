# Graph Report - android-wallpaper-mac-os  (2026-12-04)

## Corpus Check
- 34 files · ~26,195,929 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 882 nodes · 1848 edges · 54 communities (30 shown, 21 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b0b5219d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- webgl-backgrounds.js
- WallpaperRepository
- _
- IconPackRepository
- GlassWallApp
- U
- ar
- tn
- .z
- ks
- .intersectMeshes
- it
- V
- zt
- .copy
- pt
- sr
- K
- ke
- le
- W
- GlassEngine
- mac_sync_server.py
- en
- q
- .addAttribute
- gr
- .x
- .update
- WallpaperSyncWorker
- ct
- .getRenderList
- zs
- vt
- Fs
- .draw
- St
- oe
- .constructor
- .constructor
- gradlew
- WallpaperAlarmReceiver.kt
- ue
- ji
- De
- .copy
- qi
- BootReceiver.kt
- ResolutionFilter
- BinauralShaderBackdrop.kt
- .lookAt

## God Nodes (most connected - your core abstractions)
1. `_` - 208 edges
2. `requestAnimationFrame()` - 42 edges
3. `U` - 35 edges
4. `getOptimizedDPR()` - 34 edges
5. `V` - 33 edges
6. `WallpaperRepository` - 33 edges
7. `resize()` - 29 edges
8. `WallpaperItem` - 28 edges
9. `ks` - 25 edges
10. `tn` - 23 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt
- `MacSyncClient` --references--> `MacStatus`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/sync/MacSyncClient.kt → app/src/main/java/com/mateus/glasswallsync/data/WallpaperModels.kt
- `IconPacksScreen()` --references--> `IconPackEntry`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/ui/screens/IconPacksScreen.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackModels.kt

## Import Cycles
- None detected.

## Communities (54 total, 21 thin omitted)

### Community 0 - "webgl-backgrounds.js"
Cohesion: 0.06
Nodes (60): buildStrandsPalette(), easePower2InOut(), getOptimizedDPR(), hexToRgb(), hexToRgbArr(), initAcidSquares(), initAntigravity(), initAurora() (+52 more)

### Community 1 - "WallpaperRepository"
Cohesion: 0.07
Nodes (49): BinauralShaderOption, BinauralShadersCatalog, AppSettings, CropMode, CENTER_CROP, SMART_WIDE, MacStatus, SyncMode (+41 more)

### Community 2 - "_"
Cohesion: 0.04
Nodes (41): _, ae(), at, bs(), ce(), dt, Ei, Et (+33 more)

### Community 3 - "IconPackRepository"
Cohesion: 0.09
Nodes (19): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationState, Context, IconPackEntry, IconPackRotationMode (+11 more)

### Community 4 - "GlassWallApp"
Cohesion: 0.07
Nodes (20): WallpaperTarget, BOTH, HOME, LOCK, GlassWallApp, IconPackApplier, Result, IconPackRotationWorker (+12 more)

### Community 5 - "U"
Cohesion: 0.05
Nodes (18): ai(), ci(), di(), _e(), gi(), hi(), ii(), li() (+10 more)

### Community 6 - "ar"
Cohesion: 0.08
Nodes (7): ar, dr(), kt(), mr, pr(), Ut(), yr

### Community 7 - "tn"
Cohesion: 0.15
Nodes (6): fr(), A(), E(), m(), ns(), tn

### Community 8 - ".z"
Cohesion: 0.08
Nodes (4): Gs(), Hs(), qs(), Xs()

### Community 10 - ".intersectMeshes"
Cohesion: 0.19
Nodes (3): cr, Ee(), ki()

### Community 13 - "zt"
Cohesion: 0.16
Nodes (8): be(), gt, Ie(), Ne(), l(), h(), l(), zt

### Community 14 - ".copy"
Cohesion: 0.14
Nodes (5): he(), Lt, Ot, ur(), ye()

### Community 15 - "pt"
Cohesion: 0.12
Nodes (7): bi(), _i(), pt, Se(), Si(), Ti(), vi()

### Community 16 - "sr"
Cohesion: 0.15
Nodes (11): v(), nn(), sr(), C(), et(), j(), L(), N() (+3 more)

### Community 17 - "K"
Cohesion: 0.22
Nodes (3): br, K, kr

### Community 18 - "ke"
Cohesion: 0.21
Nodes (3): er, ke, we()

### Community 20 - "W"
Cohesion: 0.18
Nodes (4): on, rn, un, W

### Community 21 - "GlassEngine"
Cohesion: 0.17
Nodes (10): GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Canvas, Engine, FrameCallback, Job (+2 more)

### Community 22 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): BaseHTTPRequestHandler, apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval()

### Community 24 - "q"
Cohesion: 0.23
Nodes (4): p(), q, ze, zi()

### Community 26 - "gr"
Cohesion: 0.29
Nodes (3): As(), gr, Vr()

### Community 28 - ".update"
Cohesion: 0.16
Nodes (4): cs, is, rr, Ys()

### Community 29 - "WallpaperSyncWorker"
Cohesion: 0.36
Nodes (4): Context, CoroutineWorker, Result, WallpaperSyncWorker

### Community 30 - "ct"
Cohesion: 0.29
Nodes (3): ct(), fi(), ve

### Community 32 - "zs"
Cohesion: 0.33
Nodes (3): bt(), Tt(), zs

### Community 33 - "vt"
Cohesion: 0.33
Nodes (3): Es(), Ms(), vt()

### Community 40 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 41 - "WallpaperAlarmReceiver.kt"
Cohesion: 0.47
Nodes (5): BroadcastReceiver, Context, Intent, WallpaperAlarmReceiver, PendingIntent

### Community 50 - "BootReceiver.kt"
Cohesion: 0.53
Nodes (4): BootReceiver, BroadcastReceiver, Context, Intent

### Community 51 - "ResolutionFilter"
Cohesion: 0.40
Nodes (5): ResolutionFilter, ALL, HIGH_5K, STANDARD_4K, ULTRA_8K

## Knowledge Gaps
- **50 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+45 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 195 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `.intersectMeshes`, `it`, `V`, `zt`, `.copy`, `pt`, `sr`, `K`, `ke`, `le`, `W`, `en`, `q`, `.addAttribute`, `gr`, `.x`, `.update`, `ct`, `.getRenderList`, `zs`, `vt`, `Fs`, `.draw`, `St`, `oe`, `.constructor`, `.constructor`, `ue`, `ji`, `De`, `.copy`, `qi`, `.lookAt`?**
  _High betweenness centrality (0.404) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `webgl-backgrounds.js`, `_`, `St`, `.constructor`, `ar`, `.intersectMeshes`, `ji`, `De`, `zt`, `qi`, `.copy`, `sr`, `.update`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Why does `ks` connect `ks` to `webgl-backgrounds.js`, `_`, `K`, `q`, `.x`, `.getRenderList`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _50 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `webgl-backgrounds.js` be split into smaller, more focused modules?**
  _Cohesion score 0.06464883925947693 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.0698584763625414 - nodes in this community are weakly interconnected._
- **Should `_` be split into smaller, more focused modules?**
  _Cohesion score 0.041742286751361164 - nodes in this community are weakly interconnected._