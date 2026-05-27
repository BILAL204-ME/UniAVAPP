---
name: android-testing
description: Generates professional, deterministic Android tests in Kotlin using JUnit5, Turbine, MockK, and kotlinx-coroutines-test. Use when the user asks to write tests, add unit tests, test a ViewModel/StateFlow, test a repository, test GradeCalculator/calculations, or mentions JUnit5, Turbine, MockK, or coroutine tests.
---

# Android Testing Skill

## Verbatim spec (must follow)

Generate professional tests.

Required:
- JUnit5
- Turbine
- MockK
- Coroutine tests

Generate:
- ViewModel tests
- Repository tests
- Calculator tests
- UI state tests

Rules:
- Arrange / Act / Assert
- Deterministic
- No flaky timing
- Cover edge cases

## Quick start

When asked to “add tests” or “test X”, do this:

1. Identify the unit under test: **ViewModel**, **Repository**, **GradeCalculator/calculator**, or **UI state reducer/mapping**.
2. Choose the correct style:
   - **ViewModel**: StateFlow + events → assert **state transitions**.
   - **Repository**: verify **contract + mapping + error handling** (and SSOT behavior if applicable).
   - **Calculator**: pure inputs/outputs → exhaustive **edge-case** suite.
   - **UI state**: mapping/reducer function → assert **immutable state** outputs.
3. Implement tests with:
   - `kotlinx.coroutines.test.runTest`
   - Turbine for `Flow`/`StateFlow`
   - MockK for collaborators
4. Enforce:
   - **Arrange / Act / Assert** sections (explicit).
   - **No delays** (`delay`, `Thread.sleep`) and no real time.
   - Deterministic dispatchers/schedulers (test dispatcher + scheduler).
   - Clear edge cases + failure paths.

## Hard rules (non-negotiable)

- **JUnit5 only**: use `org.junit.jupiter.api.*` annotations/assertions.
- **Coroutine tests only**: use `kotlinx.coroutines.test` (`runTest`, test dispatcher, scheduler control).
- **No flaky timing**:
  - Never use `delay(...)`, `Thread.sleep(...)`, or timeouts to “wait for state”.
  - Prefer `advanceUntilIdle()` / `runCurrent()` when needed.
- **AAA only**: each test has clear **Arrange / Act / Assert**.
- **Stable assertions**:
  - Assert exact states/emissions (or well-defined subsets), not “eventually” semantics.
  - Prefer comparing full `UiState` values when practical.
- **Edge cases required**:
  - Empty inputs, boundary values, invalid values, rounding/precision, overflow-safe behavior (when applicable).
  - Error paths from dependencies (exceptions mapped to domain failures).
- **No business logic in UI**: UI tests here are **not** Compose UI tests; they are **UI state** tests (reducers/mappers/state transitions).

## Required dependency patterns

Use these patterns by default:

- **MockK**:
  - `mockk(relaxed = true)` for collaborators unless strictness matters.
  - `coEvery { ... } returns ...` for suspending functions.
  - `every { flow } returns flowOf(...)` (or `flow { emit(...) }`) for Flows.
  - Verify with `coVerify { ... }` / `verify { ... }`.
  - Clear mocks when needed; avoid global state.

- **Turbine**:
  - Collect flows with `test { ... }`.
  - Prefer `awaitItem()` and `expectNoEvents()` / `awaitComplete()` where appropriate.
  - Avoid long timeouts; rely on `runTest` scheduler control instead.

- **Coroutine test control**:
  - Use a deterministic dispatcher/scheduler.
  - If the production code injects dispatchers, inject a `StandardTestDispatcher(testScheduler)`.
  - If Main is involved, use a test Main dispatcher rule/extension (see templates below).

## Templates

### ViewModel test template (StateFlow + Turbine)

Use this structure:

