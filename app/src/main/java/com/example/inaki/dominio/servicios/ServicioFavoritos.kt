package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IFavoritoRepositorio

class ServicioFavoritos(
    private val repositorio: IFavoritoRepositorio
) {
    suspend fun guardar(usuarioId: Int, anuncioId: Int) {
        repositorio.agregar(usuarioId, anuncioId)
    }

    suspend fun quitar(usuarioId: Int, anuncioId: Int) {
        repositorio.quitar(usuarioId, anuncioId)
    }
}
