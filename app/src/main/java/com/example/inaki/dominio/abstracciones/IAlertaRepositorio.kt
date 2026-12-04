package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.AlertaBusqueda
import kotlinx.coroutines.flow.Flow

interface IAlertaRepositorio {
    fun observarPorUsuario(usuarioId: Int): Flow<List<AlertaBusqueda>>
    fun observarTodas(): Flow<List<AlertaBusqueda>>
    suspend fun guardar(usuarioId: Int, alerta: AlertaBusqueda): Int
    suspend fun eliminar(alertaId: Int)
    suspend fun cambiarActiva(alertaId: Int, activa: Boolean)
}
