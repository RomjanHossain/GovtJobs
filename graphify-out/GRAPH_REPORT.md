# Graph Report - Teletalk  (2026-12-14)

## Corpus Check
- 31 files · ~11,326 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 10, .properties 3, (none) 2)

## Summary
- 339 nodes · 793 edges · 19 communities (11 shown, 8 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 7 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `95441460`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DetailsScreen.kt
- Neo.kt
- MainActivity.kt
- AllJobsApi
- Endpoint inventory
- PdfCache
- JobWatcher
- Notifier.kt
- ExampleInstrumentedTest.kt
- ExampleUnitTest.kt
- release.yml
- AGENTS.md
- env
- DetailsScreen
- Releasing
- PdfViewerScreen.kt

## God Nodes (most connected - your core abstractions)
1. `DetailsScreen()` - 25 edges
2. `PdfCache` - 19 edges
3. `App()` - 18 edges
4. `Bookmarks` - 16 edges
5. `Job` - 16 edges
6. `LibraryScreen()` - 16 edges
7. `NeoCard()` - 15 edges
8. `NeoButton()` - 14 edges
9. `env` - 13 edges
10. `NeoTag()` - 13 edges

## Surprising Connections (you probably didn't know these)
- `DetailsScreen()` --indirect_call--> `stripHtml()`  [INFERRED]
  app/src/main/java/com/capx/govjob/ui/screens/DetailsScreen.kt → app/src/main/java/com/capx/govjob/data/Models.kt
- `DetailsScreen()` --calls--> `NeoCard()`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/ui/screens/DetailsScreen.kt → app/src/main/java/com/capx/govjob/ui/Neo.kt
- `JobsScreen()` --calls--> `NeoCard()`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/ui/screens/JobsScreen.kt → app/src/main/java/com/capx/govjob/ui/Neo.kt
- `LibraryScreen()` --calls--> `NeoCard()`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/ui/screens/LibraryScreen.kt → app/src/main/java/com/capx/govjob/ui/Neo.kt
- `SavedScreen()` --calls--> `NeoCard()`  [EXTRACTED]
  app/src/main/java/com/capx/govjob/ui/screens/SavedScreen.kt → app/src/main/java/com/capx/govjob/ui/Neo.kt

## Import Cycles
- None detected.

## Communities (19 total, 8 thin omitted)

### Community 1 - "Neo.kt"
Cohesion: 0.10
Nodes (7): NeoButton(), NeoCard(), NeoField(), NeoProgressBar(), NeoSectionTitle(), NeoTag(), AdmitCardsScreen()

### Community 2 - "MainActivity.kt"
Cohesion: 0.10
Nodes (13): App(), BottomBar(), BottomTab(), MainActivity, Screen, AdmitCards, Details, Jobs (+5 more)

### Community 3 - "AllJobsApi"
Cohesion: 0.09
Nodes (11): AllJobsApi, ApiClient, ApiException, findString(), jobFrom(), Org, orgFrom(), PdfLink (+3 more)

### Community 4 - "Endpoint inventory"
Cohesion: 0.08
Nodes (24): All Jobs (Teletalk) - API Reference, Auth, Auth & account, Districts / Thanas / Universities, Endpoint inventory, GET /govt-jobs/admit-card-list?page=1&limit=2 - public, GET /govt-jobs/list?orgId=729&skipLimit=YES - public, GET /govt-jobs/org-list?page=1&limit=3 - public (+16 more)

### Community 5 - "PdfCache"
Cohesion: 0.15
Nodes (5): JobPageCache, CachedPdf, PdfCache, LibraryScreen(), PdfViewerScreen()

### Community 6 - "JobWatcher"
Cohesion: 0.22
Nodes (3): JobWatcher, Session, NewJobsReceiver

### Community 10 - "release.yml"
Cohesion: 0.09
Nodes (18): concurrency, cancel-in-progress, group, tag, jobs, release, name, on (+10 more)

### Community 15 - "env"
Cohesion: 0.08
Nodes (25): APK, GH_TOKEN, INPUT_TAG, KEY_ALIAS, KEY_PASSWORD, KEYSTORE_BASE64, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD (+17 more)

### Community 16 - "DetailsScreen"
Cohesion: 0.23
Nodes (5): Bookmarks, Job, DetailsScreen(), InfoRow(), SavedScreen()

### Community 17 - "Releasing"
Cohesion: 0.33
Nodes (5): Building and signing locally, Cutting a release, Encoding the keystore, Releasing, Required repository secrets

### Community 18 - "PdfViewerScreen.kt"
Cohesion: 0.11
Nodes (4): clampOffset(), LoadingState(), PdfPage(), ZoomablePage()

## Knowledge Gaps
- **4 isolated node(s):** `Jobs`, `AdmitCards`, `Saved`, `Library`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 117 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `DetailsScreen()` connect `DetailsScreen` to `DetailsScreen.kt`, `Neo.kt`, `MainActivity.kt`, `AllJobsApi`, `PdfCache`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **What connects `Jobs`, `AdmitCards`, `Saved` to the rest of the system?**
  _4 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Neo.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1010752688172043 - nodes in this community are weakly interconnected._
- **Why does `PdfCache` connect `PdfCache` to `DetailsScreen.kt`, `DetailsScreen`, `MainActivity.kt`, `PdfViewerScreen.kt`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Should `MainActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0989247311827957 - nodes in this community are weakly interconnected._
- **Why does `JobWatcher` connect `JobWatcher` to `DetailsScreen.kt`, `MainActivity.kt`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **Should `AllJobsApi` be split into smaller, more focused modules?**
  _Cohesion score 0.08819345661450925 - nodes in this community are weakly interconnected._