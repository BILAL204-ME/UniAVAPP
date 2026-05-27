package com.bilal.moyennepro.domain.model

/**
 * Domain model representing a student's grades for a module.
 */
data class Grade(
    val moduleId: String,
    val examGrade: Float?,
    val tdGrades: List<Float>,
    val tpGrades: List<Float>,
    val isLocked: Boolean,
    val isRattrapage: Boolean,
)

