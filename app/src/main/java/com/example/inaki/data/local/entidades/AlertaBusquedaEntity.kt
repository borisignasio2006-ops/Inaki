package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alertas")
data class AlertaBusquedaEntity(
    @PrimaryKey val id: Int,
    val usuarioId: Int,
    val tipoOperacion: String,
    val precioMin: Double,
    val precioMax: Double,
    val activa: Boolean,
    val zonaId: Int?
)
