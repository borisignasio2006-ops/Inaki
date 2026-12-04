package com.example.inaki.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.dominio.enums.Moneda
import com.example.inaki.dominio.enums.TipoInmueble
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.ui.viewmodel.AsistenteAnuncioViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistenteAnuncioScreen(
    sesionViewModel: SesionViewModel,
    asistenteViewModel: AsistenteAnuncioViewModel = viewModel(),
    onVolver: () -> Unit
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val state by asistenteViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    val rolAnun = usuario.roles.filterIsInstance<RolAnunciante>().firstOrNull()
    val maxAnuncios = rolAnun?.plan?.maxAnuncios ?: 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asistente de Anuncios (Paso ${state.paso}/4)") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Text("❌", fontSize = 18.sp)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state.paso) {
                1 -> {
                    Text("Paso 1: Tipo de Operación e Inmueble", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Operación:")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TipoOperacion.entries.forEach { op ->
                            FilterChip(
                                selected = state.tipoOperacion == op,
                                onClick = { asistenteViewModel.actualizarCampos(tipoOperacion = op) },
                                label = { Text(op.name, fontSize = 11.sp) }
                            )
                        }
                    }
                    Text("Tipo de Inmueble:")
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TipoInmueble.entries.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { ti ->
                                    FilterChip(
                                        selected = state.tipoInmueble == ti,
                                        onClick = { asistenteViewModel.actualizarCampos(tipoInmueble = ti) },
                                        label = { Text(ti.name, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Text("Paso 2: Título y Descripción", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    OutlinedTextField(
                        value = state.titulo,
                        onValueChange = { asistenteViewModel.actualizarCampos(titulo = it) },
                        label = { Text("Título del anuncio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.descripcion,
                        onValueChange = { asistenteViewModel.actualizarCampos(descripcion = it) },
                        label = { Text("Descripción detallada") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                3 -> {
                    Text("Paso 3: Precio y Moneda", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Moneda.entries.forEach { m ->
                            FilterChip(
                                selected = state.moneda == m,
                                onClick = { asistenteViewModel.actualizarCampos(moneda = m) },
                                label = { Text(m.name) }
                            )
                        }
                    }
                    var precioText by remember { mutableStateOf(state.precio.toString()) }
                    OutlinedTextField(
                        value = precioText,
                        onValueChange = {
                            precioText = it
                            it.toDoubleOrNull()?.let { p -> asistenteViewModel.actualizarCampos(precio = p) }
                        },
                        label = { Text("Precio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                4 -> {
                    Text("Paso 4: Confirmación", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Título: ${state.titulo}")
                    Text("Operación: ${state.tipoOperacion}")
                    Text("Tipo: ${state.tipoInmueble}")
                    Text("Precio: ${state.moneda} ${state.precio}")

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                asistenteViewModel.guardarBorrador(usuario.id)
                                onVolver()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Guardar Borrador")
                        }
                        Button(
                            onClick = {
                                asistenteViewModel.publicarAnuncio(usuario.id)
                                onVolver()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Publicar Anuncio")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (state.paso > 1) {
                    OutlinedButton(onClick = { asistenteViewModel.anteriorPaso() }) {
                        Text("Anterior")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (state.paso < 4) {
                    Button(onClick = { asistenteViewModel.siguientePaso() }) {
                        Text("Siguiente")
                    }
                }
            }
        }
    }
}
