package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAnuncioRepositorio
import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.dominio.modelo.Cerrado
import com.example.inaki.dominio.modelo.Publicado

class ServicioModeracion(
    private val anuncioRepositorio: IAnuncioRepositorio
) {
    suspend fun moderar(anuncio: Anuncio, decision: Boolean) {
        if (decision) {
            anuncio.estado = Publicado()
        } else {
            anuncio.estado = Cerrado()
        }
        anuncioRepositorio.actualizarEstado(anuncio)
    }
}
