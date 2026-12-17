# Graph Report - android-wallpaper-mac-os  (2026-12-05)

## Corpus Check
- 35 files · ~26,198,567 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 920 nodes · 1974 edges · 44 communities (29 shown, 12 thin omitted)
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
- U
- ar
- tn
- .z
- ks
- .intersectMeshes
- it
- V
- W
- .sub
- pt
- sr
- K
- ke
- le
- GlassEngine
- mac_sync_server.py
- en
- q
- .addAttribute
- gr
- .x
- WallpaperSyncWorker
- ct
- .getRenderList
- zs
- vt
- .constructor
- .update
- oe
- .copy
- j
- gradlew
- GlassWallApp
- ue
- ji
- IconPackAccessibilityService

## God Nodes (most connected - your core abstractions)
1. `_` - 208 edges
2. `requestAnimationFrame()` - 42 edges
3. `U` - 35 edges
4. `getOptimizedDPR()` - 34 edges
5. `V` - 33 edges
6. `WallpaperRepository` - 33 edges
7. `resize()` - 29 edges
8. `WallpaperItem` - 28 edges
9. `IconPackRepository` - 26 edges
10. `ks` - 25 edges

## Surprising Connections (you probably didn't know these)
- `GlassWallApp` --references--> `WallpaperRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallApp` --references--> `MacSyncClient`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/sync/MacSyncClient.kt
- `GlassWallApp` --references--> `WallpaperApplier`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/wallpaper/WallpaperApplier.kt

## Import Cycles
- None detected.

## Communities (44 total, 12 thin omitted)

### Community 0 - "webgl-backgrounds.js"
Cohesion: 0.06
Nodes (60): buildStrandsPalette(), easePower2InOut(), getOptimizedDPR(), hexToRgb(), hexToRgbArr(), initAcidSquares(), initAntigravity(), initAurora() (+52 more)

### Community 1 - "WallpaperRepository"
Cohesion: 0.05
Nodes (55): BinauralShaderOption, BinauralShadersCatalog, AppSettings, MacStatus, SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL (+47 more)

### Community 2 - "_"
Cohesion: 0.04
Nodes (41): _, ae(), at, bs(), ce(), dt, Ei, Et (+33 more)

### Community 3 - "IconPackRepository"
Cohesion: 0.10
Nodes (16): IconPackApplier, Intent, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings (+8 more)

### Community 5 - "U"
Cohesion: 0.05
Nodes (17): ai(), ci(), di(), _e(), gi(), hi(), ii(), li() (+9 more)

### Community 6 - "ar"
Cohesion: 0.08
Nodes (7): ar, dr(), kt(), mr, pr(), Ut(), yr

### Community 7 - "tn"
Cohesion: 0.14
Nodes (7): fr(), A(), E(), m(), p(), ns(), tn

### Community 8 - ".z"
Cohesion: 0.08
Nodes (4): Gs(), Hs(), qs(), Xs()

### Community 10 - ".intersectMeshes"
Cohesion: 0.18
Nodes (3): cr, Ee(), ki()

### Community 11 - "it"
Cohesion: 0.14
Nodes (4): Ds(), it, St, ui()

### Community 12 - "V"
Cohesion: 0.09
Nodes (3): De(), qi(), V

### Community 13 - "W"
Cohesion: 0.08
Nodes (15): be(), gt, Ie(), Ne(), nn(), on, or, pn (+7 more)

### Community 15 - "pt"
Cohesion: 0.10
Nodes (8): bi(), _i(), pt, Se(), Si(), Ti(), vi(), zi()

### Community 16 - "sr"
Cohesion: 0.21
Nodes (7): sr(), C(), et(), L(), N(), tt(), xs()

### Community 17 - "K"
Cohesion: 0.21
Nodes (3): br, K, kr

### Community 18 - "ke"
Cohesion: 0.17
Nodes (4): er, ke, we(), xe()

### Community 21 - "GlassEngine"
Cohesion: 0.11
Nodes (16): CropMode, CENTER_CROP, SMART_WIDE, GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Bitmap (+8 more)

### Community 22 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): BaseHTTPRequestHandler, apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval()

### Community 26 - "gr"
Cohesion: 0.29
Nodes (3): As(), gr, Vr()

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

### Community 35 - ".update"
Cohesion: 0.15
Nodes (4): cs, is, rr, Ys()

### Community 38 - ".copy"
Cohesion: 0.17
Nodes (4): he(), Ot, ri(), ye()

### Community 39 - "j"
Cohesion: 0.33
Nodes (4): v(), j(), tr, R()

### Community 40 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 41 - "GlassWallApp"
Cohesion: 0.07
Nodes (27): WallpaperTarget, BOTH, HOME, LOCK, GlassWallApp, BroadcastReceiver, Context, Intent (+19 more)

### Community 44 - "IconPackAccessibilityService"
Cohesion: 0.15
Nodes (10): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationMode, APPLY, SCAN, IconPackAutomationState (+2 more)

## Knowledge Gaps
- **52 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+47 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 199 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **12 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `U`, `ar`, `tn`, `.z`, `ks`, `.intersectMeshes`, `it`, `V`, `W`, `.sub`, `pt`, `sr`, `K`, `ke`, `le`, `en`, `q`, `.addAttribute`, `gr`, `.x`, `ct`, `.getRenderList`, `zs`, `vt`, `.constructor`, `.update`, `oe`, `.copy`, `j`, `ue`, `ji`?**
  _High betweenness centrality (0.372) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `webgl-backgrounds.js`, `_`, `.update`, `ar`, `.copy`, `.intersectMeshes`, `ji`, `W`, `.sub`, `sr`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Why does `GlassWallApp` connect `GlassWallApp` to `WallpaperRepository`, `IconPackRepository`, `IconPackAccessibilityService`, `GlassEngine`, `WallpaperSyncWorker`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _52 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `webgl-backgrounds.js` be split into smaller, more focused modules?**
  _Cohesion score 0.06464883925947693 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.053860719545550176 - nodes in this community are weakly interconnected._
- **Should `_` be split into smaller, more focused modules?**
  _Cohesion score 0.041742286751361164 - nodes in this community are weakly interconnected._