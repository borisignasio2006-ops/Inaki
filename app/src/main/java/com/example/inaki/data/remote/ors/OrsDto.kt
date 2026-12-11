package com.example.inaki.data.remote.ors

data class PoiResponse(
    val features: List<PoiFeature>?
)

data class PoiFeature(
    val id: Long?,
    val properties: PoiProperties?,
    val geometry: PoiFeatureGeometry?
)

data class PoiProperties(
    val name: String?,
    val category_id: Int?,
    val category_name: String?
)

data class PoiFeatureGeometry(
    val type: String?,
    val coordinates: List<Double>? // [lon, lat]
)

