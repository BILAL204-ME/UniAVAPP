---
name: algerian-university-grade-engine
description: Implements the Algerian university grading engine in pure Kotlin with deterministic rounding, null-safety, coefficient weighting, and a complete unit test matrix. Use when implementing GradeCalculator logic, computing module finals, semester averages, pass/fail, color ranges, or handling edge cases like missing exam, empty CC, rattrapage, and coefficient weighting.
disable-model-invocation: true
---

# Algerian University Grade Engine Skill

## Verbatim spec (must follow)

Implement the grade system exactly.

Formula:
Final = 0.33 * CC + 0.67 * Exam

English modules:
Final = Exam

Semester Average:
Σ(Final * Coeff) / Σ(Coeff)

Passing:
>= 10.00

Grade Ranges:
<10 → Red
10–11.99 → Orange
>=12 → Green

Requirements:
- Pure Kotlin
- Deterministic
- Fully tested
- No Android imports
- Null-safe

Edge Cases:
- Empty CC
- Missing Exam
- 0 grades
- 20 grades
- Rattrapage grades
- Coefficient weighting

## Quick start (how to implement)

### Hard rules

- Put all calculations behind **one entrypoint**: `GradeCalculator`.
- Keep the implementation **pure Kotlin** (no `android.*`, no Compose, no `Context`).
- Prefer **explicit rounding rules**; never rely on floating-point formatting for correctness.
- Null-safety is required: missing inputs must not crash.

### Data model (recommended)

- **Input**: module metadata + raw grades (nullable CC, mandatory exam unless explicitly marked missing).
- **Output**: computed `final`, `rangeColor`, `isPassing`, and `semesterAverage` for a list.

Use sealed types for invalid input instead of throwing.

### Determinism + rounding (required)

Pick one deterministic rounding strategy and use it everywhere:

- Use `BigDecimal` with explicit `MathContext` and `RoundingMode`.
- Recommend `scale = 2`, `RoundingMode.HALF_UP` for displayed and threshold comparisons.
- Compare pass/fail and color thresholds using the **rounded** value at scale 2.

### Edge-case policies (required to be explicit)

When implementing, you must hard-code and test these policies (no “TODO”):

- **Empty CC**: treat as \(0.00\) for non-English modules (still requires Exam).
- **Missing Exam**: final cannot be computed → return a typed error (`MissingExam`).
- **0 grades**: semester average cannot be computed → typed error (`EmptySemester`).
- **Coeff weighting**: semester average uses \(Final * Coeff\); ignore modules with `coeff <= 0` by returning typed error (`InvalidCoefficient`) or failing the whole computation (choose one and test it).
- **Rattrapage**: compute final using an explicit policy:
  - default policy: **replace Exam with RattrapageExam when present**
  - do not silently “take max” unless the product spec says so; if you implement “max”, it must be a named policy and fully tested.

## Required API shape (templates)

Implement a `GradeCalculator` with pure functions.

### Domain types (suggested)

```kotlin
import java.math.BigDecimal

@JvmInline
value class Grade private constructor(val value: BigDecimal) {
    companion object {
        fun of(value: BigDecimal): Grade = Grade(value)
    }
}

enum class ModuleType { ENGLISH, STANDARD }

data class ModuleInput(
    val moduleId: String,
    val type: ModuleType,
    val coefficient: Int,
    val cc: BigDecimal?,          // null => empty CC
    val exam: BigDecimal?,        // null => missing exam (error)
    val rattrapageExam: BigDecimal? = null,
)

sealed interface GradeError {
    data class MissingExam(val moduleId: String) : GradeError
    data class InvalidCoefficient(val moduleId: String, val coefficient: Int) : GradeError
    data object EmptySemester : GradeError
}

enum class GradeRangeColor { RED, ORANGE, GREEN }
```

### Calculator entrypoints (suggested)

```kotlin
import java.math.BigDecimal

interface GradeCalculator {
    fun moduleFinal(input: ModuleInput): Either<GradeError, BigDecimal>
    fun semesterAverage(inputs: List<ModuleInput>): Either<GradeError, BigDecimal>
    fun rangeColor(final: BigDecimal): GradeRangeColor
    fun isPassing(final: BigDecimal): Boolean
}
```

Notes:
- `Either` can be your project’s existing result type; otherwise create a tiny local sealed `Either`.
- Use `BigDecimal` end-to-end to keep the engine deterministic.

## Computation rules (must implement exactly)

### Module final

- If `type == ENGLISH`: `final = effectiveExam`
- Else: `final = 0.33 * ccOrZero + 0.67 * effectiveExam`

Where:
- `ccOrZero = cc ?: 0.00`
- `effectiveExam = rattrapageExam ?: exam`
- If `effectiveExam == null` → `MissingExam(moduleId)`

### Semester average

\[
Avg = \frac{\sum (final_i \cdot coeff_i)}{\sum coeff_i}
\]

- Inputs list empty → `EmptySemester`
- Coefficients must be positive based on your chosen policy (see edge-case policies).

### Passing + ranges

Use the **rounded(2)** final:

- Passing: `>= 10.00`
- Color:
  - `< 10.00` → `RED`
  - `10.00 .. 11.99` → `ORANGE`
  - `>= 12.00` → `GREEN`

## Testing requirements (must do)

Write pure JVM unit tests (no Android, no instrumentation):

- **ModuleFinal tests**
  - Standard module: CC empty (null) + exam present
  - Standard module: exam missing
  - English module: ignores CC, uses exam only
  - Rattrapage present: replaces exam (and is used for English too)
  - Grade values: 0.00 and 20.00 boundaries
  - Rounding at 2 decimals on representative values (e.g. CC=10, Exam=11)

- **SemesterAverage tests**
  - Empty list → `EmptySemester`
  - Single module coeff 1
  - Multiple modules with different coeffs (weighting correctness)
  - Coeff policy test: coeff 0 or negative
  - “20 grades” stress: list of 20 modules with stable, deterministic result

Place additional expected-values and tricky test vectors in `reference.md`.

## Additional resources

- Full spec + test vectors: [reference.md](reference.md)
