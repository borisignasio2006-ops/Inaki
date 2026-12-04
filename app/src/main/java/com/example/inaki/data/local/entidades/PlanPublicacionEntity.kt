package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "planes")
data class PlanPublicacionEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val precioMensual: Double,
    val maxAnuncios: Int,
    val destacado: Boolean
)
