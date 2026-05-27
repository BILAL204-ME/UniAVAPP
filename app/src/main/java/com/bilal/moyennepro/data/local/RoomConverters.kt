package com.bilal.moyennepro.data.local

import androidx.room.TypeConverter

internal class RoomConverters {
    @TypeConverter
    fun floatListToString(value: List<Float>): String = value.joinToString(separator = ",")

    @TypeConverter
    fun stringToFloatList(value: String): List<Float> {
        if (value.isBlank()) return emptyList()
        return value.split(",")
            .mapNotNull { token -> token.trim().takeIf { it.isNotEmpty() }?.toFloatOrNull() }
    }
}

