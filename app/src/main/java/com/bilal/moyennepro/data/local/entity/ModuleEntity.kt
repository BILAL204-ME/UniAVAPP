package com.bilal.moyennepro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val semester: Int,
    val coefficient: Int,
    val ccWeight: Float,
    val examWeight: Float,
    val hasTd: Boolean,
    val hasTp: Boolean,
)

