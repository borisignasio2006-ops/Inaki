package com.example.inaki.data.remote.ors

data class PoiCercano(
    val id: String,
    val nombre: String,
    val categoria: CategoriaCercana,
    val latitud: Double,
    val longitud: Double,
    val distanciaMetros: Double? = null
)
