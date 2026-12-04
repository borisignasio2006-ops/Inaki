package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inaki.data.local.entidades.AlertaBusquedaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertaDao {
    @Query("SELECT * FROM alertas WHERE usuarioId = :usuarioId")
    fun observarPorUsuario(usuarioId: Int): Flow<List<AlertaBusquedaEntity>>

    @Query("SELECT * FROM alertas")
    fun observarTodas(): Flow<List<AlertaBusquedaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(alerta: AlertaBusquedaEntity): Long

    @Query("DELETE FROM alertas WHERE id = :alertaId")
    suspend fun eliminar(alertaId: Int)

    @Query("UPDATE alertas SET activa = :activa WHERE id = :alertaId")
    suspend fun cambiarActiva(alertaId: Int, activa: Boolean)
}
