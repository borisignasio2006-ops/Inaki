package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.TipoAnunciante
import com.example.inaki.dominio.modelo.RolBuscador
import com.example.inaki.dominio.servicios.ServicioAutenticacion
import com.example.inaki.ui.ModoApp
import com.example.inaki.ui.navegacion.Pantalla
import com.example.inaki.util.HasheadorDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SesionViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val servicioAutenticacion = ServicioAutenticacion(contenedor.usuarioRepositorio, HasheadorDemo())

    private val _uiState = MutableStateFlow(SesionUiState())
    val uiState: StateFlow<SesionUiState> = _uiState.asStateFlow()

    fun iniciarSesion(correo: String, clave: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val usuario = servicioAutenticacion.iniciarSesion(correo, clave)
                if (usuario != null) {
                    _uiState.update {
                        it.copy(
                            usuarioActual = usuario,
                            modoActivo = ModoApp.BUSCADOR,
                            pantallaActual = Pantalla.Main,
                            mensaje = "Bienvenido, ${usuario.nombre}",
                            cargando = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(mensaje = "Correo o contraseña incorrectos", cargando = false)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(mensaje = "Error al iniciar sesión: ${e.localizedMessage}", cargando = false)
                }
            }
        }
    }

    fun registrar(nombre: String, correo: String, telefono: String, clave: String, quierePublicar: Boolean, tipoAnunciante: TipoAnunciante?) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val datos = mapOf(
                    "nombre" to nombre,
                    "correo" to correo,
                    "telefono" to telefono,
                    "clave" to clave,
                    "quierePublicar" to quierePublicar.toString(),
                    "tipoAnunciante" to (tipoAnunciante?.name ?: "PROPIETARIO")
                )
                val usuario = servicioAutenticacion.registrar(datos)
                _uiState.update {
                    it.copy(
                        usuarioActual = usuario,
                        modoActivo = ModoApp.BUSCADOR,
                        pantallaActual = Pantalla.Main,
                        mensaje = "Cuenta creada con éxito",
                        cargando = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(mensaje = e.localizedMessage ?: "Error al registrar", cargando = false)
                }
            }
        }
    }

    fun cerrarSesion() {
        _uiState.update {
            it.copy(
                usuarioActual = null,
                modoActivo = ModoApp.BUSCADOR,
                pantallaActual = Pantalla.Login,
                mensaje = "Sesión cerrada"
            )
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
        _uiState.update { it.copy(pantallaActual = Pantalla.Registro) }
    }

    fun irALogin() {
        _uiState.update { it.copy(pantallaActual = Pantalla.Login) }
    }

    fun volver() {
        _uiState.update { it.copy(pantallaActual = Pantalla.Main) }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
