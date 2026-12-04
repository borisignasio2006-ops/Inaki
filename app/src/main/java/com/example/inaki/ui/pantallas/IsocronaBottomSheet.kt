package com.example.inaki.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inaki.data.remote.ors.PerfilTransporte
import com.example.inaki.ui.viewmodel.IsocronaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsocronaBottomSheet(
    isocronaViewModel: IsocronaViewModel,
    onSeleccionarEnMapaClick: () -> Unit,
    onAplicar: () -> Unit,
    onCerrar: () -> Unit
) {
    val state by isocronaViewModel.uiState.collectAsState()

    ModalBottomSheet(onDismissRequest = onCerrar) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Filtrar por Isócrona (Tiempo de viaje)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "© openrouteservice.org | © OpenStreetMap contributors",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val puntoText = if (state.puntoReferencia != null) {
                    "Punto: %.4f, %.4f".format(state.puntoReferencia!!.first, state.puntoReferencia!!.second)
                } else {
                    "Ningún punto seleccionado"
                }
                Text(text = puntoText, style = MaterialTheme.typography.bodyMedium)

                Button(onClick = {
                    onCerrar()
                    onSeleccionarEnMapaClick()
                }) {
                    Text(if (state.puntoReferencia == null) "Elegir en Mapa" else "Cambiar en Mapa")
                }
            }

            Text(text = "Tiempo máximo: ${state.minutos} minutos", fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(5, 10, 15, 20, 30).forEach { mins ->
                    FilterChip(
                        selected = state.minutos == mins,
                        onClick = { isocronaViewModel.setMinutos(mins) },
                        label = { Text("$mins min") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(text = "Modo de transporte", fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PerfilTransporte.entries.forEach { perfil ->
                    FilterChip(
                        selected = state.perfil == perfil,
                        onClick = { isocronaViewModel.setPerfil(perfil) },
                        label = { Text(perfil.etiqueta) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!state.mensajeError.isNullOrBlank()) {
                Text(
                    text = state.mensajeError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    isocronaViewModel.calcular { filtro, _, error ->
                        if (error == null && filtro != null) {
                            onAplicar()
                            onCerrar()
                        }
                    }
                },
                enabled = !state.cargando && state.puntoReferencia != null
            ) {
                if (state.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Aplicar Filtro de Isócrona")
                }
            }
        }
    }
}
