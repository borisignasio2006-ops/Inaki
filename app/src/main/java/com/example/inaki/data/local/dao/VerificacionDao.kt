package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.inaki.data.local.entidades.VerificacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VerificacionDao {
    @Query("SELECT * FROM verificaciones")
    fun observarTodas(): Flow<List<VerificacionEntity>>

    @Query("SELECT * FROM verificaciones WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId)")
    fun observarPorUsuario(usuarioId: Int): Flow<List<VerificacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(verificacion: VerificacionEntity): Long

    @Query("UPDATE verificaciones SET estado = :estado WHERE id = :verificacionId")
    suspend fun actualizarEstado(verificacionId: Int, estado: String)
}
