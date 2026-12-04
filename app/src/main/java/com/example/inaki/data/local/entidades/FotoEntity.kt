package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fotos")
data class FotoEntity(
    @PrimaryKey val id: Int,
    val inmuebleId: Int,
    val url: String,
    val orden: Int,
    val esPortada: Boolean
)
