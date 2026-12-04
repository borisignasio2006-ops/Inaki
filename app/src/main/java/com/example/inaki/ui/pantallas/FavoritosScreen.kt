package com.example.inaki.ui.pantallas

import androidx.compose.foundation.clickable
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
import com.example.inaki.ui.viewmodel.FavoritosViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel

@Composable
fun FavoritosScreen(
    sesionViewModel: SesionViewModel,
    favoritosViewModel: FavoritosViewModel = viewModel()
) {
    val sesionState by sesionViewModel.uiState.collectAsState()
    val favoritosState by favoritosViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual

    LaunchedEffect(usuario) {
        if (usuario != null) {
            favoritosViewModel.cargarFavoritos(usuario.id)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mis Favoritos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favoritosState.favoritos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No tienes favoritos guardados", style = MaterialTheme.typography.bodyLarge)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoritosState.favoritos) { fav ->
                    val anuncio = fav.anuncio
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                sesionViewModel.irADetalle(anuncio.id)
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = anuncio.titulo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = anuncio.inmueble.ubicacion.zona.nombre,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatPrecio(anuncio.condicion.moneda, anuncio.condicion.obtenerPrecioReferencia()),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = {
                                if (usuario != null) {
                                    favoritosViewModel.quitarFavorito(usuario.id, anuncio.id)
                                    favoritosViewModel.cargarFavoritos(usuario.id)
                                }
                            }) {
                                Text("🗑️", fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
