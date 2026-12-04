package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "anuncios")
data class AnuncioEntity(
    @PrimaryKey val id: Int,
    val duenoId: Int,
    val inmuebleId: Int,
    val titulo: String,
    val descripcion: String,
    val fechaPublicacion: Date,
    val fechaUltimaConfirmacion: Date,
    val estado: String,
    val tipoOperacion: String,
    val moneda: String,
    val condicionesExtra: String,
    val precioMensual: Double?,
    val garantia: Double?,
    val mesesMinimos: Int?,
    val precio: Double?,
    val negociable: Boolean?,
    val montoAnticretico: Double?,
    val plazoMeses: Int?
)
