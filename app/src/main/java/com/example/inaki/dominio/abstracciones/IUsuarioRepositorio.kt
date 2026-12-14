package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.Usuario
import kotlinx.coroutines.flow.Flow

interface IUsuarioRepositorio {
    fun observarTodos(): Flow<List<Usuario>>
    suspend fun obtenerPorId(id: Int): Usuario?
    suspend fun buscarPorCorreo(correo: String): Usuario?
    suspend fun registrar(usuario: Usuario): Int
    suspend fun actualizar(usuario: Usuario)
    suspend fun duenoDeAnuncio(anuncioId: Int): Usuario?
    suspend fun eliminarDatosCompletosDeUsuario(usuarioId: Int)
}
