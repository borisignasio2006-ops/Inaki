package com.example.inaki.ui.viewmodel

import com.example.inaki.dominio.enums.Moneda
import com.example.inaki.dominio.enums.TipoInmueble
import com.example.inaki.dominio.enums.TipoOperacion

data class AsistenteAnuncioUiState(
    val paso: Int = 1,
    val titulo: String = "",
    val descripcion: String = "",
    val tipoInmueble: TipoInmueble = TipoInmueble.DEPARTAMENTO,
    val tipoOperacion: TipoOperacion = TipoOperacion.ALQUILER,
    val precio: Double = 0.0,
    val zonaId: Int = 1,
    val superficieM2: Double = 80.0,
    val dormitorios: Int = 2,
    val banos: Int = 1,
    val moneda: Moneda = Moneda.BOB,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val completado: Boolean = false
)
