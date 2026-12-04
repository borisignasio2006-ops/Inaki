package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.enums.EstadoVerificacion
import com.example.inaki.dominio.modelo.Verificacion
import kotlinx.coroutines.flow.Flow

interface IVerificacionRepositorio {
    fun observarTodas(): Flow<List<Verificacion>>
    fun observarPorUsuario(usuarioId: Int): Flow<List<Verificacion>>
    suspend fun guardarDeUsuario(usuarioId: Int, v: Verificacion): Int
    suspend fun guardarDeAnuncio(anuncioId: Int, v: Verificacion): Int
    suspend fun actualizarEstado(verificacionId: Int, estado: EstadoVerificacion)
}
