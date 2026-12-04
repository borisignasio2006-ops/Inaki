package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inaki.data.local.entidades.ZonaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ZonaDao {
    @Query("SELECT * FROM zonas")
    fun observarTodas(): Flow<List<ZonaEntity>>

    @Query("SELECT * FROM zonas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): ZonaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(zonas: List<ZonaEntity>)
}
