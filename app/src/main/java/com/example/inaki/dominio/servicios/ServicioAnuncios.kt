package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos
import com.example.inaki.dominio.abstracciones.IAnuncioRepositorio
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.modelo.Anuncio
import java.util.Date

class ServicioAnuncios(
    private val anuncioRepositorio: IAnuncioRepositorio,
    private val almacenamiento: IAlmacenamientoArchivos,
    private val servicioAlertas: ServicioAlertas
) {
    suspend fun crear(duenoId: Int, anuncio: Anuncio, usuarioRepositorio: IUsuarioRepositorio): Int {
        val id = anuncioRepositorio.guardar(anuncio, duenoId)
        if (anuncio.estado is com.example.inaki.dominio.modelo.Publicado) {
            servicioAlertas.evaluarCoincidencias(anuncio, usuarioRepositorio)
        }
        return id
    }

    suspend fun confirmarDisponibilidad(anuncioId: Int) {
        val anuncio = anuncioRepositorio.obtenerPorId(anuncioId) ?: return
        anuncio.fechaUltimaConfirmacion = Date()
        anuncioRepositorio.actualizarEstado(anuncio)
    }
}
