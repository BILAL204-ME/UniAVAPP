package com.bilal.moyennepro.domain.usecase

import com.bilal.moyennepro.domain.common.Result
import com.bilal.moyennepro.domain.model.Grade
import com.bilal.moyennepro.domain.repository.GradesRepository
import javax.inject.Inject

class UpdateGradeUseCase @Inject constructor(
    private val repository: GradesRepository,
) {
    suspend operator fun invoke(grade: Grade): Result<Unit> = repository.upsertGrade(grade)
}

