package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.filtros.FiltroBusqueda
import com.example.inaki.dominio.modelo.Anuncio

data class ExplorarUiState(
    val anuncios: List<Anuncio> = emptyList(),
    val anunciosFiltrados: List<Anuncio> = emptyList(),
    val textoBusqueda: String = "",
    val operacionSeleccionada: TipoOperacion? = null,
    val filtrosActivos: List<FiltroBusqueda> = emptyList(),
    val filtrosExtra: Map<String, FiltroBusqueda> = emptyMap(),
    val verMapa: Boolean = false,
    val anuncioSeleccionadoId: Int? = null,
    val historialBusqueda: List<String> = emptyList(),
    val mostrarHistorial: Boolean = false,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)
