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
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.modelo.AlertaBusqueda
import com.example.inaki.dominio.modelo.Zona
import com.example.inaki.ui.viewmodel.AlertasViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(
    sesionViewModel: SesionViewModel,
    alertasViewModel: AlertasViewModel = viewModel()
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val alertasState by alertasViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    LaunchedEffect(usuario) {
        alertasViewModel.cargar(usuario.id)
    }

    var mostrarDialogoCrear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mis Alertas de Búsqueda",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = { mostrarDialogoCrear = true }) {
                Text("Nueva Alerta")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (alertasState.alertas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes alertas configuradas")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(alertasState.alertas) { alerta ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Operación: ${alerta.tipoOperacion}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Precio: Bs ${alerta.precioMin} - ${alerta.precioMax}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Zona: ${alerta.zona?.nombre ?: "Todas"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Switch(
                                    checked = alerta.activa,
                                    onCheckedChange = { activada ->
                                        alertasViewModel.cambiarActiva(alerta.id, activada)
                                        alertasViewModel.cargar(usuario.id)
                                    }
                                )
                                TextButton(onClick = {
                                    alertasViewModel.eliminar(alerta.id)
                                    alertasViewModel.cargar(usuario.id)
                                }) {
                                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoCrear) {
        var precioMinText by remember { mutableStateOf("0") }
        var precioMaxText by remember { mutableStateOf("10000") }
        var tipoOp by remember { mutableStateOf(TipoOperacion.ALQUILER) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoCrear = false },
            title = { Text("Crear Alerta de Búsqueda") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precioMinText,
                        onValueChange = { precioMinText = it },
                        label = { Text("Precio Mínimo") }
                    )
                    OutlinedTextField(
                        value = precioMaxText,
                        onValueChange = { precioMaxText = it },
                        label = { Text("Precio Máximo") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val pMin = precioMinText.toDoubleOrNull() ?: 0.0
                    val pMax = precioMaxText.toDoubleOrNull() ?: 10000.0
                    alertasViewModel.crearAlerta(usuario.id, tipoOp, pMin, pMax, null)
                    alertasViewModel.cargar(usuario.id)
                    mostrarDialogoCrear = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCrear = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
