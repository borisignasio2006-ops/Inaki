package com.example.inaki.dominio.filtros

import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.util.puntoEnPoligono

/**
 * Filtro de búsqueda basado en isócrona (polígono de tiempo de viaje).
 */
class FiltroIsocrona(val anillos: List<List<Pair<Double, Double>>>) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        val ubicacion = anuncio.inmueble.ubicacion
        val lat = ubicacion.latitud
        val lon = ubicacion.longitud
        return anillos.any { anillo -> puntoEnPoligono(lat, lon, anillo) }
    }
}
