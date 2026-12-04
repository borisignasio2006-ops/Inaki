package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.inaki.data.local.entidades.AnuncioEntity
import com.example.inaki.data.local.entidades.FotoEntity
import com.example.inaki.data.local.entidades.InmuebleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnuncioDao {
    @Transaction
    @Query("SELECT * FROM anuncios")
    fun observarTodos(): Flow<List<AnuncioConDetalle>>

    @Transaction
    @Query("SELECT * FROM anuncios WHERE estado = 'PUBLICADO'")
    fun observarPublicados(): Flow<List<AnuncioConDetalle>>

    @Transaction
    @Query("SELECT * FROM anuncios WHERE duenoId = :usuarioId")
    fun observarPorDueno(usuarioId: Int): Flow<List<AnuncioConDetalle>>

    @Transaction
    @Query("SELECT * FROM anuncios WHERE id = :id LIMIT 1")
    fun observarPorId(id: Int): Flow<AnuncioConDetalle?>

    @Transaction
    @Query("SELECT * FROM anuncios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): AnuncioConDetalle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAnuncio(anuncio: AnuncioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarInmueble(inmueble: InmuebleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarFotos(fotos: List<FotoEntity>)

    @Query("DELETE FROM fotos WHERE inmuebleId = :inmuebleId")
    suspend fun eliminarFotosDeInmueble(inmuebleId: Int)

    @Update
    suspend fun actualizarAnuncio(anuncio: AnuncioEntity)

    @Query("SELECT duenoId FROM anuncios WHERE id = :anuncioId LIMIT 1")
    suspend fun duenoIdDeAnuncio(anuncioId: Int): Int?
}
