package com.bilal.moyennepro.domain.calculator

import kotlin.math.roundToInt

/**
 * Centralized grade calculations for MoyennePro.
 *
 * All grade computations in the app MUST go through this calculator.
 */
object GradeCalculator {

    private const val MIN_GRADE = 0f
    private const val MAX_GRADE = 20f

    /**
     * Calculates the Continuous Assessment (CC) average from TD and TP grades.
     *
     * @return the average in \([0, 20]\) or null when no grades exist.
     */
    fun calculateCC(tdGrades: List<Float>, tpGrades: List<Float>): Float? {
        val all = tdGrades + tpGrades
        if (all.isEmpty()) return null
        val avg = all.average().toFloat()
        return avg.coerceIn(MIN_GRADE, MAX_GRADE)
    }

    /**
     * Calculates the final module grade.
     *
     * Rules:
     * - If exam grade is null → null
     * - If ccWeight is 0 → exam grade (e.g. Anglais)
     * - Otherwise CC must be present → ccWeight*CC + examWeight*Exam
     *
     * @return the final grade clamped to \([0, 20]\), or null when missing required inputs.
     */
    fun calculateFinalGrade(
        ccAverage: Float?,
        examGrade: Float?,
        ccWeight: Float,
        examWeight: Float,
    ): Float? {
        val exam = examGrade?.coerceIn(MIN_GRADE, MAX_GRADE) ?: return null

        if (ccWeight == 0f) return exam

        val cc = ccAverage?.coerceIn(MIN_GRADE, MAX_GRADE) ?: return null
        val final = ccWeight * cc + examWeight * exam
        return final.coerceIn(MIN_GRADE, MAX_GRADE)
    }

    /**
     * Calculates the weighted semester average.
     *
     * Modules with null final grades are skipped.
     *
     * @return the weighted average clamped to \([0, 20]\), or null if no modules have a final grade.
     */
    fun calculateSemesterAverage(finalGradesWithCoefficients: List<Pair<Float?, Int>>): Float? {
        val withGrades = finalGradesWithCoefficients
            .mapNotNull { (final, coeff) -> final?.let { it.coerceIn(MIN_GRADE, MAX_GRADE) to coeff } }
            .filter { (_, coeff) -> coeff > 0 }

        if (withGrades.isEmpty()) return null

        val weightedSum = withGrades.sumOf { (final, coeff) -> (final * coeff).toDouble() }
        val totalCoeff = withGrades.sumOf { (_, coeff) -> coeff }
        return (weightedSum / totalCoeff).toFloat().coerceIn(MIN_GRADE, MAX_GRADE)
    }

    /**
     * Computes the required exam grade to reach a target final grade.
     *
     * For standard modules: Final = ccWeight*CC + examWeight*Exam
     * For Anglais-like modules (ccWeight=0): required exam == target.
     *
     * @return required exam grade clamped to \([0, 20]\), or null if not solvable (missing CC for standard).
     */
    fun requiredExamGrade(
        ccAverage: Float?,
        ccWeight: Float,
        examWeight: Float,
        targetFinal: Float = 10f,
    ): Float? {
        if (examWeight == 0f) return null

        val target = targetFinal.coerceIn(MIN_GRADE, MAX_GRADE)

        if (ccWeight == 0f) return target

        val cc = ccAverage?.coerceIn(MIN_GRADE, MAX_GRADE) ?: return null
        val required = (target - ccWeight * cc) / examWeight
        return required.coerceIn(MIN_GRADE, MAX_GRADE)
    }

    /**
     * Utility for stable display formatting without leaking locale-specific formatting in domain.
     *
     * @return a value rounded to 2 decimals (e.g., 10.67f).
     */
    fun round2(value: Float): Float {
        val scaled = value * 100f
        return (scaled.roundToInt() / 100f)
    }
}

