package com.example.inaki.ui.pantallas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.filtros.FiltroBusqueda
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.ui.viewmodel.ExplorarViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorarScreen(
    sesionViewModel: SesionViewModel,
    explorarViewModel: ExplorarViewModel = viewModel()
) {
    val state by explorarViewModel.uiState.collectAsState()
    var mostrarFiltrosSheet by remember { mutableStateOf(false) }

    val usuario = sesionViewModel.uiState.collectAsState().value.usuarioActual

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.textoBusqueda,
                onValueChange = { explorarViewModel.setTexto(it) },
                placeholder = { Text("Buscar por título, zona...") },
                leadingIcon = { Text("🔍", fontSize = 16.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Button(onClick = { mostrarFiltrosSheet = true }) {
                val numFiltros = state.filtrosActivos.size
                Text(if (numFiltros > 0) "Filtros ($numFiltros)" else "Filtros")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.operacionSeleccionada == null,
                onClick = { explorarViewModel.setOperacion(null) },
                label = { Text("Todos", fontSize = 11.sp) },
                modifier = Modifier.weight(1f)
            )
            TipoOperacion.entries.forEach { op ->
                FilterChip(
                    selected = state.operacionSeleccionada == op,
                    onClick = { explorarViewModel.setOperacion(if (state.operacionSeleccionada == op) null else op) },
                    label = { Text(op.name, fontSize = 10.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${state.anunciosFiltrados.size} inmuebles encontrados",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            SingleChoiceSegmentedButtonRow {
                SegmentedButton(
                    selected = !state.verMapa,
                    onClick = { explorarViewModel.setVerMapa(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Lista")
                }
                SegmentedButton(
                    selected = state.verMapa,
                    onClick = { explorarViewModel.setVerMapa(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Mapa")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.verMapa) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val step = 50f
                    var x = 0f
                    while (x < w) {
                        drawLine(Color.LightGray, Offset(x, 0f), Offset(x, h), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < h) {
                        drawLine(Color.LightGray, Offset(0f, y), Offset(w, y), 1f)
                        y += step
                    }
                }

                val minLat = -16.56
                val maxLat = -16.48
                val minLon = -68.14
                val maxLon = -68.06

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val boxW = constraints.maxWidth.toFloat()
                    val boxH = constraints.maxHeight.toFloat()

                    state.anunciosFiltrados.forEach { anuncio ->
                        val lat = anuncio.inmueble.ubicacion.latitud
                        val lon = anuncio.inmueble.ubicacion.longitud
                        val aprox = anuncio.inmueble.ubicacion.esAproximada

                        val nx = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.05f, 0.95f)
                        val ny = 1f - ((lat - minLat) / (maxLat - minLat)).toFloat().coerceIn(0.05f, 0.95f)

                        val px = nx * boxW
                        val py = ny * boxH

                        Box(
                            modifier = Modifier
                                .offset(x = (px / 2.5f).dp, y = (py / 2.5f).dp)
                                .size(if (aprox) 36.dp else 24.dp)
                                .clip(CircleShape)
                                .background(if (aprox) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary)
                                .clickable { explorarViewModel.seleccionar(anuncio.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📍", fontSize = 12.sp)
                        }
                    }
                }

                if (state.anuncioSeleccionadoId != null) {
                    val sel = state.anunciosFiltrados.firstOrNull { it.id == state.anuncioSeleccionadoId }
                    if (sel != null) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sel.titulo, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(formatPrecio(sel.condicion.moneda, sel.condicion.obtenerPrecioReferencia()), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                }
                                Button(onClick = {
                                    sesionViewModel.irADetalle(sel.id)
                                }) {
                                    Text("Ver detalle")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (state.anunciosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontraron anuncios con los filtros actuales.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.anunciosFiltrados) { anuncio ->
                        val diasSinConfirmar = (System.currentTimeMillis() - anuncio.fechaUltimaConfirmacion.time) / (1000 * 60 * 60 * 24)
                        val sinConfirmar = diasSinConfirmar > 30

                        val esFavorito = usuario?.favoritos?.any { it.anuncio.id == anuncio.id } ?: false

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    sesionViewModel.irADetalle(anuncio.id)
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Foto 1", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Badge { Text(anuncio.condicion.tipo().name) }
                                            IconButton(
                                                onClick = {
                                                    // Favorite toggle can be handled or forwarded
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Text(if (esFavorito) "❤️" else "🤍", fontSize = 16.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = anuncio.titulo,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            maxLines = 1
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "${anuncio.inmueble.ubicacion.zona.nombre} • ${anuncio.inmueble.tipo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = formatPrecio(anuncio.condicion.moneda, anuncio.condicion.obtenerPrecioReferencia()),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 16.sp
                                            )

                                            Text(
                                                text = "${anuncio.inmueble.superficieM2.toInt()} m² | ${anuncio.inmueble.dormitorios} dorm",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (sinConfirmar) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.errorContainer,
                                                    shape = MaterialTheme.shapes.extraSmall
                                                ) {
                                                    Text("Sin confirmar", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFiltrosSheet) {
        FiltrosBottomSheet(
            zonas = emptyList(), // Can pass zones from app container if needed
            filtrosActuales = state.filtrosActivos,
            onAplicar = { nuevosFiltros ->
                explorarViewModel.aplicarFiltros(nuevosFiltros)
            },
            onCerrar = {
                mostrarFiltrosSheet = false
            }
        )
    }
}
