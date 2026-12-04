package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.TipoVerificacion
import com.example.inaki.dominio.servicios.ServicioVerificacion
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VerificacionViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val verificacionRepositorio = contenedor.verificacionRepositorio
    private val servicioVerificacion = ServicioVerificacion(verificacionRepositorio, object : com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos {
        override fun subir(archivo: String): String = "demo://evidencia/$archivo"
    })

    private val _uiState = MutableStateFlow(VerificacionUiState())
    val uiState: StateFlow<VerificacionUiState> = _uiState.asStateFlow()

    fun cargar(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            verificacionRepositorio.observarPorUsuario(usuarioId).catch { e ->
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }.collect { list ->
                _uiState.update { it.copy(verificaciones = list, cargando = false) }
            }
        }
    }

    fun solicitar(usuarioId: Int, tipo: TipoVerificacion, evidencia: String) {
        viewModelScope.launch {
            try {
                servicioVerificacion.solicitar(usuarioId, tipo, evidencia)
                _uiState.update { it.copy(mensaje = "Solicitud de verificación enviada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
