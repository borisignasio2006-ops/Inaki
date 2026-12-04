package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inmuebles")
data class InmuebleEntity(
    @PrimaryKey val id: Int,
    val tipo: String,
    val superficieM2: Double,
    val dormitorios: Int,
    val banos: Int,
    val amoblado: Boolean,
    val aceptaMascotas: Boolean,
    val serviciosIncluidos: String,
    val latitud: Double,
    val longitud: Double,
    val direccion: String,
    val esAproximada: Boolean,
    val zonaId: Int,
    val zonaNombre: String,
    val zonaCiudad: String,
    val zonaPoligono: String
)
