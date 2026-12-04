package com.example.inaki.ui.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inaki.ui.viewmodel.BusquedaIAViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BusquedaIAPanel(
    busquedaIAViewModel: BusquedaIAViewModel,
    onAplicarFiltro: () -> Unit,
    onCerrar: () -> Unit
) {
    val state by busquedaIAViewModel.uiState.collectAsState()
    val ejemploFrase = "depto de 2 dormitorios en Obrajes que acepte mascotas hasta 2500 Bs"

    ModalBottomSheet(onDismissRequest = onCerrar) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✨ Buscador en Lenguaje Natural",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Describe en tus propias palabras el inmueble que buscas. Ejemplo:",
                style = MaterialTheme.typography.bodyMedium
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { busquedaIAViewModel.setConsulta(ejemploFrase) }
            ) {
                Text(
                    text = "“$ejemploFrase”",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = state.consulta,
                onValueChange = { busquedaIAViewModel.setConsulta(it) },
                placeholder = { Text("Ej. Alquiler de casa amoblada en Calacoto con 3 dormitorios...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 4
            )

            if (state.criterios != null) {
                Text(text = "Criterios entendidos:", fontWeight = FontWeight.SemiBold)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val c = state.criterios!!
                    c.tipoOperacion?.let { op ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarTipoOperacion { onAplicarFiltro() } },
                            label = { Text("Operación: ${op.name}") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.tipoInmueble?.let { tipo ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarTipoInmueble { onAplicarFiltro() } },
                            label = { Text("Tipo: ${tipo.name}") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.zona?.let { zona ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarZona { onAplicarFiltro() } },
                            label = { Text("Zona: $zona") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    if (c.precioMin != null || c.precioMax != null) {
                        val monStr = c.moneda?.name ?: ""
                        val pText = when {
                            c.precioMin != null && c.precioMax != null -> "${c.precioMin.toInt()} - ${c.precioMax.toInt()} $monStr"
                            c.precioMin != null -> "Min ${c.precioMin.toInt()} $monStr"
                            c.precioMax != null -> "Hasta ${c.precioMax.toInt()} $monStr"
                            else -> ""
                        }
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarPrecio { onAplicarFiltro() } },
                            label = { Text("Precio: $pText") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.dormitoriosMin?.let { dorm ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarDormitorios { onAplicarFiltro() } },
                            label = { Text("Dormitorios: >= $dorm") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.banosMin?.let { banos ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarBanos { onAplicarFiltro() } },
                            label = { Text("Baños: >= $banos") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.aceptaMascotas?.let { masc ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarMascotas { onAplicarFiltro() } },
                            label = { Text(if (masc) "Acepta mascotas" else "No mascotas") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                    c.amoblado?.let { amob ->
                        InputChip(
                            selected = true,
                            onClick = { busquedaIAViewModel.quitarAmoblado { onAplicarFiltro() } },
                            label = { Text(if (amob) "Amoblado" else "Sin amoblar") },
                            trailingIcon = { Text("✕", fontSize = 10.sp) }
                        )
                    }
                }
            }

            if (!state.mensajeError.isNullOrBlank()) {
                Text(
                    text = state.mensajeError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    busquedaIAViewModel.buscar {
                        onAplicarFiltro()
                    }
                },
                enabled = !state.cargando && state.consulta.isNotBlank()
            ) {
                if (state.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Buscar con Gemini")
                }
            }
        }
    }
}
