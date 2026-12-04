package com.example.inaki.util

import kotlin.math.*

/**
 * Utilidades geográficas incluyendo el algoritmo de punto en polígono (Ray-casting).
 */
fun puntoEnPoligono(lat: Double, lon: Double, poligono: List<Pair<Double, Double>>): Boolean {
    var inside = false
    val x = lon
    val y = lat
    val n = poligono.size
    if (n < 3) return false
    var j = n - 1
    for (i in 0 until n) {
        val yi = poligono[i].first
        val xi = poligono[i].second
        val yj = poligono[j].first
        val xj = poligono[j].second

        val intersect = ((yi > y) != (yj > y)) && (x < (xj - xi) * (y - yi) / (yj - yi + 0.0000000001) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

/**
 * Calcula la distancia en metros entre dos coordenadas (latitud, longitud) usando la fórmula de Haversine.
 */
fun distanciaHaversineMetros(
    lat1: Double, lon1: Double,
    lat2: Double, lon2: Double
): Double {
    val r = 6371000.0 // Radio de la Tierra en metros
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}
