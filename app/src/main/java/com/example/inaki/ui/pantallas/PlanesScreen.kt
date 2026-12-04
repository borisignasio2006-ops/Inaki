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
import com.example.inaki.dominio.modelo.PlanPublicacion
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.ui.viewmodel.PlanesViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanesScreen(
    sesionViewModel: SesionViewModel,
    planesViewModel: PlanesViewModel = viewModel()
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val planesState by planesViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual ?: return

    val rolAnun = usuario.roles.filterIsInstance<RolAnunciante>().firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Planes de Publicación",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(planesState.planes) { plan ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = plan.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "Precio: Bs ${plan.precioMensual} / mes")
                        Text(text = "Máx anuncios: ${plan.maxAnuncios}")
                        Text(text = "Destacado: ${if (plan.destacado) "Sí" else "No"}")

                        if (rolAnun != null) {
                            Button(onClick = {
                                planesViewModel.contratarPlan(usuario.id, rolAnun, plan)
                            }) {
                                Text("Contratar Plan")
                            }
                        }
                    }
                }
            }
        }
    }
}
