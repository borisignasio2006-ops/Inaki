package com.example.inaki.data.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val fechaRegistro: Date,
    val contrasenaHash: String,
    val ultimoCambioCredencial: Date,
    val esBuscador: Boolean,
    val esAdministrador: Boolean,
    val esAnunciante: Boolean,
    val tipoAnunciante: String?,
    val verificadoAnunciante: Boolean,
    val planId: Int?
)
