package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "consultas")
data class ConsultaEntity(
    @PrimaryKey val id: Int,
    val usuarioId: Int,
    val anuncioId: Int,
    val mensaje: String,
    val canal: String,
    val estado: String,
    val fecha: Date
)
