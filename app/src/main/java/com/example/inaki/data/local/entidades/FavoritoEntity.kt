package com.example.inaki.data.local.entidades

import androidx.room.Entity
import java.util.Date

@Entity(tableName = "favoritos", primaryKeys = ["usuarioId", "anuncioId"])
data class FavoritoEntity(
    val id: Int,
    val usuarioId: Int,
    val anuncioId: Int,
    val fecha: Date
)
