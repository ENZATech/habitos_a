package com.enzatech.habitos.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeAreaDao {
    @Query("SELECT * FROM life_areas ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<LifeAreaEntity>>

    @Query("SELECT * FROM life_areas ORDER BY sortOrder ASC")
    suspend fun getAll(): List<LifeAreaEntity>

    @Query("SELECT * FROM life_areas WHERE id = :id")
    suspend fun getById(id: Long): LifeAreaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(areas: List<LifeAreaEntity>)

    @Query("DELETE FROM life_areas")
    suspend fun deleteAll()
}
