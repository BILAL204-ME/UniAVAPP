package com.bilal.moyennepro.domain.model

/**
 * Computed output for one module, combining module info, raw grades and computed values.
 */
data class ModuleResult(
    val module: Module,
    val grade: Grade,
    val ccAverage: Float?,
    val finalGrade: Float?,
    val isPassing: Boolean,
)

