# Graph Report - Teletalk  (2026-12-13)

## Corpus Check
- 29 files · ~10,382 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 10, .properties 3, (none) 2)

## Summary
- 272 nodes · 712 edges · 19 communities (7 shown, 12 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 7 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Neo.kt
- MainActivity.kt
- AllJobsApi
- Endpoint inventory
- PdfCache
- JobWatcher
- Notifier.kt
- ExampleInstrumentedTest.kt
- ExampleUnitTest.kt
- AGENTS.md
- DetailsScreen
- JobPageCache

## God Nodes (most connected - your core abstractions)
1. `DetailsScreen()` - 24 edges
2. `PdfCache` - 19 edges
3. `App()` - 18 edges
4. `Bookmarks` - 16 edges
5. `Job` - 16 edges
6. `LibraryScreen()` - 16 edges
7. `NeoCard()` - 15 edges
8. `NeoButton()` - 14 edges
9. `NeoTag()` - 13 edges
10. `JobPageCache` - 13 edges

## Surprising Connections (you probably didn't know these)
- `DetailsScreen()` --indirect_call--> `stripHtml()`  [INFERRED]
  app/src/main/java/com/capx/govjob/ui/screens/DetailsScreen.kt → app/src/main/java/com/capx/govjob/data/Models.kt
- `Details` --references--> `Job`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/MainActivity.kt → app/src/main/java/com/capx/govjob/data/Models.kt
- `Viewer` --references--> `CachedPdf`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/MainActivity.kt → app/src/main/java/com/capx/govjob/data/PdfCache.kt
- `App()` --calls--> `Bookmarks`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/MainActivity.kt → app/src/main/java/com/capx/govjob/data/Bookmarks.kt
- `App()` --calls--> `JobPageCache`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/MainActivity.kt → app/src/main/java/com/capx/govjob/data/JobPageCache.kt

## Import Cycles
- None detected.

## Communities (19 total, 12 thin omitted)

### Community 1 - "Neo.kt"
Cohesion: 0.13
Nodes (6): NeoButton(), NeoCard(), NeoField(), NeoSectionTitle(), NeoTag(), AdmitCardsScreen()

### Community 2 - "MainActivity.kt"
Cohesion: 0.11
Nodes (13): App(), BottomBar(), BottomTab(), MainActivity, Screen, AdmitCards, Details, Jobs (+5 more)

### Community 3 - "AllJobsApi"
Cohesion: 0.09
Nodes (11): AllJobsApi, ApiClient, ApiException, findString(), jobFrom(), Org, orgFrom(), PdfLink (+3 more)

### Community 4 - "Endpoint inventory"
Cohesion: 0.08
Nodes (24): All Jobs (Teletalk) - API Reference, Auth, Auth & account, Districts / Thanas / Universities, Endpoint inventory, GET /govt-jobs/admit-card-list?page=1&limit=2 - public, GET /govt-jobs/list?orgId=729&skipLimit=YES - public, GET /govt-jobs/org-list?page=1&limit=3 - public (+16 more)

### Community 5 - "PdfCache"
Cohesion: 0.22
Nodes (5): CachedPdf, PdfCache, LoadingState(), PdfPage(), PdfViewerScreen()

### Community 6 - "JobWatcher"
Cohesion: 0.22
Nodes (3): JobWatcher, Session, NewJobsReceiver

### Community 16 - "DetailsScreen"
Cohesion: 0.22
Nodes (6): Bookmarks, Dates, Job, DetailsScreen(), InfoRow(), SavedScreen()

## Knowledge Gaps
- **4 isolated node(s):** `Jobs`, `AdmitCards`, `Saved`, `Library`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 70 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **12 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `DetailsScreen()` connect `DetailsScreen` to `DetailsScreen.kt`, `Neo.kt`, `MainActivity.kt`, `AllJobsApi`, `PdfCache`, `JobPageCache`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **What connects `Jobs`, `AdmitCards`, `Saved` to the rest of the system?**
  _4 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Neo.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13 - nodes in this community are weakly interconnected._
- **Why does `PdfCache` connect `PdfCache` to `DetailsScreen.kt`, `MainActivity.kt`, `DetailsScreen`, `PdfViewerScreen.kt`, `JobPageCache`?**
  _High betweenness centrality (0.052) - this node is a cross-community bridge._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11375661375661375 - nodes in this community are weakly interconnected._
- **Why does `JobWatcher` connect `JobWatcher` to `DetailsScreen.kt`, `MainActivity.kt`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `AllJobsApi` be split into smaller, more focused modules?**
  _Cohesion score 0.08636977058029689 - nodes in this community are weakly interconnected._