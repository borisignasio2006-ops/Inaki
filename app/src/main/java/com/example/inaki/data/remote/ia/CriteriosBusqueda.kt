package com.example.inaki.data.remote.ia

import com.example.inaki.dominio.enums.Moneda
import com.example.inaki.dominio.enums.TipoInmueble
import com.example.inaki.dominio.enums.TipoOperacion

data class CriteriosBusqueda(
    val tipoOperacion: TipoOperacion? = null,
    val tipoInmueble: TipoInmueble? = null,
    val zona: String? = null,
    val precioMin: Double? = null,
    val precioMax: Double? = null,
    val moneda: Moneda? = null,
    val dormitoriosMin: Int? = null,
    val banosMin: Int? = null,
    val aceptaMascotas: Boolean? = null,
    val amoblado: Boolean? = null
) {
    fun esVacio(): Boolean {
        return tipoOperacion == null &&
                tipoInmueble == null &&
                zona == null &&
                precioMin == null &&
                precioMax == null &&
                moneda == null &&
                dormitoriosMin == null &&
                banosMin == null &&
                aceptaMascotas == null &&
                amoblado == null
    }
}
