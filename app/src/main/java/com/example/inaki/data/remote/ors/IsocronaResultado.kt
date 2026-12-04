package com.example.inaki.data.remote.ors

data class IsocronaResultado(
    val geoJsonCrudo: String,
    val anillos: List<List<Pair<Double, Double>>> // (latitud, longitud)
)
