package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Favorito

data class FavoritosUiState(
    val favoritos: List<Favorito> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
