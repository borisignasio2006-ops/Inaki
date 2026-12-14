package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAutenticacionRemota
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.abstracciones.SesionRemota
import com.example.inaki.dominio.enums.TipoAnunciante
import com.example.inaki.dominio.modelo.Credencial
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.dominio.modelo.RolBuscador
import com.example.inaki.dominio.modelo.Usuario
import com.example.inaki.util.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.Date

class ServicioAutenticacion(
    private val repositorio: IUsuarioRepositorio,
    private val remoto: IAutenticacionRemota
) {
    fun haySesionRemota(): Boolean = remoto.sesionActual() != null

    fun observarSesion(): Flow<SesionRemota?> = remoto.observarSesion()

    suspend fun restaurarSesion(): Usuario? {
        val sesion = remoto.sesionActual() ?: return null
        return try {
            perfilLocalPara(sesion.correo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    suspend fun iniciarSesion(correo: String, clave: String): Resultado<Usuario> {
        val correoNorm = correo.trim().lowercase()
        val resRemoto = remoto.iniciarSesion(correoNorm, clave)
        if (resRemoto is Resultado.Error) {
            return Resultado.Error(resRemoto.mensaje)
        }
        return try {
            val usuario = perfilLocalPara(correoNorm)
            Resultado.Exito(usuario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Error("No se pudo cargar tu perfil.")
        }
    }

    suspend fun registrar(datos: Map<String, String>): Resultado<Usuario> {
        val nombre = datos["nombre"]
        val correo = datos["correo"]
        val clave = datos["clave"]
        val telefono = datos["telefono"] ?: ""

        if (nombre.isNullOrBlank() || correo.isNullOrBlank() || clave.isNullOrBlank()) {
            return Resultado.Error("Completa todos los campos obligatorios.")
        }

        val correoNorm = correo.trim().lowercase()

        val existente = try {
            repositorio.buscarPorCorreo(correoNorm)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Resultado.Error("No se pudo cargar tu perfil.")
        }

        if (existente != null) {
            return Resultado.Error("Ya existe una cuenta con ese correo.")
        }

        val resRemoto = remoto.registrar(correoNorm, clave)
        if (resRemoto is Resultado.Error) {
            return Resultado.Error(resRemoto.mensaje)
        }

        return try {
            val usuario = Usuario(
                id = 0,
                nombre = nombre.trim(),
                correo = correoNorm,
                telefono = telefono.trim(),
                fechaRegistro = Date(),
                credencial = Credencial("firebase", Date())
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
            Resultado.Exito(repositorio.obtenerPorId(nuevoId) ?: usuario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Error("No se pudo cargar tu perfil.")
        }
    }

    suspend fun enviarCorreoDeRecuperacion(correo: String): Resultado<Unit> =
        remoto.enviarCorreoDeRecuperacion(correo.trim().lowercase())

    suspend fun eliminarCuenta(correo: String, clave: String): Resultado<Unit> {
        val resRemoto = remoto.eliminarCuenta(clave)
        if (resRemoto is Resultado.Error) {
            return Resultado.Error(resRemoto.mensaje)
        }
        return try {
            val usuario = repositorio.buscarPorCorreo(correo.trim().lowercase())
            if (usuario != null) {
                repositorio.eliminarDatosCompletosDeUsuario(usuario.id)
            }
            Resultado.Exito(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Error("No se pudieron eliminar los datos locales.")
        }
    }

    fun cerrarSesion() = remoto.cerrarSesion()

    private suspend fun perfilLocalPara(correo: String): Usuario {
        val correoNorm = correo.trim().lowercase()
        val existente = repositorio.buscarPorCorreo(correoNorm)
        if (existente != null) {
            return existente
        }

        val parteNombre = correoNorm.substringBefore("@")
        val nuevoUsuario = Usuario(
            id = 0,
            nombre = parteNombre,
            correo = correoNorm,
            telefono = "",
            fechaRegistro = Date(),
            credencial = Credencial("firebase", Date())
        ).apply {
            roles.add(RolBuscador())
        }

        val nuevoId = repositorio.registrar(nuevoUsuario)
        return repositorio.obtenerPorId(nuevoId) ?: nuevoUsuario
    }
}
