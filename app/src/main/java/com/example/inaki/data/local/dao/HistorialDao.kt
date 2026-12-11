package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inaki.data.local.entidades.HistorialBusquedaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {
    @Query("SELECT * FROM historial_busqueda WHERE usuarioId = :usuarioId ORDER BY fecha DESC LIMIT 10")
    fun observarPorUsuario(usuarioId: Int): Flow<List<HistorialBusquedaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(historial: HistorialBusquedaEntity)

    @Query("DELETE FROM historial_busqueda WHERE usuarioId = :usuarioId")
    suspend fun limpiar(usuarioId: Int)
}
