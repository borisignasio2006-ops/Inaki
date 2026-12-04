package com.example.inaki.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.dominio.modelo.*
import com.example.inaki.ui.viewmodel.MisAnunciosViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisAnunciosScreen(
    sesionViewModel: SesionViewModel,
    misAnunciosViewModel: MisAnunciosViewModel = viewModel(),
    onIrANuevoAnuncio: () -> Unit,
    onIrAPlanes: () -> Unit
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val misAnunciosState by misAnunciosViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    LaunchedEffect(usuario) {
        misAnunciosViewModel.cargar(usuario.id)
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-BO"))

    val rolAnun = usuario.roles.filterIsInstance<RolAnunciante>().firstOrNull()
    val maxAnuncios = rolAnun?.plan?.maxAnuncios ?: 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Anuncios (${misAnunciosState.misAnuncios.size}/$maxAnuncios)") },
                actions = {
                    TextButton(onClick = onIrAPlanes) {
                        Text("Ver Planes")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onIrANuevoAnuncio) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (misAnunciosState.misAnuncios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tienes anuncios publicados")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(misAnunciosState.misAnuncios) { anuncio ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = anuncio.titulo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(text = "Estado: ${anuncio.estado.javaClass.simpleName}", style = MaterialTheme.typography.bodySmall)
                                Text(text = "Precio: ${formatPrecio(anuncio.condicion.moneda, anuncio.condicion.obtenerPrecioReferencia())}")

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(onClick = {
                                        misAnunciosViewModel.confirmarDisponibilidad(anuncio.id)
                                        misAnunciosViewModel.cargar(usuario.id)
                                    }) {
                                        Text("Confirmar", fontSize = 11.sp)
                                    }
                                    OutlinedButton(onClick = {
                                        misAnunciosViewModel.pausar(anuncio)
                                        misAnunciosViewModel.cargar(usuario.id)
                                    }) {
                                        Text("Pausar", fontSize = 11.sp)
                                    }
                                    OutlinedButton(onClick = {
                                        misAnunciosViewModel.cerrar(anuncio)
                                        misAnunciosViewModel.cargar(usuario.id)
                                    }) {
                                        Text("Cerrar", fontSize = 11.sp)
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
