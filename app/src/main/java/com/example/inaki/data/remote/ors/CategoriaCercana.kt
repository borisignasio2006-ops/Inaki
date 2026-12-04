package com.example.inaki.data.remote.ors

/**
 * Categorías de POIs de OpenRouteService con sus IDs de categoría oficiales de OSM/ORS.
 * Referencia: OpenRouteService POI service documentation (https://GIScience.github.io/openrouteservice/documentation/poi/POIs.html)
 */
enum class CategoriaCercana(val etiqueta: String, val ids: List<Int>) {
    FARMACIA("Farmacia", listOf(415)), // Healthcare -> Pharmacy (ID 415)
    SUPERMERCADO("Supermercado", listOf(922, 941)), // Shops -> Supermarket (ID 922, 941)
    PARADA_DE_BUS("Parada de bus", listOf(532)), // Public Service -> Bus stop (ID 532)
    COLEGIO("Colegio", listOf(211, 220)), // Education -> School / College (ID 211, 220)
    HOSPITAL_O_CLINICA("Hospital o clínica", listOf(411, 412)) // Healthcare -> Hospital / Clinic (ID 411, 412)
}
