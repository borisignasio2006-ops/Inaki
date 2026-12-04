package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Verificacion

data class VerificacionUiState(
    val verificaciones: List<Verificacion> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
