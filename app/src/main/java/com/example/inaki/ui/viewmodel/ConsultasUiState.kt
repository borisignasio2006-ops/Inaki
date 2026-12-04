package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Consulta

data class ConsultasUiState(
    val consultasBuscador: List<Consulta> = emptyList(),
    val consultasAnunciante: List<Consulta> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null
)
