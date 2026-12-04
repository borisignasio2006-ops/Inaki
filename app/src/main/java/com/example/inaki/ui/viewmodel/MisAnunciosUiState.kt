package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Anuncio

data class MisAnunciosUiState(
    val misAnuncios: List<Anuncio> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
