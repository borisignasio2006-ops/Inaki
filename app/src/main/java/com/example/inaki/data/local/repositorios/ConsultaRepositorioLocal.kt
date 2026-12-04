package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.ConsultaDao
import com.example.inaki.data.local.dao.VisitaDao
import com.example.inaki.data.local.entidades.ConsultaEntity
import com.example.inaki.data.local.entidades.VisitaEntity
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IConsultaRepositorio
import com.example.inaki.dominio.enums.EstadoConsulta
import com.example.inaki.dominio.modelo.Consulta
import com.example.inaki.dominio.modelo.Visita
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ConsultaRepositorioLocal(
    private val consultaDao: ConsultaDao,
    private val visitaDao: VisitaDao
) : IConsultaRepositorio {
    override fun observarPorBuscador(usuarioId: Int): Flow<List<Consulta>> =
        consultaDao.observarPorBuscador(usuarioId).map { list -> list.map { it.aDominio() } }

    override fun observarPorDuenoDeAnuncio(duenoId: Int): Flow<List<Consulta>> =
        consultaDao.observarPorDuenoDeAnuncio(duenoId).map { list -> list.map { it.aDominio() } }

    override suspend fun guardar(usuarioId: Int, consulta: Consulta): Int {
        val entity = ConsultaEntity(
            id = consulta.id,
            usuarioId = usuarioId,
            anuncioId = consulta.anuncio.id,
            mensaje = consulta.mensaje,
            canal = consulta.canal.name,
            estado = consulta.estado.name,
            fecha = consulta.fecha
        )
        consultaDao.insertar(entity)
        return consulta.id
    }

    override suspend fun actualizarEstado(consultaId: Int, estado: EstadoConsulta) {
        consultaDao.actualizarEstado(consultaId, estado.name)
    }

    override suspend fun agregarVisita(consultaId: Int, visita: Visita): Int {
        val entity = VisitaEntity(
            id = visita.id,
            consultaId = consultaId,
            fechaHora = visita.fechaHora,
            estado = visita.estado.name
        )
        consultaDao.insertarVisita(entity)
        return visita.id
    }

    override suspend fun actualizarVisita(visita: Visita) {
        val entity = VisitaEntity(
            id = visita.id,
            consultaId = 0,
            fechaHora = visita.fechaHora,
            estado = visita.estado.name
        )
        visitaDao.actualizar(entity)
    }
}
