package com.example.inaki.dominio.abstracciones

import kotlinx.coroutines.flow.Flow

interface IHistorialRepositorio {
    fun observarHistorial(usuarioId: Int): Flow<List<String>>
    suspend fun guardarBusqueda(usuarioId: Int, termino: String)
    suspend fun limpiarHistorial(usuarioId: Int)
}
