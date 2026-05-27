package com.bilal.moyennepro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey val moduleId: String,
    val examGrade: Float?,
    val tdGrades: List<Float>,
    val tpGrades: List<Float>,
    val isLocked: Boolean,
    val isRattrapage: Boolean,
)

