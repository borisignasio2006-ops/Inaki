package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.ZonaDao
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IZonaRepositorio
import com.example.inaki.dominio.modelo.Zona
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ZonaRepositorioLocal(private val zonaDao: ZonaDao) : IZonaRepositorio {
    override fun observarTodas(): Flow<List<Zona>> =
        zonaDao.observarTodas().map { list -> list.map { it.aDominio() } }
}
