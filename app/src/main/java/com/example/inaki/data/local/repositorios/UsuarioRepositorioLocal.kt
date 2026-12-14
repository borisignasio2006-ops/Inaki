package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.PlanDao
import com.example.inaki.data.local.dao.UsuarioDao
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.data.local.mapeadores.aEntidad
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.modelo.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UsuarioRepositorioLocal(
    private val usuarioDao: UsuarioDao,
    private val planDao: PlanDao
) : IUsuarioRepositorio {
    override fun observarTodos(): Flow<List<Usuario>> =
        usuarioDao.observarTodos().map { list ->
            val planes = planDao.observarTodos().first().associateBy { it.id }
            list.map { uEntity ->
                val plan = uEntity.planId?.let { planes[it]?.aDominio() }
                uEntity.aDominio(plan)
            }
        }

    override suspend fun obtenerPorId(id: Int): Usuario? {
        val uEntity = usuarioDao.obtenerPorId(id) ?: return null
        val planes = planDao.observarTodos().first().associateBy { it.id }
        val plan = uEntity.planId?.let { planes[it]?.aDominio() }
        return uEntity.aDominio(plan)
    }

    override suspend fun buscarPorCorreo(correo: String): Usuario? {
        val uEntity = usuarioDao.buscarPorCorreo(correo) ?: return null
        val planes = planDao.observarTodos().first().associateBy { it.id }
        val plan = uEntity.planId?.let { planes[it]?.aDominio() }
        return uEntity.aDominio(plan)
    }

    override suspend fun registrar(usuario: Usuario): Int {
        val uEntity = usuario.aEntidad()
        val nuevoId = usuarioDao.insertar(uEntity).toInt()
        return nuevoId
    }

    override suspend fun actualizar(usuario: Usuario) {
        val uEntity = usuario.aEntidad()
        usuarioDao.actualizar(uEntity)
    }

    override suspend fun duenoDeAnuncio(anuncioId: Int): Usuario? {
        val duenoId = usuarioDao.duenoDeAnuncio(anuncioId) ?: return null
        return obtenerPorId(duenoId)
    }

    override suspend fun eliminarDatosCompletosDeUsuario(usuarioId: Int) {
        usuarioDao.eliminarDatosCompletosDeUsuario(usuarioId)
    }
}
