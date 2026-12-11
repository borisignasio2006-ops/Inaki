package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.modelo.Usuario
import com.example.inaki.ui.ModoApp
import com.example.inaki.ui.navegacion.Pantalla

data class SesionUiState(
    val usuarioActual: Usuario? = null,
    val modoActivo: ModoApp = ModoApp.BUSCADOR,
    val pantallaActual: Pantalla = Pantalla.Login,
    val mensaje: String? = null,
    val cargando: Boolean = false,
    val restaurandoSesion: Boolean = true,
    val info: String? = null
)
