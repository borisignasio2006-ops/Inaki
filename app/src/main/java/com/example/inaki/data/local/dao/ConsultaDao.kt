package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.inaki.data.local.entidades.ConsultaEntity
import com.example.inaki.data.local.entidades.VisitaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsultaDao {
    @Transaction
    @Query("SELECT * FROM consultas WHERE usuarioId = :usuarioId")
    fun observarPorBuscador(usuarioId: Int): Flow<List<ConsultaConDetalles>>

    @Transaction
    @Query("SELECT c.* FROM consultas c INNER JOIN anuncios a ON c.anuncioId = a.id WHERE a.duenoId = :duenoId")
    fun observarPorDuenoDeAnuncio(duenoId: Int): Flow<List<ConsultaConDetalles>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(consulta: ConsultaEntity): Long

    @Query("UPDATE consultas SET estado = :estado WHERE id = :consultaId")
    suspend fun actualizarEstado(consultaId: Int, estado: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVisita(visita: VisitaEntity): Long

    @Update
    suspend fun actualizarVisita(visita: VisitaEntity)
}
