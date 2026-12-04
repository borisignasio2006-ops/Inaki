package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.inaki.data.local.entidades.FavoritoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {
    @Transaction
    @Query("SELECT * FROM favoritos WHERE usuarioId = :usuarioId")
    fun observarPorUsuario(usuarioId: Int): Flow<List<FavoritoConAnuncio>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE usuarioId = :usuarioId AND anuncioId = :anuncioId")
    suspend fun eliminar(usuarioId: Int, anuncioId: Int)
}
