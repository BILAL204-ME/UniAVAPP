---
name: kotlin-clean-architecture
description: Implements scalable Android Kotlin Clean Architecture (Presentation/Domain/Data) with MVVM, StateFlow, immutable UI state, repositories, use cases, mappers, Room + DataStore, coroutines best practices, and typed error handling. Use when the user asks for Android architecture, MVVM, clean architecture, repository pattern, use cases, StateFlow, Room, DataStore, or app layering.
---

# Kotlin Clean Architecture Skill

## Verbatim spec (must follow)

Implement scalable Android architecture.

Layers:
1. Presentation
2. Domain
3. Data

Rules:
- Dependency inversion
- Repository pattern
- StateFlow
- Immutable state
- UseCases
- Mapper classes

ViewModel:
- No Android Context
- Expose StateFlow
- Handle UI events

Repository:
- Single source of truth
- Room + DataStore
- Coroutines only

UseCases:
- One responsibility only

Coroutines:
- viewModelScope
- Dispatchers.IO
- Structured concurrency

Error Handling:
- Result wrapper
- Sealed UI states
- Typed failures

## Quick start (default blueprint)

### Layer responsibilities

- **Presentation**: Compose UI, `ViewModel`, immutable `UiState`, `UiEvent`, UI-only mapping/formatting.
- **Domain**: `UseCase`s, domain models, typed failures, `GradeCalculator` usage (if applicable in this repo).
- **Data**: Room entities/DAO, DataStore models, network DTOs (if any), repository impl, mappers.

### Dependency direction (hard rule)

- Presentation → Domain (depends on abstractions in Domain)
- Data → Domain (implements repository interfaces defined in Domain)
- Domain depends on nothing Android-specific (no `Context`, no Room, no DataStore)

## Packages (recommended)

- `presentation/<feature>/`: `*Screen`, `*ViewModel`, `*UiState`, `*UiEvent`, `*UiEffect` (optional)
- `domain/<feature>/`: models, `UseCase`s, `Failure`
- `domain/common/`: `Result`, dispatcher providers (interfaces only)
- `data/<feature>/`: `Room` + `DataStore` sources, repository impl, mappers

## Core types (templates)

### Result + typed failure (domain)

Use a typed result wrapper for all domain operations:

```kotlin
sealed interface Failure {
    data object Network : Failure
    data object NotFound : Failure
    data class Validation(val reason: String) : Failure
    data class Unknown(val throwable: Throwable) : Failure
}

sealed interface Result<out T> {
    data class Ok<T>(val value: T) : Result<T>
    data class Err(val failure: Failure) : Result<Nothing>
}
```

Rules:
- **Never** leak `Throwable` to UI; wrap as `Failure.Unknown`.
- Make failures **feature-typed** if needed (e.g. `CourseFailure : Failure`), but keep the pattern consistent.

### Immutable UI state (presentation)

```kotlin
data class FeatureUiState(
    val isLoading: Boolean = false,
    val items: List<UiItem> = emptyList(),
    val error: UiError? = null,
)

sealed interface UiError {
    data object Network : UiError
    data class Message(val text: String) : UiError
}
```

Rules:
- State is a **single immutable value**.
- Collections are **immutable at the API boundary** (`List`, not `MutableList`).
- Prefer `UiError` (presentation) derived from `Failure` (domain).

### Sealed UI event (presentation)

```kotlin
sealed interface FeatureUiEvent {
    data object OnRetryClick : FeatureUiEvent
    data class OnQueryChanged(val query: String) : FeatureUiEvent
}
```

## ViewModel rules (must follow)

- **No `Context`** in `ViewModel`.
- Expose `StateFlow<UiState>` (and optionally `SharedFlow<UiEffect>` for one-offs).
- Handle UI events via a single `onEvent(event)` entrypoint.

Template:

