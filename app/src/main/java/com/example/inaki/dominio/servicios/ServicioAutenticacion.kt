package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IHasheadorContrasena
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.enums.TipoAnunciante
import com.example.inaki.dominio.modelo.Credencial
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.dominio.modelo.RolBuscador
import com.example.inaki.dominio.modelo.Usuario
import java.util.Date

class ServicioAutenticacion(
    private val repositorio: IUsuarioRepositorio,
    private val hasheador: IHasheadorContrasena
) {
    suspend fun registrar(datos: Map<String, String>): Usuario {
        val nombre = datos["nombre"] ?: throw IllegalArgumentException("Nombre requerido")
        val correo = datos["correo"] ?: throw IllegalArgumentException("Correo requerido")
        val telefono = datos["telefono"] ?: ""
        val clave = datos["clave"] ?: throw IllegalArgumentException("Contraseña requerida")

        if (nombre.isBlank() || correo.isBlank() || clave.isBlank()) {
            throw IllegalArgumentException("Campos obligatorios vacíos")
        }

        val existente = repositorio.buscarPorCorreo(correo.trim())
        if (existente != null) {
            throw IllegalStateException("El correo ya está registrado")
        }

        val hash = hasheador.hashear(clave)
        val usuario = Usuario(
            id = 0,
            nombre = nombre.trim(),
            correo = correo.trim(),
            telefono = telefono.trim(),
            fechaRegistro = Date(),
            credencial = Credencial(hash, Date())
        ).apply {
            roles.add(RolBuscador())
            val quierePub = datos["quierePublicar"]?.toBoolean() ?: false
            if (quierePub) {
                val tipoStr = datos["tipoAnunciante"] ?: "PROPIETARIO"
                val tipo = try { TipoAnunciante.valueOf(tipoStr) } catch (e: Exception) { TipoAnunciante.PROPIETARIO }
                roles.add(RolAnunciante(tipo, false))
            }
        }

        val nuevoId = repositorio.registrar(usuario)
        return repositorio.obtenerPorId(nuevoId) ?: usuario
    }

    suspend fun iniciarSesion(correo: String, clave: String): Usuario? {
        val usuario = repositorio.buscarPorCorreo(correo.trim()) ?: return null
        if (hasheador.verificar(clave, usuario.credencial.contrasenaHash)) {
            return usuario
        }
        return null
    }
}
