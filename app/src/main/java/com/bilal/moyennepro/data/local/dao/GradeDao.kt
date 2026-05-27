package com.bilal.moyennepro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bilal.moyennepro.data.local.entity.GradeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades")
    fun observeAll(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE moduleId = :moduleId LIMIT 1")
    fun observeByModuleId(moduleId: String): Flow<GradeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: GradeEntity)
}

