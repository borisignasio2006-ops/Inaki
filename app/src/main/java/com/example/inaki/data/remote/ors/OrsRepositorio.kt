package com.example.inaki.data.remote.ors

import android.util.Log
import com.example.inaki.BuildConfig
import com.example.inaki.util.Resultado
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrsRepositorio {
    private val api = RetrofitOrsInstance.api
    private val gson = Gson()

    private val isocronaCache = mutableMapOf<String, IsocronaResultado>()
    private val poisCache = mutableMapOf<String, List<PoiCercano>>()

    suspend fun isocrona(
        latitud: Double,
        longitud: Double,
        minutos: Int,
        perfil: PerfilTransporte
    ): Resultado<IsocronaResultado> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.ORS_API_KEY
        if (apiKey.isBlank()) {
            return@withContext Resultado.Error("Falta configurar ORS_API_KEY en local.properties")
        }

        val cacheKey = "${latitud}_${longitud}_${minutos}_${perfil.valor}"
        isocronaCache[cacheKey]?.let { return@withContext Resultado.Exito(it) }

        try {
            val segundos = minutos * 60
            val rawMap = mapOf(
                "locations" to listOf(listOf(longitud, latitud)),
                "range" to listOf(segundos)
            )
            val requestBody = gson.toJsonTree(rawMap).asJsonObject

            val response = api.getIsochrones(perfil.valor, requestBody)
            if (response.isSuccessful && response.body() != null) {
                val jsonObject = response.body()!!
                val geoJsonCrudo = gson.toJson(jsonObject)

                val anillos = mutableListOf<List<Pair<Double, Double>>>()
                val features = jsonObject.getAsJsonArray("features")
                if (features != null && features.size() > 0) {
                    val feature = features.get(0).asJsonObject
                    val geometry = feature.getAsJsonObject("geometry")
                    val coordinates = geometry.getAsJsonArray("coordinates")
                    if (coordinates != null && coordinates.size() > 0) {
                        val polygonRing = coordinates.get(0).asJsonArray
                        val ringPoints = mutableListOf<Pair<Double, Double>>()
                        for (i in 0 until polygonRing.size()) {
                            val coordPair = polygonRing.get(i).asJsonArray
                            if (coordPair.size() >= 2) {
                                val lonCoord = coordPair.get(0).asDouble
                                val latCoord = coordPair.get(1).asDouble
                                ringPoints.add(Pair(latCoord, lonCoord))
                            }
                        }
                        if (ringPoints.isNotEmpty()) {
                            anillos.add(ringPoints)
                        }
                    }
                }

                val resultado = IsocronaResultado(geoJsonCrudo, anillos)
                isocronaCache[cacheKey] = resultado
                Resultado.Exito(resultado)
            } else {
                val code = response.code()
                if (BuildConfig.DEBUG) {
                    Log.e("ORS", "Código: $code, Error: ${response.errorBody()?.string()}")
                }
                val mensajeError = when (code) {
                    410 -> "El servicio de rutas cambió de dirección. Actualiza la app."
                    401, 403 -> "Clave de API de OpenRouteService inválida o sin autorización"
                    429 -> "Demasiadas peticiones o cuota diaria de OpenRouteService agotada"
                    400, 404 -> "Solicitud inválida a OpenRouteService"
                    else -> "Error del servidor OpenRouteService (Código $code)"
                }
                Resultado.Error(mensajeError)
            }
        } catch (e: Exception) {
            Resultado.Error("Sin conexión o error al consultar OpenRouteService: ${e.localizedMessage ?: "Error desconocido"}")
        }
    }

    suspend fun pois(
        latitud: Double,
        longitud: Double,
        radioMetros: Int,
        categorias: List<CategoriaCercana>,
        limite: Int = 20
    ): Resultado<List<PoiCercano>> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.ORS_API_KEY
        val catIds = categorias.flatMap { it.ids }
        val cacheKey = "${latitud}_${longitud}_${radioMetros}_${catIds.sorted().joinToString()}_$limite"
        poisCache[cacheKey]?.let { return@withContext Resultado.Exito(it) }

        if (apiKey.isBlank()) {
            return@withContext Resultado.Error("Falta configurar ORS_API_KEY en local.properties")
        }

        try {
            val rawMap = mapOf(
                "request" to "pois",
                "geometry" to mapOf(
                    "geojson" to mapOf(
                        "type" to "Point",
                        "coordinates" to listOf(longitud, latitud)
                    ),
                    "buffer" to radioMetros
                ),
                "filters" to mapOf(
                    "category_ids" to catIds
                ),
                "limit" to limite,
                "sortby" to "distance"
            )
            val requestBody = gson.toJsonTree(rawMap).asJsonObject

            val response = api.getPois(requestBody)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val listaPois = mutableListOf<PoiCercano>()
                body.features?.forEach { feature ->
                    val coords = feature.geometry?.coordinates
                    val props = feature.properties
                    if (coords != null && coords.size >= 2 && props != null) {
                        val lon = coords[0]
                        val lat = coords[1]
                        val catId = props.category_id ?: 0
                        val categoriaEncontrada = CategoriaCercana.entries.find { cat -> cat.ids.contains(catId) } ?: CategoriaCercana.FARMACIA

                        listaPois.add(
                            PoiCercano(
                                id = feature.id?.toString() ?: "${lat}_$lon",
                                nombre = props.name ?: "Punto de interés",
                                categoria = categoriaEncontrada,
                                latitud = lat,
                                longitud = lon
                            )
                        )
                    }
                }
                poisCache[cacheKey] = listaPois
                Resultado.Exito(listaPois)
            } else {
                val code = response.code()
                if (BuildConfig.DEBUG) {
                    Log.e("ORS", "Código: $code, Error: ${response.errorBody()?.string()}")
                }
                val mensajeError = when (code) {
                    410 -> "El servicio de rutas cambió de dirección. Actualiza la app."
                    401, 403 -> "Clave de API de OpenRouteService inválida o sin autorización"
                    429 -> "Demasiadas peticiones o cuota diaria de OpenRouteService agotada"
                    400, 404 -> "Solicitud inválida a OpenRouteService"
                    else -> "Error del servidor OpenRouteService (Código $code)"
                }
                Resultado.Error(mensajeError)
            }
        } catch (e: Exception) {
            Resultado.Error("Sin conexión o error al consultar POIs: ${e.localizedMessage ?: "Error desconocido"}")
        }
    }
}
