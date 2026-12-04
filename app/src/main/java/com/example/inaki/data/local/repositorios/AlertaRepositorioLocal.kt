package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.AlertaDao
import com.example.inaki.data.local.dao.ZonaDao
import com.example.inaki.data.local.entidades.AlertaBusquedaEntity
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IAlertaRepositorio
import com.example.inaki.dominio.modelo.AlertaBusqueda
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AlertaRepositorioLocal(
    private val alertaDao: AlertaDao,
    private val zonaDao: ZonaDao
) : IAlertaRepositorio {
    override fun observarPorUsuario(usuarioId: Int): Flow<List<AlertaBusqueda>> =
        alertaDao.observarPorUsuario(usuarioId).map { list ->
            val zonas = zonaDao.observarTodas().first().associateBy { it.id }
            list.map { aEntity ->
                val zona = aEntity.zonaId?.let { zonas[it]?.aDominio() }
                aEntity.aDominio(zona)
            }
        }

    override fun observarTodas(): Flow<List<AlertaBusqueda>> =
        alertaDao.observarTodas().map { list ->
            val zonas = zonaDao.observarTodas().first().associateBy { it.id }
            list.map { aEntity ->
                val zona = aEntity.zonaId?.let { zonas[it]?.aDominio() }
                aEntity.aDominio(zona)
            }
        }

    override suspend fun guardar(usuarioId: Int, alerta: AlertaBusqueda): Int {
        val entity = AlertaBusquedaEntity(
            id = alerta.id,
            usuarioId = usuarioId,
            tipoOperacion = alerta.tipoOperacion.name,
            precioMin = alerta.precioMin,
            precioMax = alerta.precioMax,
            activa = alerta.activa,
            zonaId = alerta.zona?.id
        )
        alertaDao.insertar(entity)
        return alerta.id
    }

    override suspend fun eliminar(alertaId: Int) {
        alertaDao.eliminar(alertaId)
    }

    override suspend fun cambiarActiva(alertaId: Int, activa: Boolean) {
        alertaDao.cambiarActiva(alertaId, activa)
    }
}
