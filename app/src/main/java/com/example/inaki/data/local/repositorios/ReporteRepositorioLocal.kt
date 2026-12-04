package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.ReporteDao
import com.example.inaki.data.local.entidades.ReporteEntity
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IReporteRepositorio
import com.example.inaki.dominio.enums.EstadoReporte
import com.example.inaki.dominio.modelo.Reporte
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReporteRepositorioLocal(private val reporteDao: ReporteDao) : IReporteRepositorio {
    override fun observarTodos(): Flow<List<Reporte>> =
        reporteDao.observarTodos().map { list -> list.map { it.aDominio() } }

    override suspend fun guardar(usuarioId: Int, reporte: Reporte): Int {
        val entity = ReporteEntity(
            id = reporte.id,
            usuarioId = usuarioId,
            anuncioId = reporte.anuncio.id,
            motivo = reporte.motivo.name,
            descripcion = reporte.descripcion,
            estado = reporte.estado.name,
            fecha = reporte.fecha
        )
        reporteDao.insertar(entity)
        return reporte.id
    }

    override suspend fun actualizarEstado(reporteId: Int, estado: EstadoReporte) {
        reporteDao.actualizarEstado(reporteId, estado.name)
    }
}
