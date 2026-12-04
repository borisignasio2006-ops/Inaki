package com.example.inaki.ui.mapa

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource

enum class TipoMarcador {
    INMUEBLE,
    PUNTO_DE_INTERES,
    CENTRO_BUSQUEDA
}

data class MarcadorMapa(
    val id: Int,
    val latitud: Double,
    val longitud: Double,
    val titulo: String,
    val subtitulo: String? = null,
    val esAproximado: Boolean = false,
    val tipo: TipoMarcador = TipoMarcador.INMUEBLE
)

@Composable
fun MapaLibre(
    modifier: Modifier = Modifier,
    marcadores: List<MarcadorMapa>,
    marcadorSeleccionadoId: Int? = null,
    onMarcadorClick: (MarcadorMapa) -> Unit = {},
    areaGeoJson: String? = null,
    onMapaClick: ((latitud: Double, longitud: Double) -> Unit)? = null,
    centro: Pair<Double, Double>? = null,
    zoom: Double = 14.0
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember(context) {
        MapLibre.getInstance(context.applicationContext)
    }

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mapView.onDestroy()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    var mapInstance by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapInstance = map
            map.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty")) { style ->
                styleLoaded = true
            }
        }
    }

    LaunchedEffect(mapInstance, onMapaClick) {
        mapInstance?.let { map ->
            if (onMapaClick != null) {
                map.addOnMapClickListener { latLng ->
                    onMapaClick(latLng.latitude, latLng.longitude)
                    true
                }
            }
        }
    }

    LaunchedEffect(styleLoaded, mapInstance, marcadores, marcadorSeleccionadoId, areaGeoJson) {
        val map = mapInstance ?: return@LaunchedEffect
        if (!styleLoaded) return@LaunchedEffect

        map.getStyle { style ->
            val sourceId = "marcadores-source"
            val features = marcadores.map { m ->
                val point = Point.fromLngLat(m.longitud, m.latitud)
                val feature = Feature.fromGeometry(point)
                feature.addNumberProperty("id", m.id)
                feature.addStringProperty("titulo", m.titulo)
                feature.addStringProperty("subtitulo", m.subtitulo ?: "")
                feature.addBooleanProperty("esAproximado", m.esAproximado)
                feature.addStringProperty("tipo", m.tipo.name)
                feature.addBooleanProperty("seleccionado", m.id == marcadorSeleccionadoId)
                feature
            }
            val featureCollection = FeatureCollection.fromFeatures(features)

            val existingSource = style.getSourceAs<GeoJsonSource>(sourceId)
            if (existingSource != null) {
                existingSource.setGeoJson(featureCollection)
            } else {
                val source = GeoJsonSource(sourceId, featureCollection)
                style.addSource(source)

                val layerId = "marcadores-circle-layer"
                if (style.getLayer(layerId) == null) {
                    val circleLayer = CircleLayer(layerId, sourceId).withProperties(
                        circleRadius(
                            Expression.match(
                                Expression.get("seleccionado"),
                                Expression.literal(true),
                                Expression.literal(16f),
                                Expression.literal(10f)
                            )
                        ),
                        circleColor(
                            Expression.match(
                                Expression.get("tipo"),
                                Expression.literal("PUNTO_DE_INTERES"),
                                Expression.color(android.graphics.Color.parseColor("#3498DB")),
                                Expression.literal("CENTRO_BUSQUEDA"),
                                Expression.color(android.graphics.Color.parseColor("#9B59B6")),
                                Expression.color(android.graphics.Color.parseColor("#2196F3"))
                            )
                        ),
                        circleStrokeWidth(2f),
                        circleStrokeColor(
                            Expression.match(
                                Expression.get("seleccionado"),
                                Expression.literal(true),
                                Expression.color(android.graphics.Color.parseColor("#FFC107")),
                                Expression.color(android.graphics.Color.parseColor("#FFFFFF"))
                            )
                        ),
                        circleOpacity(
                            Expression.match(
                                Expression.get("esAproximado"),
                                Expression.literal(true),
                                Expression.literal(0.5f),
                                Expression.literal(0.9f)
                            )
                        )
                    )
                    style.addLayer(circleLayer)
                }
            }

            map.addOnMapClickListener { point ->
                val screenPoint = map.projection.toScreenLocation(point)
                val featuresAtPoint = map.queryRenderedFeatures(screenPoint, "marcadores-circle-layer")
                if (featuresAtPoint.isNotEmpty()) {
                    val feature = featuresAtPoint[0]
                    val id = feature.getNumberProperty("id")?.toInt()
                    if (id != null) {
                        val clickedMarcador = marcadores.firstOrNull { it.id == id }
                        if (clickedMarcador != null) {
                            onMarcadorClick(clickedMarcador)
                            return@addOnMapClickListener true
                        }
                    }
                }
                false
            }

            val areaSourceId = "area-source"
            val fillLayerId = "area-fill-layer"
            val lineLayerId = "area-line-layer"

            if (areaGeoJson != null) {
                val existingAreaSource = style.getSourceAs<GeoJsonSource>(areaSourceId)
                if (existingAreaSource != null) {
                    existingAreaSource.setGeoJson(areaGeoJson)
                } else {
                    val areaSource = GeoJsonSource(areaSourceId, areaGeoJson)
                    style.addSource(areaSource)

                    if (style.getLayer(fillLayerId) == null) {
                        val fillLayer = FillLayer(fillLayerId, areaSourceId).withProperties(
                            fillColor("rgba(33, 150, 243, 0.2)"),
                            fillOpacity(0.4f)
                        )
                        style.addLayer(fillLayer)
                    }
                    if (style.getLayer(lineLayerId) == null) {
                        val lineLayer = LineLayer(lineLayerId, areaSourceId).withProperties(
                            lineColor("rgba(33, 150, 243, 0.8)"),
                            lineWidth(2f)
                        )
                        style.addLayer(lineLayer)
                    }
                }
            } else {
                if (style.getLayer(fillLayerId) != null) style.removeLayer(fillLayerId)
                if (style.getLayer(lineLayerId) != null) style.removeLayer(lineLayerId)
                if (style.getSource(areaSourceId) != null) style.removeSource(areaSourceId)
            }
        }
    }

    LaunchedEffect(styleLoaded, mapInstance, centro, marcadores) {
        val map = mapInstance ?: return@LaunchedEffect
        if (!styleLoaded) return@LaunchedEffect

        if (centro != null) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(centro.first, centro.second), zoom))
        } else if (marcadores.isNotEmpty()) {
            if (marcadores.size == 1) {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(marcadores[0].latitud, marcadores[0].longitud), zoom))
            } else {
                val boundsBuilder = LatLngBounds.Builder()
                marcadores.forEach { m ->
                    boundsBuilder.include(LatLng(m.latitud, m.longitud))
                }
                try {
                    val bounds = boundsBuilder.build()
                    map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
                } catch (e: Exception) {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-16.52, -68.10), zoom))
                }
            }
        } else {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(-16.52, -68.10), zoom))
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
                .background(Color.White.copy(alpha = 0.85f), shape = MaterialTheme.shapes.extraSmall)
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = "OpenFreeMap © OpenMapTiles Data from OpenStreetMap",
                fontSize = 9.sp,
                color = Color.DarkGray
            )
        }
    }
}
