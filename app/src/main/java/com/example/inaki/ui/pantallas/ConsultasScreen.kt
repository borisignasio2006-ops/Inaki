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
import com.example.inaki.dominio.enums.EstadoConsulta
import com.example.inaki.dominio.modelo.*
import com.example.inaki.ui.viewmodel.ConsultasViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ConsultasScreen(
    sesionViewModel: SesionViewModel,
    consultasViewModel: ConsultasViewModel = viewModel()
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val consultasState by consultasViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    LaunchedEffect(usuario) {
        consultasViewModel.cargar(usuario.id)
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-BO"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mis Consultas y Visitas",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        val todas = consultasState.consultasBuscador + consultasState.consultasAnunciante

        if (todas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes consultas registradas")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(todas) { consulta ->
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
                                text = "Anuncio: ${consulta.anuncio.titulo}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(text = "Mensaje: ${consulta.mensaje}")
                            Text(text = "Estado: ${consulta.estado}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Fecha: ${dateFormat.format(consulta.fecha)}", style = MaterialTheme.typography.bodySmall)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (consulta.estado == EstadoConsulta.PENDIENTE) {
                                    Button(onClick = {
                                          consultasViewModel.responder(consulta.id, "Respondido por anunciante")
                                          consultasViewModel.cargar(usuario.id)
                                    }) {
                                        Text("Responder", fontSize = 12.sp)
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
