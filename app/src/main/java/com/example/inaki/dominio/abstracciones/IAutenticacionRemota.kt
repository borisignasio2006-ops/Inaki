package com.example.inaki.dominio.abstracciones

import com.example.inaki.util.Resultado
import kotlinx.coroutines.flow.Flow

data class SesionRemota(val uid: String, val correo: String)

interface IAutenticacionRemota {
    fun sesionActual(): SesionRemota?
    fun observarSesion(): Flow<SesionRemota?>
    suspend fun iniciarSesion(correo: String, clave: String): Resultado<Unit>
    suspend fun registrar(correo: String, clave: String): Resultado<Unit>
    suspend fun enviarCorreoDeRecuperacion(correo: String): Resultado<Unit>
    suspend fun eliminarCuenta(clave: String): Resultado<Unit>
    fun cerrarSesion()
}
