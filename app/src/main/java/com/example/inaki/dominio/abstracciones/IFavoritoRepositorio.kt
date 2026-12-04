package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.Favorito
import kotlinx.coroutines.flow.Flow

interface IFavoritoRepositorio {
    fun observarPorUsuario(usuarioId: Int): Flow<List<Favorito>>
    suspend fun agregar(usuarioId: Int, anuncioId: Int)
    suspend fun quitar(usuarioId: Int, anuncioId: Int)
}
