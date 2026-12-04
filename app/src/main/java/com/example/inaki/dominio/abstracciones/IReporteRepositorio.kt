package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.enums.EstadoReporte
import com.example.inaki.dominio.modelo.Reporte
import kotlinx.coroutines.flow.Flow

interface IReporteRepositorio {
    fun observarTodos(): Flow<List<Reporte>>
    suspend fun guardar(usuarioId: Int, reporte: Reporte): Int
    suspend fun actualizarEstado(reporteId: Int, estado: EstadoReporte)
}
