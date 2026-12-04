package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.dominio.modelo.Usuario

data class DetalleAnuncioUiState(
    val anuncio: Anuncio? = null,
    val dueno: Usuario? = null,
    val esFavorito: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String? = null
)
