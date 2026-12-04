package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.dominio.modelo.Reporte
import com.example.inaki.dominio.modelo.Verificacion

data class AdminUiState(
    val anuncios: List<Anuncio> = emptyList(),
    val verificaciones: List<Verificacion> = emptyList(),
    val reportes: List<Reporte> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
