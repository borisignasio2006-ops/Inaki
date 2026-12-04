package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "reportes")
data class ReporteEntity(
    @PrimaryKey val id: Int,
    val usuarioId: Int,
    val anuncioId: Int,
    val motivo: String,
    val descripcion: String,
    val estado: String,
    val fecha: Date
)
