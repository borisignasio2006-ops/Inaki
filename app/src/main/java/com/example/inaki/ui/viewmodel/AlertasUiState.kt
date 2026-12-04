package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.AlertaBusqueda
import com.example.inaki.dominio.modelo.Zona

data class AlertasUiState(
    val alertas: List<AlertaBusqueda> = emptyList(),
    val zonas: List<Zona> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