```kotlin
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val observeItems = mockk<ObserveItemsUseCase>()
    private val refreshItems = mockk<RefreshItemsUseCase>()

    @Test
    fun `when started emits loading then content`() = runTest(testDispatcher) {
        // Arrange
        coEvery { observeItems() } returns flowOf(
            Result.Ok(listOf(Item("a"))),
        )
        coEvery { refreshItems() } returns Result.Ok(Unit)

        val vm = ExampleViewModel(
            observeItems = observeItems,
            refreshItems = refreshItems,
        )

        // Act + Assert
        vm.state.test {
            assertEquals(ExampleUiState(), awaitItem())
            advanceUntilIdle()
            assertEquals(
                ExampleUiState(isLoading = false, items = listOf(UiItem("a")), error = null),
                awaitItem(),
            )
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { observeItems() }
    }
}
```

Rules:
- If init triggers collection, assert the **initial emission** then subsequent emissions.
- Prefer explicit `advanceUntilIdle()` before reading the next item when the VM uses launches.
- Never “wait” with timeouts/delays.

### Repository test template (contract + mapping + failures)

Focus on:
- **Outputs** (domain models) match expected mapping.
- **Errors** are mapped deterministically.
- **SSOT behavior** (if the repo is Room-backed): observe → refresh writes → observe updates.

```kotlin
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemsRepositoryTest {

    private val testDispatcher = StandardTestDispatcher()
    private val local = mockk<ItemsLocalDataSource>()
    private val remote = mockk<ItemsRemoteDataSource>()
    private val mapper = ItemsMapper()

    @Test
    fun `observeItems maps entities to domain`() = runTest(testDispatcher) {
        // Arrange
        coEvery { local.observeEntities() } returns flowOf(listOf(ItemEntity(id = "1", name = "x")))
        val repo = ItemsRepositoryImpl(local = local, remote = remote, mapper = mapper)

        // Act + Assert
        repo.observeItems().test {
            assertEquals(
                Result.Ok(listOf(Item(id = "1", name = "x"))),
                awaitItem(),
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `refresh maps remote dto to entity and upserts`() = runTest(testDispatcher) {
        // Arrange
        coEvery { remote.fetchItems() } returns listOf(ItemDto(id = "1", name = "x"))
        coEvery { local.upsert(any()) } returns Unit
        val repo = ItemsRepositoryImpl(local = local, remote = remote, mapper = mapper)

        // Act
        val result = repo.refresh()
        advanceUntilIdle()

        // Assert
        assertEquals(Result.Ok(Unit), result)
        coVerify(exactly = 1) { local.upsert(listOf(ItemEntity(id = "1", name = "x"))) }
    }
}
```

### GradeCalculator / calculator test template (edge cases)

For calculators, tests must be **pure**, **deterministic**, and cover edge cases.

Checklist:
- Boundary values (0, min, max).
- Empty lists / single element.
- Precision/rounding (expected rounding mode).
- Invalid inputs (negative, out-of-range): assert the chosen behavior (failure type or clamped result).

```kotlin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GradeCalculatorTest {

    @Test
    fun `average of empty list returns zero`() {
        // Arrange
        val calculator = GradeCalculator()

        // Act
        val result = calculator.average(emptyList())

        // Assert
        assertEquals(0.0, result)
    }
}
```

### UI state tests (reducers / mapping)

If there’s a function like `reduce(state, event)` or a mapper `Failure → UiError`, test it as a pure function.

```kotlin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FailureToUiErrorTest {

    @Test
    fun `network failure maps to UiError_Network`() {
        // Arrange
        val failure = Failure.Network

        // Act
        val uiError = failure.toUiError()

        // Assert
        assertEquals(UiError.Network, uiError)
    }
}
```

## Output format rules (when you generate tests)

- Create a separate test file per class under test when practical:
  - `*ViewModelTest.kt`
  - `*RepositoryTest.kt`
  - `GradeCalculatorTest.kt`
  - `*UiStateTest.kt` / `*MapperTest.kt`
- Use descriptive test names. Prefer backticked names in Kotlin: ``fun `when X then Y`()``.
- Keep each test focused on one behavior.
- Always include at least one **edge-case test** per behavior group.

