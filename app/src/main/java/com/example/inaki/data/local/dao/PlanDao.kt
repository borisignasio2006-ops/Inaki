package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inaki.data.local.entidades.PlanPublicacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Query("SELECT * FROM planes")
    fun observarTodos(): Flow<List<PlanPublicacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(planes: List<PlanPublicacionEntity>)
}
