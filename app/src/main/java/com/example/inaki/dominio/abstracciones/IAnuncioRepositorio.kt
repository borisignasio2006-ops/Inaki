package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.Anuncio
import kotlinx.coroutines.flow.Flow

interface IAnuncioRepositorio {
    fun observarTodos(): Flow<List<Anuncio>>
    fun observarPublicados(): Flow<List<Anuncio>>
    fun observarPorDueno(usuarioId: Int): Flow<List<Anuncio>>
    fun observarPorId(id: Int): Flow<Anuncio?>
    suspend fun obtenerPorId(id: Int): Anuncio?
    suspend fun guardar(anuncio: Anuncio, duenoId: Int): Int
    suspend fun actualizarEstado(anuncio: Anuncio)
    suspend fun duenoIdDeAnuncio(anuncioId: Int): Int?
}
