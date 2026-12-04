package com.example.inaki.dominio.filtros

import com.example.inaki.data.remote.ia.CriteriosBusqueda
import com.example.inaki.dominio.enums.Moneda
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.dominio.modelo.Zona

class FiltroOperacion(private val tipoOperacion: TipoOperacion) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        return anuncio.condicion.tipo() == tipoOperacion
    }
}

class FiltroMascotas(private val acepta: Boolean) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        return anuncio.inmueble.aceptaMascotas == acepta
    }
}

class FiltroAmoblado(private val amoblado: Boolean) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        return anuncio.inmueble.amoblado == amoblado
    }
}

class FiltroBanos(private val minimo: Int) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        return anuncio.inmueble.banos >= minimo
    }
}

class FiltroPrecioConMoneda(private val min: Double?, private val max: Double?, private val moneda: Moneda?) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        if (moneda != null && anuncio.condicion.moneda != moneda) {
            return true
        }
        val precio = anuncio.condicion.obtenerPrecioReferencia()
        val cumpleMin = min == null || precio >= min
        val cumpleMax = max == null || precio <= max
        return cumpleMin && cumpleMax
    }
}

class FiltroCompuesto(val filtros: List<FiltroBusqueda>) : FiltroBusqueda {
    override fun cumple(anuncio: Anuncio): Boolean {
        return filtros.all { it.cumple(anuncio) }
    }
}

fun CriteriosBusqueda.aFiltroCompuesto(zonasDisponibles: List<Zona>): FiltroCompuesto {
    val lista = mutableListOf<FiltroBusqueda>()

    tipoOperacion?.let { lista.add(FiltroOperacion(it)) }
    tipoInmueble?.let { lista.add(FiltroTipoInmueble(it)) }

    if (!zona.isNullOrBlank()) {
        val zonaEncontrada = zonasDisponibles.firstOrNull { it.nombre.equals(zona, ignoreCase = true) }
        if (zonaEncontrada != null) {
            lista.add(FiltroZona(zonaEncontrada.id))
        }
    }

    if (precioMin != null || precioMax != null) {
        lista.add(FiltroPrecioConMoneda(precioMin, precioMax, moneda))
    }

    dormitoriosMin?.let { lista.add(FiltroDormitorios(it)) }
    banosMin?.let { lista.add(FiltroBanos(it)) }
    aceptaMascotas?.let { lista.add(FiltroMascotas(it)) }
    amoblado?.let { lista.add(FiltroAmoblado(it)) }

    return FiltroCompuesto(lista)
}
