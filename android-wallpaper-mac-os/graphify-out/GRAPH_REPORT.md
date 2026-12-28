# Graph Report - android-wallpaper-mac-os  (2026-12-27)

## Corpus Check
- 35 files · ~26,200,611 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 943 nodes · 2092 edges · 53 communities (29 shown, 21 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 33 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `325274e4`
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
- .copy
- pt
- sr
- K
- ke
- le
- .sub
- GlassEngine
- mac_sync_server.py
- en
- W
- .addAttribute
- Ds
- q
- .draw
- WallpaperSyncWorker
- ct
- .x
- zs
- vt
- Fs
- WallpaperAlarmReceiver.kt
- .update
- oe
- rr
- .constructor
- gradlew
- GlassWallApp
- ue
- ji
- IconPackAccessibilityService
- ResolutionFilter
- .castMouse
- zi
- .copy
- qi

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
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/data/WallpaperRepository.kt
- `GlassWallApp` --references--> `IconPackApplier`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackApplier.kt
- `GlassWallApp` --references--> `IconPackRepository`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt → app/src/main/java/com/mateus/glasswallsync/iconpack/IconPackRepository.kt
- `GlassWallRoot()` --references--> `GlassWallApp`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/MainActivity.kt → app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt
- `WallpaperAlarmReceiver` --inherits--> `BroadcastReceiver`  [EXTRACTED]
  app/src/main/java/com/mateus/glasswallsync/sync/WallpaperAlarmReceiver.kt → app/src/main/java/com/mateus/glasswallsync/GlassWallApp.kt

## Import Cycles
- None detected.

## Communities (53 total, 21 thin omitted)

### Community 0 - "webgl-backgrounds.js"
Cohesion: 0.07
Nodes (65): activeRafHandles, buildStrandsPalette(), cancelAnimationFrame(), easePower2InOut(), flushPendingResumeCallbacks(), getOptimizedDPR(), hexToRgb(), hexToRgbArr() (+57 more)

### Community 1 - "WallpaperRepository"
Cohesion: 0.07
Nodes (48): BinauralShaderOption, BinauralShadersCatalog, AppSettings, MacStatus, SyncMode, AUTO_SHUFFLE, MAC_LIVE_SYNC, MANUAL (+40 more)

### Community 2 - "_"
Cohesion: 0.04
Nodes (40): _, ae(), at, bs(), ce(), De(), dt, Ei (+32 more)

### Community 3 - "IconPackRepository"
Cohesion: 0.10
Nodes (16): IconPackApplier, Intent, Result, IconPackEntry, IconPackRotationMode, RANDOM, SEQUENTIAL, IconPackSettings (+8 more)

### Community 4 - "zt"
Cohesion: 0.24
Nodes (4): Ie(), Ne(), or, zt

### Community 5 - "U"
Cohesion: 0.05
Nodes (18): ai(), di(), _e(), gi(), hi(), ii(), li(), mi() (+10 more)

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
Cohesion: 0.27
Nodes (6): be(), gt, nn(), l(), h(), l()

### Community 14 - ".copy"
Cohesion: 0.18
Nodes (4): he(), Lt, Ot, ur()

### Community 15 - "pt"
Cohesion: 0.12
Nodes (7): bi(), _i(), pt, Se(), Si(), Ti(), vi()

### Community 16 - "sr"
Cohesion: 0.19
Nodes (9): v(), sr(), C(), et(), j(), L(), N(), tt() (+1 more)

### Community 17 - "K"
Cohesion: 0.13
Nodes (5): br, K, kr, nr, zr

### Community 18 - "ke"
Cohesion: 0.17
Nodes (4): er, ke, we(), ye()

### Community 21 - "GlassEngine"
Cohesion: 0.14
Nodes (11): GlassEngine, GlassLiveWallpaperService, Bitmap, LiveWallpaperBridge, Canvas, Configuration, Engine, FrameCallback (+3 more)

### Community 22 - "mac_sync_server.py"
Cohesion: 0.23
Nodes (8): BaseHTTPRequestHandler, apply_icon_pack_via_adb(), BridgeHandler, find_connected_adb_device(), get_cached_status_payload(), invalidate_cache(), GlassWall Mac Bridge (Ultra-Low Resource Edition): Uses os.scandir() + 5s state…, read_mac_shuffle_interval()

### Community 24 - "W"
Cohesion: 0.18
Nodes (4): on, rn, un, W

### Community 26 - "Ds"
Cohesion: 0.40
Nodes (3): Ds(), Os(), Rt()

### Community 27 - "q"
Cohesion: 0.17
Nodes (5): As(), gr, q, Vr(), ze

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

### Community 35 - "WallpaperAlarmReceiver.kt"
Cohesion: 0.53
Nodes (4): Context, Intent, PendingIntent, WallpaperAlarmReceiver

### Community 40 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 41 - "GlassWallApp"
Cohesion: 0.06
Nodes (31): CropMode, CENTER_CROP, SMART_WIDE, WallpaperTarget, BOTH, HOME, LOCK, GlassWallApp (+23 more)

### Community 44 - "IconPackAccessibilityService"
Cohesion: 0.15
Nodes (10): AccessibilityEvent, AccessibilityNodeInfo, AccessibilityService, IconPackAccessibilityService, IconPackAutomationMode, APPLY, SCAN, IconPackAutomationState (+2 more)

### Community 45 - "ResolutionFilter"
Cohesion: 0.40
Nodes (5): ResolutionFilter, ALL, HIGH_5K, STANDARD_4K, ULTRA_8K

## Knowledge Gaps
- **55 isolated node(s):** `fe`, `pe`, `Ei`, `J`, `H` (+50 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 202 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `_` connect `_` to `webgl-backgrounds.js`, `zt`, `U`, `ar`, `tn`, `.z`, `ks`, `.intersectMeshes`, `it`, `V`, `l`, `.copy`, `pt`, `sr`, `K`, `ke`, `le`, `.sub`, `en`, `W`, `.addAttribute`, `Ds`, `q`, `.draw`, `ct`, `.x`, `zs`, `vt`, `Fs`, `.update`, `oe`, `rr`, `.constructor`, `ue`, `ji`, `.castMouse`, `zi`, `.copy`, `qi`?**
  _High betweenness centrality (0.359) - this node is a cross-community bridge._
- **Why does `GlassWallApp` connect `GlassWallApp` to `WallpaperRepository`, `IconPackRepository`, `WallpaperAlarmReceiver.kt`, `IconPackAccessibilityService`, `GlassEngine`, `WallpaperSyncWorker`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Why does `V` connect `V` to `webgl-backgrounds.js`, `_`, `zt`, `.update`, `ar`, `.intersectMeshes`, `ji`, `l`, `.copy`, `sr`, `.sub`, `qi`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **What connects `fe`, `pe`, `Ei` to the rest of the system?**
  _55 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `webgl-backgrounds.js` be split into smaller, more focused modules?**
  _Cohesion score 0.06818181818181818 - nodes in this community are weakly interconnected._
- **Should `WallpaperRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06925624811803674 - nodes in this community are weakly interconnected._
- **Should `_` be split into smaller, more focused modules?**
  _Cohesion score 0.0411373260738052 - nodes in this community are weakly interconnected._