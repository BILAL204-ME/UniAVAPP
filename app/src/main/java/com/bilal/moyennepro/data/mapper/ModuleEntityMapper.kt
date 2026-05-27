package com.bilal.moyennepro.data.mapper

import com.bilal.moyennepro.data.local.entity.ModuleEntity
import com.bilal.moyennepro.domain.model.Module

internal fun ModuleEntity.toDomain(): Module =
    Module(
        id = id,
        name = name,
        semester = semester,
        coefficient = coefficient,
        ccWeight = ccWeight,
        examWeight = examWeight,
        hasTd = hasTd,
        hasTp = hasTp,
    )

internal fun Module.toEntity(): ModuleEntity =
    ModuleEntity(
        id = id,
        name = name,
        semester = semester,
        coefficient = coefficient,
        ccWeight = ccWeight,
        examWeight = examWeight,
        hasTd = hasTd,
        hasTp = hasTp,
    )
