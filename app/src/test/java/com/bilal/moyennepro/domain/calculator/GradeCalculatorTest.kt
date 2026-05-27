package com.bilal.moyennepro.domain.calculator

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GradeCalculatorTest {

    @Test
    fun `calculateCC returns null when no TD and TP`() {
        // Arrange
        val td = emptyList<Float>()
        val tp = emptyList<Float>()

        // Act
        val result = GradeCalculator.calculateCC(tdGrades = td, tpGrades = tp)

        // Assert
        assertNull(result)
    }

    @Test
    fun `calculateCC averages TD and TP together`() {
        // Arrange
        val td = listOf(10f, 12f)
        val tp = listOf(8f)

        // Act
        val result = GradeCalculator.calculateCC(tdGrades = td, tpGrades = tp)

        // Assert
        assertEquals(10f, result)
    }

    @Test
    fun `calculateFinalGrade returns null when exam missing`() {
        // Arrange
        val cc = 12f
        val exam: Float? = null

        // Act
        val result = GradeCalculator.calculateFinalGrade(
            ccAverage = cc,
            examGrade = exam,
            ccWeight = 0.33f,
            examWeight = 0.67f,
        )

        // Assert
        assertNull(result)
    }

    @Test
    fun `calculateFinalGrade returns exam when ccWeight is zero (Anglais)`() {
        // Arrange
        val exam = 14f

        // Act
        val result = GradeCalculator.calculateFinalGrade(
            ccAverage = null,
            examGrade = exam,
            ccWeight = 0f,
            examWeight = 1f,
        )

        // Assert
        assertEquals(14f, result)
    }

    @Test
    fun `calculateFinalGrade returns null when CC missing for standard module`() {
        // Arrange
        val exam = 14f

        // Act
        val result = GradeCalculator.calculateFinalGrade(
            ccAverage = null,
            examGrade = exam,
            ccWeight = 0.33f,
            examWeight = 0.67f,
        )

        // Assert
        assertNull(result)
    }

    @Test
    fun `calculateFinalGrade applies weights for standard module`() {
        // Arrange
        val cc = 9f
        val exam = 12f

        // Act
        val result = GradeCalculator.calculateFinalGrade(
            ccAverage = cc,
            examGrade = exam,
            ccWeight = 0.33f,
            examWeight = 0.67f,
        )

        // Assert
        // 0.33*9 + 0.67*12 = 2.97 + 8.04 = 11.01
        assertEquals(11.01f, result)
    }

    @Test
    fun `calculateFinalGrade clamps to 0 to 20`() {
        // Arrange
        val cc = 20f
        val exam = 20f

        // Act
        val result = GradeCalculator.calculateFinalGrade(
            ccAverage = cc,
            examGrade = exam,
            ccWeight = 1f,
            examWeight = 1f,
        )

        // Assert
        assertEquals(20f, result)
    }

    @Test
    fun `calculateSemesterAverage returns null when no final grades`() {
        // Arrange
        val items = listOf(null to 3, null to 2)

        // Act
        val result = GradeCalculator.calculateSemesterAverage(items)

        // Assert
        assertNull(result)
    }

    @Test
    fun `calculateSemesterAverage computes weighted average skipping null grades`() {
        // Arrange
        val items = listOf(
            10f to 3,
            null to 2,
            14f to 1,
        )

        // Act
        val result = GradeCalculator.calculateSemesterAverage(items)

        // Assert
        // (10*3 + 14*1) / (3+1) = (30+14)/4 = 11
        assertEquals(11f, result)
    }

    @Test
    fun `requiredExamGrade returns null when examWeight is zero`() {
        // Arrange
        val cc = 12f

        // Act
        val result = GradeCalculator.requiredExamGrade(
            ccAverage = cc,
            ccWeight = 0.33f,
            examWeight = 0f,
            targetFinal = 10f,
        )

        // Assert
        assertNull(result)
    }

    @Test
    fun `requiredExamGrade returns target when ccWeight is zero`() {
        // Arrange
        val target = 10f

        // Act
        val result = GradeCalculator.requiredExamGrade(
            ccAverage = null,
            ccWeight = 0f,
            examWeight = 1f,
            targetFinal = target,
        )

        // Assert
        assertEquals(10f, result)
    }

    @Test
    fun `requiredExamGrade returns null when CC missing for standard module`() {
        // Act
        val result = GradeCalculator.requiredExamGrade(
            ccAverage = null,
            ccWeight = 0.33f,
            examWeight = 0.67f,
            targetFinal = 10f,
        )

        // Assert
        assertNull(result)
    }

    @Test
    fun `requiredExamGrade solves equation and clamps to 0 to 20`() {
        // Arrange
        val cc = 20f

        // Act
        val result = GradeCalculator.requiredExamGrade(
            ccAverage = cc,
            ccWeight = 0.33f,
            examWeight = 0.67f,
            targetFinal = 10f,
        )

        // Assert
        // (10 - 0.33*20)/0.67 = (10 - 6.6)/0.67 = 5.0746...
        val actual = requireNotNull(result)
        assertEquals(5.0746268f, actual, 1e-5f)
    }

    @Test
    fun `requiredExamGrade clamps negative required exam to 0`() {
        // Arrange
        val cc = 20f

        // Act
        val result = GradeCalculator.requiredExamGrade(
            ccAverage = cc,
            ccWeight = 1f,
            examWeight = 1f,
            targetFinal = 0f,
        )

        // Assert
        assertEquals(0f, result)
    }
}