```kotlin
class FeatureViewModel(
    private val observeItems: ObserveItemsUseCase,
    private val refreshItems: RefreshItemsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(FeatureUiState())
    val state: StateFlow<FeatureUiState> = _state

    fun onEvent(event: FeatureUiEvent) {
        when (event) {
            FeatureUiEvent.OnRetryClick -> refresh()
            is FeatureUiEvent.OnQueryChanged -> _state.update { it.copy(/* update */) }
        }
    }

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            observeItems()
                .collect { result ->
                    _state.update { current ->
                        when (result) {
                            is Result.Ok -> current.copy(isLoading = false, items = result.value, error = null)
                            is Result.Err -> current.copy(isLoading = false, error = result.failure.toUiError())
                        }
                    }
                }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = refreshItems()) {
                is Result.Ok -> Unit
                is Result.Err -> _state.update { it.copy(isLoading = false, error = result.failure.toUiError()) }
            }
        }
    }
}

private fun Failure.toUiError(): UiError = when (this) {
    Failure.Network -> UiError.Network
    Failure.NotFound -> UiError.Message("Not found")
    is Failure.Validation -> UiError.Message(reason)
    is Failure.Unknown -> UiError.Message("Unexpected error")
}
```

Guidance:
- Keep mapping `Failure → UiError` in presentation (or a dedicated `presentation/mapper`).
- Avoid long-running work on Main; rely on use cases to switch dispatchers appropriately.

## UseCase rules (domain)

- One responsibility only.
- Plain Kotlin class with `operator fun invoke(...)`.
- Use repository interfaces (domain-owned).
- Return `Result<T>` or `Flow<Result<T>>`.

Template:

```kotlin
class RefreshItemsUseCase(
    private val repository: ItemsRepository,
    private val io: IoDispatcher,
) {
    suspend operator fun invoke(): Result<Unit> = withContext(io.value) {
        repository.refresh()
    }
}
```

Dispatcher rules:
- Inject dispatchers (don’t hardcode `Dispatchers.IO` in domain).
- Provide `IoDispatcher` as a thin wrapper to keep domain decoupled:

```kotlin
fun interface IoDispatcher { val value: CoroutineDispatcher }
```

## Repository rules (domain + data)

### Domain repository interface

Repository interface lives in **Domain**:

```kotlin
interface ItemsRepository {
    fun observeItems(): Flow<Result<List<Item>>>
    suspend fun refresh(): Result<Unit>
}
```

### Data repository implementation (single source of truth)

Rules:
- Room is the **SSOT** for observed streams (UI observes DB).
- Refresh writes into Room in a transaction.
- DataStore holds **preferences/session/config**, not lists of entities.
- Coroutines only; no callbacks.

Pattern:
- `observeItems()` returns a Room-backed flow mapped to domain models.
- `refresh()` fetches (or recomputes), maps DTO → entity, upserts to Room.
- If using DataStore (e.g. selected term/user prefs), join it into the query or refresh params.

## Mapper classes (data)

Rules:
- DTO ↔ Entity ↔ Domain are mapped by **explicit mapper classes/functions**.
- Domain models should not contain Room annotations.

Suggested naming:
- `ItemEntityToDomainMapper`
- `ItemDtoToEntityMapper`

## Coroutines rules (must follow)

- Use `viewModelScope` in presentation.
- Use injected IO dispatcher for data and heavy domain work.
- Use structured concurrency: no `GlobalScope`, no fire-and-forget jobs.
- Prefer `coroutineScope {}` / `supervisorScope {}` in repositories when running parallel work.

## Error handling rules (end-to-end)

- **Data layer**: catch low-level exceptions; convert to typed `Failure`.
- **Domain layer**: return `Result` only; never throw for expected failures.
- **Presentation**: map failures to UI states/errors; UI displays from state only.

## Hilt wiring (preferred)

Rules:
- Bind repository impl to domain interface with `@Binds`.
- Provide dispatchers in DI.
- Room + DataStore provided in data/di module.

Suggested modules:
- `data/di/DataModule`
- `domain/di/DomainModule` (dispatchers, calculators)

## Testing templates (required section)

### UseCase unit tests

- Use `kotlinx-coroutines-test` (`runTest`) and a test dispatcher.
- Fake repository returns `Result.Ok` / `Result.Err`.
- Assert one responsibility (no extra side effects).

### Repository tests

- Prefer instrumentation for Room if needed; otherwise use Robolectric if configured.
- Validate SSOT: `observe*` is DB-backed and updates after `refresh()`.
- For DataStore: use `DataStoreFactory.create` with a temp file in tests (or project’s preferred test helper).

### ViewModel tests

- Use `runTest`, replace main dispatcher if project setup requires.
- Collect `state` with Turbine (if available) or manual collection.
- Drive via `onEvent(...)`, assert immutable state transitions.

