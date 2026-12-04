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
import com.example.inaki.dominio.enums.TipoVerificacion
import com.example.inaki.ui.viewmodel.SesionViewModel
import com.example.inaki.ui.viewmodel.VerificacionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificacionScreen(
    sesionViewModel: SesionViewModel,
    verificacionViewModel: VerificacionViewModel = viewModel()
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val verifState by verificacionViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    LaunchedEffect(usuario) {
        verificacionViewModel.cargar(usuario.id)
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-BO"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Verificación de Cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            verificacionViewModel.solicitar(usuario.id, TipoVerificacion.IDENTIDAD, "cedula_identidad.pdf")
            verificacionViewModel.cargar(usuario.id)
        }) {
            Text("Solicitar Verificación de Identidad")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (verifState.verificaciones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes solicitudes de verificación")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(verifState.verificaciones) { verif ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "Tipo: ${verif.tipo}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Estado: ${verif.estado}")
                            Text(text = "Fecha: ${dateFormat.format(verif.fecha)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
