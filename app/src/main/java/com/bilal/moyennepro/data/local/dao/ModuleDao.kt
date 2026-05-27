package com.bilal.moyennepro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bilal.moyennepro.data.local.entity.ModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {
    @Query("SELECT * FROM modules WHERE semester = :semester ORDER BY coefficient DESC, name ASC")
    fun observeBySemester(semester: Int): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules ORDER BY semester ASC, coefficient DESC, name ASC")
    fun observeAll(): Flow<List<ModuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ModuleEntity>)

    @Query("SELECT COUNT(*) FROM modules")
    suspend fun count(): Int
}

