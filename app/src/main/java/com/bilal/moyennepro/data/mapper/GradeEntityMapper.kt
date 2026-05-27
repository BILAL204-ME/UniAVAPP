package com.bilal.moyennepro.data.mapper

import com.bilal.moyennepro.data.local.entity.GradeEntity
import com.bilal.moyennepro.domain.model.Grade

internal fun GradeEntity.toDomain(): Grade =
    Grade(
        moduleId = moduleId,
        examGrade = examGrade,
        tdGrades = tdGrades,
        tpGrades = tpGrades,
        isLocked = isLocked,
        isRattrapage = isRattrapage,
    )

internal fun Grade.toEntity(): GradeEntity =
    GradeEntity(
        moduleId = moduleId,
        examGrade = examGrade,
        tdGrades = tdGrades,
        tpGrades = tpGrades,
        isLocked = isLocked,
        isRattrapage = isRattrapage,
    )

