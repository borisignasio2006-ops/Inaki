package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "visitas")
data class VisitaEntity(
    @PrimaryKey val id: Int,
    val consultaId: Int,
    val fechaHora: Date,
    val estado: String
)
