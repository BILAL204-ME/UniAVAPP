package com.bilal.moyennepro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bilal.moyennepro.data.local.dao.GradeDao
import com.bilal.moyennepro.data.local.dao.ModuleDao
import com.bilal.moyennepro.data.local.entity.GradeEntity
import com.bilal.moyennepro.data.local.entity.ModuleEntity

@Database(
    entities = [
        ModuleEntity::class,
        GradeEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun gradeDao(): GradeDao
}

