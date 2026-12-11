package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "historial_busqueda")
data class HistorialBusquedaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val termino: String,
    val fecha: Date
)
