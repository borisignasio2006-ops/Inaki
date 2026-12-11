package com.example.inaki.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.ui.mapa.MapaLibre
import com.example.inaki.ui.mapa.MarcadorMapa
import com.example.inaki.ui.mapa.TipoMarcador
import com.example.inaki.ui.viewmodel.BusquedaIAViewModel
import com.example.inaki.ui.viewmodel.ExplorarViewModel
import com.example.inaki.ui.viewmodel.IsocronaViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorarScreen(
    sesionViewModel: SesionViewModel,
    explorarViewModel: ExplorarViewModel = viewModel(),
    isocronaViewModel: IsocronaViewModel = viewModel(),
    busquedaIAViewModel: BusquedaIAViewModel = viewModel()
) {
    val state by explorarViewModel.uiState.collectAsState()
    val isocronaState by isocronaViewModel.uiState.collectAsState()
    val busquedaIAState by busquedaIAViewModel.uiState.collectAsState()

    var mostrarFiltrosSheet by remember { mutableStateOf(false) }
    var mostrarIsocronaSheet by remember { mutableStateOf(false) }
    var mostrarIASheet by remember { mutableStateOf(false) }

    val usuario = sesionViewModel.uiState.collectAsState().value.usuarioActual

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.textoBusqueda,
                    onValueChange = { 
                        explorarViewModel.setTexto(it)
                        explorarViewModel.setMostrarHistorial(true)
                    },
                    placeholder = { Text("Buscar inmobiliaria, zona...", fontSize = 13.sp) },
                    leadingIcon = { Text("🔍", fontSize = 14.sp) },
                    trailingIcon = {
                        if (state.textoBusqueda.isNotBlank()) {
                            IconButton(onClick = { explorarViewModel.ejecutarBusqueda(state.textoBusqueda) }) {
                                Text("🔎", fontSize = 14.sp)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                        onSearch = { explorarViewModel.ejecutarBusqueda(state.textoBusqueda) }
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = { mostrarIASheet = true }) {
                    Text("✨", fontSize = 18.sp)
                }

                Button(
                    onClick = { mostrarIsocronaSheet = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Cerca", fontSize = 12.sp)
                }

                Button(
                    onClick = { mostrarFiltrosSheet = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val numFiltros = state.filtrosActivos.size
                    Text(if (numFiltros > 0) "Filtros ($numFiltros)" else "Filtros", fontSize = 12.sp)
                }
            }

            if (state.mostrarHistorial && state.historialBusqueda.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp)
                        .zIndex(10f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Historial de Inmobiliarias / Búsquedas:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            TextButton(onClick = { explorarViewModel.limpiarHistorial() }) {
                                Text("Borrar", fontSize = 10.sp)
                            }
                        }
                        state.historialBusqueda.forEach { termino ->
                            ListItem(
                                headlineContent = { Text(termino, fontSize = 13.sp) },
                                leadingContent = { Text("🕒", fontSize = 14.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        explorarViewModel.ejecutarBusqueda(termino)
                                    }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chips de filtros activos (Isócrona e IA)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isocronaState.filtro != null) {
                AssistChip(
                    onClick = {
                        isocronaViewModel.limpiar {
                            explorarViewModel.aplicarFiltroExtra("isocrona", null)
                        }
                    },
                    label = { Text("A ${isocronaState.minutos} min (${isocronaState.perfil.etiqueta}) ✕", fontSize = 11.sp) }
                )
            }

            if (busquedaIAState.filtroCompuesto != null) {
                AssistChip(
                    onClick = {
                        busquedaIAViewModel.limpiar {
                            explorarViewModel.aplicarFiltroExtra("ia", null)
                        }
                    },
                    label = { Text("Filtro IA ✨ ✕", fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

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
                    .clip(MaterialTheme.shapes.medium)
            ) {
                val marcadores = mutableListOf<MarcadorMapa>()
                state.anunciosFiltrados.forEach { anuncio ->
                    marcadores.add(
                        MarcadorMapa(
                            id = anuncio.id,
                            latitud = anuncio.inmueble.ubicacion.latitud,
                            longitud = anuncio.inmueble.ubicacion.longitud,
                            titulo = anuncio.titulo,
                            subtitulo = formatPrecio(anuncio.condicion.moneda, anuncio.condicion.obtenerPrecioReferencia()),
                            esAproximado = anuncio.inmueble.ubicacion.esAproximada,
                            tipo = TipoMarcador.INMUEBLE
                        )
                    )
                }

                isocronaState.puntoReferencia?.let { punto ->
                    marcadores.add(
                        MarcadorMapa(
                            id = -999,
                            latitud = punto.first,
                            longitud = punto.second,
                            titulo = "Punto de referencia",
                            subtitulo = "${isocronaState.minutos} min (${isocronaState.perfil.etiqueta})",
                            tipo = TipoMarcador.CENTRO_BUSQUEDA
                        )
                    )
                }

                MapaLibre(
                    modifier = Modifier.fillMaxSize(),
                    marcadores = marcadores,
                    marcadorSeleccionadoId = state.anuncioSeleccionadoId,
                    areaGeoJson = isocronaState.areaGeoJson,
                    centro = isocronaState.puntoReferencia,
                    onMarcadorClick = { marcador ->
                        if (marcador.id != -999) {
                            explorarViewModel.seleccionar(marcador.id)
                        }
                    },
                    onMapaClick = { lat, lon ->
                        isocronaViewModel.elegirPunto(lat, lon)
                        explorarViewModel.seleccionar(null)
                    }
                )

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
                                                onClick = {},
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
            zonas = emptyList(),
            filtrosActuales = state.filtrosActivos,
            onAplicar = { nuevosFiltros ->
                explorarViewModel.aplicarFiltros(nuevosFiltros)
            },
            onCerrar = {
                mostrarFiltrosSheet = false
            }
        )
    }

    if (mostrarIsocronaSheet) {
        IsocronaBottomSheet(
            isocronaViewModel = isocronaViewModel,
            onSeleccionarEnMapaClick = {
                explorarViewModel.setVerMapa(true)
            },
            onAplicar = {
                explorarViewModel.aplicarFiltroExtra("isocrona", isocronaState.filtro)
            },
            onCerrar = {
                mostrarIsocronaSheet = false
            }
        )
    }

    if (mostrarIASheet) {
        BusquedaIAPanel(
            busquedaIAViewModel = busquedaIAViewModel,
            onAplicarFiltro = {
                explorarViewModel.aplicarFiltroExtra("ia", busquedaIAState.filtroCompuesto)
            },
            onCerrar = {
                mostrarIASheet = false
            }
        )
    }
}
