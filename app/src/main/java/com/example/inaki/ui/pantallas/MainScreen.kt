package com.example.inaki.ui.pantallas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inaki.ui.ModoApp
import com.example.inaki.ui.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(sesionViewModel: SesionViewModel) {
    var tabSeleccionadaIndex by remember { mutableIntStateOf(0) }
    var mostrarAsistente by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val state by sesionViewModel.uiState.collectAsState()

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            sesionViewModel.limpiarMensaje()
        }
    }

    BackHandler {
        if (mostrarAsistente) {
            mostrarAsistente = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!mostrarAsistente) {
                NavigationBar {
                    when (state.modoActivo) {
                        ModoApp.BUSCADOR -> {
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 0,
                                onClick = { tabSeleccionadaIndex = 0 },
                                icon = { Text("🏠", fontSize = 18.sp) },
                                label = { Text("Explorar") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 1,
                                onClick = { tabSeleccionadaIndex = 1 },
                                icon = { Text("❤️", fontSize = 18.sp) },
                                label = { Text("Favoritos") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 2,
                                onClick = { tabSeleccionadaIndex = 2 },
                                icon = { Text("🔔", fontSize = 18.sp) },
                                label = { Text("Alertas") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 3,
                                onClick = { tabSeleccionadaIndex = 3 },
                                icon = { Text("💬", fontSize = 18.sp) },
                                label = { Text("Consultas") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 4,
                                onClick = { tabSeleccionadaIndex = 4 },
                                icon = { Text("👤", fontSize = 18.sp) },
                                label = { Text("Perfil") }
                            )
                        }
                        ModoApp.ANUNCIANTE -> {
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 0,
                                onClick = { tabSeleccionadaIndex = 0 },
                                icon = { Text("📋", fontSize = 18.sp) },
                                label = { Text("Mis Anuncios") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 1,
                                onClick = { tabSeleccionadaIndex = 1 },
                                icon = { Text("💬", fontSize = 18.sp) },
                                label = { Text("Consultas") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 2,
                                onClick = { tabSeleccionadaIndex = 2 },
                                icon = { Text("🛡️", fontSize = 18.sp) },
                                label = { Text("Verificación") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 3,
                                onClick = { tabSeleccionadaIndex = 3 },
                                icon = { Text("⭐", fontSize = 18.sp) },
                                label = { Text("Planes") }
                            )
                        }
                        ModoApp.ADMINISTRADOR -> {
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 0,
                                onClick = { tabSeleccionadaIndex = 0 },
                                icon = { Text("⚖️", fontSize = 18.sp) },
                                label = { Text("Moderación") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 1,
                                onClick = { tabSeleccionadaIndex = 1 },
                                icon = { Text("🛡️", fontSize = 18.sp) },
                                label = { Text("Verif. Admin") }
                            )
                            NavigationBarItem(
                                selected = tabSeleccionadaIndex == 2,
                                onClick = { tabSeleccionadaIndex = 2 },
                                icon = { Text("⚠️", fontSize = 18.sp) },
                                label = { Text("Reportes") }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (mostrarAsistente) {
                AsistenteAnuncioScreen(
                    sesionViewModel = sesionViewModel,
                    onVolver = { mostrarAsistente = false }
                )
            } else {
                when (state.modoActivo) {
                    ModoApp.BUSCADOR -> {
                        when (tabSeleccionadaIndex) {
                            0 -> ExplorarScreen(sesionViewModel)
                            1 -> FavoritosScreen(sesionViewModel)
                            2 -> AlertasScreen(sesionViewModel)
                            3 -> ConsultasScreen(sesionViewModel)
                            4 -> PerfilScreen(sesionViewModel)
                        }
                    }
                    ModoApp.ANUNCIANTE -> {
                        when (tabSeleccionadaIndex) {
                            0 -> MisAnunciosScreen(
                                sesionViewModel = sesionViewModel,
                                onIrANuevoAnuncio = { mostrarAsistente = true },
                                onIrAPlanes = { tabSeleccionadaIndex = 3 }
                            )
                            1 -> ConsultasScreen(sesionViewModel)
                            2 -> VerificacionScreen(sesionViewModel)
                            3 -> PlanesScreen(sesionViewModel)
                        }
                    }
                    ModoApp.ADMINISTRADOR -> {
                        when (tabSeleccionadaIndex) {
                            0 -> AdminModeracionScreen(sesionViewModel)
                            1 -> AdminVerificacionesScreen(sesionViewModel)
                            2 -> AdminReportesScreen(sesionViewModel)
                        }
                    }
                }
            }
        }
    }
}
