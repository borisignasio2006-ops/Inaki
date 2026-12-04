package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zonas")
data class ZonaEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val ciudad: String,
    val poligono: String
)
