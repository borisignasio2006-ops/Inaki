package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.VerificacionDao
import com.example.inaki.data.local.entidades.VerificacionEntity
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IVerificacionRepositorio
import com.example.inaki.dominio.enums.EstadoVerificacion
import com.example.inaki.dominio.modelo.Verificacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VerificacionRepositorioLocal(private val verificacionDao: VerificacionDao) : IVerificacionRepositorio {
    override fun observarTodas(): Flow<List<Verificacion>> =
        verificacionDao.observarTodas().map { list -> list.map { it.aDominio() } }

    override fun observarPorUsuario(usuarioId: Int): Flow<List<Verificacion>> =
        verificacionDao.observarPorUsuario(usuarioId).map { list -> list.map { it.aDominio() } }

    override suspend fun guardarDeUsuario(usuarioId: Int, v: Verificacion): Int {
        val entity = VerificacionEntity(v.id, usuarioId, null, v.tipo.name, v.estado.name, v.fecha, v.evidenciaUrl)
        verificacionDao.insertar(entity)
        return v.id
    }

    override suspend fun guardarDeAnuncio(anuncioId: Int, v: Verificacion): Int {
        val entity = VerificacionEntity(v.id, null, anuncioId, v.tipo.name, v.estado.name, v.fecha, v.evidenciaUrl)
        verificacionDao.insertar(entity)
        return v.id
    }

    override suspend fun actualizarEstado(verificacionId: Int, estado: EstadoVerificacion) {
        verificacionDao.actualizarEstado(verificacionId, estado.name)
    }
}
