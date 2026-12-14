package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.TipoAnunciante
import com.example.inaki.dominio.servicios.ServicioAutenticacion
import com.example.inaki.ui.ModoApp
import com.example.inaki.ui.navegacion.Pantalla
import com.example.inaki.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SesionViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val servicioAutenticacion = ServicioAutenticacion(contenedor.usuarioRepositorio, contenedor.autenticacionRemota)

    private val _uiState = MutableStateFlow(SesionUiState())
    val uiState: StateFlow<SesionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                if (servicioAutenticacion.haySesionRemota()) {
                    val usuario = servicioAutenticacion.restaurarSesion()
                    if (usuario != null) {
                        _uiState.update {
                            it.copy(
                                usuarioActual = usuario,
                                modoActivo = ModoApp.BUSCADOR,
                                pantallaActual = Pantalla.Main
                            )
                        }
                    }
                }
            } finally {
                _uiState.update { it.copy(restaurandoSesion = false) }
            }
        }

        viewModelScope.launch {
            servicioAutenticacion.observarSesion().collect { sesion ->
                val state = _uiState.value
                if (sesion == null && state.usuarioActual != null && !state.cargando) {
                    _uiState.update {
                        it.copy(
                            usuarioActual = null,
                            modoActivo = ModoApp.BUSCADOR,
                            pantallaActual = Pantalla.Login
                        )
                    }
                }
            }
        }
    }

    fun iniciarSesion(correo: String, clave: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensaje = null, info = null, cargando = true) }
            val errorVal = validarLogin(correo, clave)
            if (errorVal != null) {
                _uiState.update { it.copy(mensaje = errorVal, cargando = false) }
                return@launch
            }
            val resultado = servicioAutenticacion.iniciarSesion(correo, clave)
            when (resultado) {
                is Resultado.Exito -> {
                    val usuario = resultado.datos
                    _uiState.update {
                        it.copy(
                            usuarioActual = usuario,
                            modoActivo = ModoApp.BUSCADOR,
                            pantallaActual = Pantalla.Main,
                            mensaje = "Bienvenido, ${usuario.nombre}",
                            cargando = false
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(mensaje = resultado.mensaje, cargando = false)
                    }
                }
            }
        }
    }

    fun registrar(
        nombre: String,
        correo: String,
        telefono: String,
        clave: String,
        quierePublicar: Boolean,
        tipoAnunciante: TipoAnunciante?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensaje = null, info = null, cargando = true) }
            val errorVal = validarRegistro(nombre, correo, clave)
            if (errorVal != null) {
                _uiState.update { it.copy(mensaje = errorVal, cargando = false) }
                return@launch
            }
            val datos = mapOf(
                "nombre" to nombre,
                "correo" to correo,
                "telefono" to telefono,
                "clave" to clave,
                "quierePublicar" to quierePublicar.toString(),
                "tipoAnunciante" to (tipoAnunciante?.name ?: "PROPIETARIO")
            )
            val resultado = servicioAutenticacion.registrar(datos)
            when (resultado) {
                is Resultado.Exito -> {
                    val usuario = resultado.datos
                    _uiState.update {
                        it.copy(
                            usuarioActual = usuario,
                            modoActivo = ModoApp.BUSCADOR,
                            pantallaActual = Pantalla.Main,
                            mensaje = "Cuenta creada con éxito",
                            cargando = false
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(mensaje = resultado.mensaje, cargando = false)
                    }
                }
            }
        }
    }

    fun recuperarContrasena(correo: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensaje = null, info = null, cargando = true) }
            val errorCorreo = validarCorreo(correo)
            if (errorCorreo != null) {
                _uiState.update { it.copy(mensaje = errorCorreo, cargando = false) }
                return@launch
            }
            val resultado = servicioAutenticacion.enviarCorreoDeRecuperacion(correo)
            when (resultado) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(
                            info = "Te enviamos un correo para restablecer la contraseña.",
                            cargando = false
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(mensaje = resultado.mensaje, cargando = false)
                    }
                }
            }
        }
    }

    fun cerrarSesion() {
        servicioAutenticacion.cerrarSesion()
        _uiState.update {
            it.copy(
                usuarioActual = null,
                modoActivo = ModoApp.BUSCADOR,
                pantallaActual = Pantalla.Login,
                mensaje = "Sesión cerrada",
                restaurandoSesion = false,
                info = null
            )
        }
    }

    fun eliminarCuenta(clave: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(mensaje = null, info = null, cargando = true) }
            val usuario = _uiState.value.usuarioActual
            if (usuario == null) {
                _uiState.update { it.copy(mensaje = "No hay usuario activo.", cargando = false) }
                return@launch
            }
            if (clave.length < 6) {
                _uiState.update { it.copy(mensaje = "Escribe tu contraseña actual.", cargando = false) }
                return@launch
            }
            val resultado = servicioAutenticacion.eliminarCuenta(usuario.correo, clave)
            when (resultado) {
                is Resultado.Exito -> {
                    cerrarSesion()
                    _uiState.update {
                        it.copy(
                            usuarioActual = null,
                            modoActivo = ModoApp.BUSCADOR,
                            pantallaActual = Pantalla.Login,
                            mensaje = "Tu cuenta ha sido eliminada con éxito.",
                            cargando = false
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(mensaje = resultado.mensaje, cargando = false)
                    }
                }
            }
        }
    }

    fun cambiarModo(nuevoModo: ModoApp) {
        val u = _uiState.value.usuarioActual ?: return
        val tienePermiso = when (nuevoModo) {
            ModoApp.BUSCADOR -> u.roles.any { it.tienePermiso("buscar") }
            ModoApp.ANUNCIANTE -> u.roles.any { it.tienePermiso("publicar_anuncio") }
            ModoApp.ADMINISTRADOR -> u.roles.any { it.tienePermiso("moderar_anuncio") }
        }
        if (tienePermiso) {
            _uiState.update { it.copy(modoActivo = nuevoModo, mensaje = "Modo cambiado a $nuevoModo") }
        } else {
            _uiState.update { it.copy(mensaje = "No tiene permisos para el modo $nuevoModo") }
        }
    }

    fun irADetalle(anuncioId: Int) {
        _uiState.update { it.copy(pantallaActual = Pantalla.DetalleAnuncio(anuncioId)) }
    }

    fun irARegistro() {
        _uiState.update { it.copy(pantallaActual = Pantalla.Registro, mensaje = null, info = null) }
    }

    fun irALogin() {
        _uiState.update { it.copy(pantallaActual = Pantalla.Login, mensaje = null, info = null) }
    }

    fun volver() {
        _uiState.update { it.copy(pantallaActual = Pantalla.Main) }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    private fun validarCorreo(correo: String): String? {
        if (correo.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) {
            return "Escribe un correo válido."
        }
        return null
    }

    private fun validarLogin(correo: String, clave: String): String? {
        val errorCorreo = validarCorreo(correo)
        if (errorCorreo != null) return errorCorreo
        if (clave.length < 6) {
            return "La contraseña debe tener al menos 6 caracteres."
        }
        return null
    }

    private fun validarRegistro(nombre: String, correo: String, clave: String): String? {
        if (nombre.isBlank()) {
            return "Completa todos los campos obligatorios."
        }
        val errorCorreo = validarCorreo(correo)
        if (errorCorreo != null) return errorCorreo
        if (clave.length < 6) {
            return "La contraseña debe tener al menos 6 caracteres."
        }
        return null
    }
}
