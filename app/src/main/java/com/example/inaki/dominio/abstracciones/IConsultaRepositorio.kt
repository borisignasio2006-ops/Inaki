package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.enums.EstadoConsulta
import com.example.inaki.dominio.modelo.Consulta
import com.example.inaki.dominio.modelo.Visita
import kotlinx.coroutines.flow.Flow

interface IConsultaRepositorio {
    fun observarPorBuscador(usuarioId: Int): Flow<List<Consulta>>
    fun observarPorDuenoDeAnuncio(duenoId: Int): Flow<List<Consulta>>
    suspend fun guardar(usuarioId: Int, consulta: Consulta): Int
    suspend fun actualizarEstado(consultaId: Int, estado: EstadoConsulta)
    suspend fun agregarVisita(consultaId: Int, visita: Visita): Int
    suspend fun actualizarVisita(visita: Visita)
}
