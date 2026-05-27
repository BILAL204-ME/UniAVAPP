package com.bilal.moyennepro.domain.model

/**
 * Domain model representing a university module.
 */
data class Module(
    val id: String,
    val name: String,
    val semester: Int,
    val coefficient: Int,
    val ccWeight: Float,
    val examWeight: Float,
    val hasTd: Boolean,
    val hasTp: Boolean,
)

