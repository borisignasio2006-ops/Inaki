package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IReporteRepositorio
import com.example.inaki.dominio.enums.EstadoReporte
import com.example.inaki.dominio.modelo.Reporte

class ServicioReportes(
    private val repositorio: IReporteRepositorio
) {
    suspend fun denunciar(usuarioId: Int, reporte: Reporte): Int {
        return repositorio.guardar(usuarioId, reporte)
    }

    suspend fun resolver(reporteId: Int, decision: Boolean) {
        val estado = if (decision) EstadoReporte.RESUELTO else EstadoReporte.DESCARTADO
        repositorio.actualizarEstado(reporteId, estado)
    }
}
