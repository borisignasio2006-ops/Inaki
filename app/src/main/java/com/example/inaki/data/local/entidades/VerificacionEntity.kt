package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "verificaciones")
data class VerificacionEntity(
    @PrimaryKey val id: Int,
    val usuarioId: Int?,
    val anuncioId: Int?,
    val tipo: String,
    val estado: String,
    val fecha: Date,
    val evidenciaUrl: String
)
