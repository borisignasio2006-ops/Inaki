package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.HistorialDao
import com.example.inaki.data.local.entidades.HistorialBusquedaEntity
import com.example.inaki.dominio.abstracciones.IHistorialRepositorio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

class HistorialRepositorioLocal(private val historialDao: HistorialDao) : IHistorialRepositorio {
    override fun observarHistorial(usuarioId: Int): Flow<List<String>> =
        historialDao.observarPorUsuario(usuarioId).map { list -> list.map { it.termino }.distinct() }

    override suspend fun guardarBusqueda(usuarioId: Int, termino: String) {
        if (termino.isNotBlank()) {
            val entity = HistorialBusquedaEntity(usuarioId = usuarioId, termino = termino.trim(), fecha = Date())
            historialDao.insertar(entity)
        }
    }

    override suspend fun limpiarHistorial(usuarioId: Int) {
        historialDao.limpiar(usuarioId)
    }
}
