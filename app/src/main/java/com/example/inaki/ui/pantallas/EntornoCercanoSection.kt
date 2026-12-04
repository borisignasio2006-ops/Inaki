package com.example.inaki.ui.pantallas

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.data.remote.ors.CategoriaCercana
import com.example.inaki.ui.mapa.MapaLibre
import com.example.inaki.ui.mapa.MarcadorMapa
import com.example.inaki.ui.mapa.TipoMarcador
import com.example.inaki.ui.viewmodel.PoisViewModel

@Composable
fun EntornoCercanoSection(
    latitud: Double,
    longitud: Double,
    esAproximada: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val poisViewModel: PoisViewModel = viewModel(
        factory = PoisViewModel.provideFactory(
            context.applicationContext as Application,
            latitud,
            longitud,
            esAproximada
        )
    )

    val state by poisViewModel.uiState.collectAsState()

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Qué hay alrededor?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            if (state.resumenServicios != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = state.resumenServicios!!,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (esAproximada) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "Ubicación aproximada: los resultados son de la zona",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CategoriaCercana.entries.forEach { cat ->
                    FilterChip(
                        selected = state.categoriaSeleccionada == cat,
                        onClick = { poisViewModel.seleccionarCategoria(cat) },
                        label = { Text(cat.etiqueta, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Radio de búsqueda:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val radios = if (esAproximada) listOf(500, 1000) else listOf(300, 500, 1000)
                    radios.forEach { r ->
                        FilterChip(
                            selected = state.radioMetros == r,
                            onClick = { poisViewModel.setRadio(r) },
                            label = { Text("${r}m", fontSize = 10.sp) }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(MaterialTheme.shapes.medium)
            ) {
                val marcadores = mutableListOf<MarcadorMapa>()
                marcadores.add(
                    MarcadorMapa(
                        id = -1,
                        latitud = latitud,
                        longitud = longitud,
                        titulo = "Inmueble",
                        esAproximado = esAproximada,
                        tipo = TipoMarcador.INMUEBLE
                    )
                )

                state.poisFiltrados.forEachIndexed { index, poi ->
                    val distStr = poi.distanciaMetros?.toInt()?.let { "a ${it} m" } ?: ""
                    marcadores.add(
                        MarcadorMapa(
                            id = index + 10,
                            latitud = poi.latitud,
                            longitud = poi.longitud,
                            titulo = poi.nombre,
                            subtitulo = distStr,
                            tipo = TipoMarcador.PUNTO_DE_INTERES
                        )
                    )
                }

                MapaLibre(
                    modifier = Modifier.fillMaxSize(),
                    marcadores = marcadores,
                    centro = Pair(latitud, longitud),
                    zoom = 15.0
                )
            }

            Text(
                text = "© openrouteservice.org | © OpenStreetMap contributors",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (state.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            } else if (!state.mensajeError.isNullOrBlank()) {
                Text(
                    text = state.mensajeError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            } else if (state.poisFiltrados.isEmpty()) {
                Text(
                    text = "No encontramos nada en este radio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.poisFiltrados.take(8).forEach { poi ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = poi.nombre,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            val distM = poi.distanciaMetros?.toInt() ?: 0
                            Text(
                                text = "a $distM m",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}
