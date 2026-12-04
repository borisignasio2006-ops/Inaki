package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.FavoritoDao
import com.example.inaki.data.local.entidades.FavoritoEntity
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IFavoritoRepositorio
import com.example.inaki.dominio.modelo.Favorito
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

class FavoritoRepositorioLocal(
    private val favoritoDao: FavoritoDao
) : IFavoritoRepositorio {
    override fun observarPorUsuario(usuarioId: Int): Flow<List<Favorito>> =
        favoritoDao.observarPorUsuario(usuarioId).map { list -> list.map { it.aDominio() } }

    override suspend fun agregar(usuarioId: Int, anuncioId: Int) {
        val fav = FavoritoEntity(id = (usuarioId * 1000 + anuncioId), usuarioId = usuarioId, anuncioId = anuncioId, fecha = Date())
        favoritoDao.insertar(fav)
    }

    override suspend fun quitar(usuarioId: Int, anuncioId: Int) {
        favoritoDao.eliminar(usuarioId, anuncioId)
    }
}
