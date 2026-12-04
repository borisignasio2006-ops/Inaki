package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.inaki.data.local.entidades.ReporteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReporteDao {
    @Transaction
    @Query("SELECT * FROM reportes")
    fun observarTodos(): Flow<List<ReporteConAnuncio>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(reporte: ReporteEntity): Long

    @Query("UPDATE reportes SET estado = :estado WHERE id = :reporteId")
    suspend fun actualizarEstado(reporteId: Int, estado: String)
}
