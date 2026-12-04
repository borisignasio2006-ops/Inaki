package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.PlanPublicacion

data class PlanesUiState(
    val planes: List<PlanPublicacion> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
