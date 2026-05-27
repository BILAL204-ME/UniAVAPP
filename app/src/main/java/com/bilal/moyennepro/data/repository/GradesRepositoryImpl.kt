package com.bilal.moyennepro.data.repository

import com.bilal.moyennepro.data.local.dao.GradeDao
import com.bilal.moyennepro.data.local.dao.ModuleDao
import com.bilal.moyennepro.data.mapper.toDomain
import com.bilal.moyennepro.data.mapper.toEntity
import com.bilal.moyennepro.domain.common.Failure
import com.bilal.moyennepro.domain.common.Result
import com.bilal.moyennepro.domain.model.Grade
import com.bilal.moyennepro.domain.model.Module
import com.bilal.moyennepro.domain.repository.GradesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GradesRepositoryImpl @Inject constructor(
    private val moduleDao: ModuleDao,
    private val gradeDao: GradeDao,
) : GradesRepository {

    override fun observeModules(semester: Int): Flow<Result<List<Module>>> =
        moduleDao.observeBySemester(semester)
            .map { entities -> Result.Ok(entities.map { it.toDomain() }) as Result<List<Module>> }
            .catch { t -> emit(Result.Err(Failure.Unknown(t))) }

    override fun observeGrades(): Flow<Result<List<Grade>>> =
        gradeDao.observeAll()
            .map { entities -> Result.Ok(entities.map { it.toDomain() }) as Result<List<Grade>> }
            .catch { t -> emit(Result.Err(Failure.Unknown(t))) }

    override suspend fun upsertGrade(grade: Grade): Result<Unit> =
        try {
            gradeDao.upsert(grade.toEntity())
            Result.Ok(Unit)
        } catch (t: Throwable) {
            Result.Err(Failure.Unknown(t))
        }
}

