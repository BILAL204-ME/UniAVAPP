---
name: android-performance-optimization
description: Optimizes Android app performance with Jetpack Compose + Room. Use when the user mentions performance, slowness, jank, recomposition, LazyColumn, StateFlow/Flow, Room queries, N+1 queries, indexing, cold start, or main thread blocking.
disable-model-invocation: true
---

# Android Performance Optimization Skill

## Verbatim spec (must follow)

Optimize Compose performance.

Rules:
- Stable models
- Immutable state
- Avoid recomposition storms
- Remember expensive calculations
- Use derivedStateOf
- Use LazyColumn keys

Database:
- Avoid N+1 queries
- Use Flow
- Use indexing

Compose:
- Split composables
- Avoid passing mutable state deeply
- Hoist state properly

Startup:
- Keep cold start fast
- Avoid blocking Main thread

## Quick start (default workflow)

1. Identify the bottleneck category:
   - **Recomposition/jank**: frequent recompositions, scrolling stutter, heavy `@Composable` work.
   - **Database**: slow lists, repeated queries per item, excessive mapping on main, large result sets.
   - **Startup**: slow first frame, slow navigation to first screen, strict mode / ANR risk.
2. Apply the relevant checklist below.
3. Verify with a quick re-check:
   - Compose: Layout Inspector “Recomposition counts” / tracing if available.
   - DB: inspect DAO queries; ensure joins/aggregations are in SQL and indexed.
   - Startup: ensure no disk/network work on Main; defer non-critical init.

## Compose performance rules (must follow)

### Stable models + immutable state (hard rule)

- Prefer **immutable UI state** (`data class UiState(...)`) and update via `copy(...)`.
- UI collections exposed as `List<T>` (not `MutableList`), and never mutated in place.
- Prefer **stable UI models**:
  - Use `data class` with `val` properties.
  - Avoid mutable fields, `var`, and exposing mutable collections.
  - Avoid “wrapper” objects recreated every recomposition (e.g. lambdas in lists) unless memoized.

### Avoid recomposition storms (diagnose + fix)

Symptoms:
- A full screen recomposes when typing into one field.
- List items recomposing on every tick.

Fixes:
- **Hoist state** to the smallest common parent; pass *values + events*, not state holders.
- Keep event lambdas stable:
  - Prefer `val onClick: (Id) -> Unit` created once (or wrapped with `remember`).
  - Don’t create new lambdas in tight loops unless necessary.
- Split big composables:
  - Extract stable sections into separate composables so unrelated UI doesn’t recompose.
- Don’t read large state in many places:
  - Read `uiState` once at the top; pass only the pieces needed.

### Remember expensive work

Hard rule:
- **Never** do heavy calculation, sorting, filtering, or formatting work directly in the composable body if it can be memoized.

Preferred patterns:
- Compute in ViewModel / UseCase when it’s business logic or depends on data streams.
- If it’s purely UI-derived from stable inputs, memoize it in UI:

```kotlin
val filtered by remember(items, query) {
    mutableStateOf(items.filter { it.matches(query) })
}
```

If the derived value is used to drive composition and should only update when inputs change, prefer `derivedStateOf`:

```kotlin
val filtered by remember(items, query) {
    derivedStateOf { items.filter { it.matches(query) } }
}
```

Rules:
- Use `derivedStateOf` for values derived from other state reads.
- Use `remember(key1, key2)` to ensure recalculation only when keys change.

### LazyColumn keys (hard rule)

- Always provide **stable keys** for list items.
- Prefer persistent IDs from domain/database, not indices.

```kotlin
LazyColumn {
    items(
        items = uiState.items,
        key = { it.id },
    ) { item ->
        ItemRow(
            item = item,
            onClick = { /* stable handler */ },
        )
    }
}
```

## Compose data-flow boundaries (to avoid deep mutable state)

Rules:
- Don’t pass `MutableState<T>`, `MutableStateFlow<T>`, or DAO/Repository references into composables.
- Pass **plain immutable values** and **event callbacks**.
- Keep “UI-only state” (e.g. expanded/collapsed, text field draft) local via `rememberSaveable`, and sync to ViewModel only when needed.

Anti-patterns:
- Passing `MutableList` to UI.
- Passing `SnapshotStateList` deep into the tree for non-UI concerns.
- Reading/writing database directly from the UI layer.

## Room/Database performance (must follow)

### Avoid N+1 queries (hard rule)

Signs:
- “List screen” triggers a query per row (e.g., querying details for each item).

Fixes:
- Prefer **single query** with `JOIN` or a projection DTO.
- Use `@Relation` carefully; verify it doesn’t cause extra queries in your setup.
- Fetch aggregates in SQL (`COUNT`, `SUM`, etc.) instead of per-item queries in Kotlin.

### Use Flow correctly (and efficiently)

Rules:
- Prefer `Flow<T>` from DAO for observed UI.
- Ensure mapping work is not done on Main:
  - Do heavy mapping in repository/data layer on an IO dispatcher.
  - Avoid large `map { ... }` chains in UI.
- Prefer paging/limits when datasets can grow.

### Indexing (hard rule for frequently filtered/sorted columns)

Rules:
- Add indices for columns used in:
  - `WHERE`
  - `JOIN`
  - `ORDER BY`

Checklist:
- Verify query plans for key queries (or reason from schema if tooling isn’t available).
- Don’t over-index; focus on hotspots and common filters.

## Startup performance (cold start)

Rules:
- Avoid blocking the Main thread:
  - No disk I/O, network, JSON parsing, heavy DB work on Main.
- Defer non-critical initialization:
  - Lazy-init heavy services.
  - Move preloading to background after first frame if possible.
- Keep first screen composables lightweight:
  - Avoid large synchronous transformations in the first composition.
  - Avoid large images/work in `LaunchedEffect` on first frame; gate behind UI readiness.

## “Do / Don’t” summary

- **Do**: stable models, immutable state, `remember` + `derivedStateOf`, stable `LazyColumn` keys, SQL joins/projections, Flow streams, indices on hot columns, fast main-thread startup.
- **Don’t**: mutable models/collections in UI state, rebuilding large objects every recomposition, per-row DB queries, heavy mapping in composables, blocking Main during app start.
