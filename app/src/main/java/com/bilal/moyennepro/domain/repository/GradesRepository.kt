package com.bilal.moyennepro.domain.repository

import com.bilal.moyennepro.domain.common.Result
import com.bilal.moyennepro.domain.model.Grade
import com.bilal.moyennepro.domain.model.Module
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for modules and grades.
 */
interface GradesRepository {
    /** Observe all modules for a given semester. */
    fun observeModules(semester: Int): Flow<Result<List<Module>>>

    /** Observe all grades (for combining with modules). */
    fun observeGrades(): Flow<Result<List<Grade>>>

    /** Upsert one module grade. */
    suspend fun upsertGrade(grade: Grade): Result<Unit>
}

