package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.PlanDao
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IPlanRepositorio
import com.example.inaki.dominio.modelo.PlanPublicacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlanRepositorioLocal(private val planDao: PlanDao) : IPlanRepositorio {
    override fun observarTodos(): Flow<List<PlanPublicacion>> =
        planDao.observarTodos().map { list -> list.map { it.aDominio() } }
}
