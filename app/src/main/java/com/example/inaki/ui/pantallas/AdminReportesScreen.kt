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
import com.example.inaki.ui.viewmodel.AdminViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminReportesScreen(
    sesionViewModel: SesionViewModel,
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminState by adminViewModel.uiState.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-BO"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Resolución de Reportes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (adminState.reportes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text("No hay reportes de usuarios")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(adminState.reportes) { reporte ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "Motivo: ${reporte.motivo}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Descripción: ${reporte.descripcion}")
                            Text(text = "Estado: ${reporte.estado}")
                            Text(text = "Fecha: ${dateFormat.format(reporte.fecha)}")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(onClick = { adminViewModel.resolverReporte(reporte.id, true) }) {
                                    Text("Resolver")
                                }
                                OutlinedButton(onClick = { adminViewModel.resolverReporte(reporte.id, false) }) {
                                    Text("Descartar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
