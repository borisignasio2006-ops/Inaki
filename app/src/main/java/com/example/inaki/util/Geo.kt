package com.example.inaki.util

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
