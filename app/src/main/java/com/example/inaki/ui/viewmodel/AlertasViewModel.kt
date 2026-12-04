package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.modelo.AlertaBusqueda
import com.example.inaki.dominio.modelo.Zona
import com.example.inaki.dominio.servicios.ServicioAlertas
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AlertasViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val alertaRepositorio = contenedor.alertaRepositorio
    private val zonaRepositorio = contenedor.zonaRepositorio
    private val notificador = com.example.inaki.dominio.abstracciones.NotificadorEmail()
    private val servicioAlertas = ServicioAlertas(alertaRepositorio, notificador)

    private val _uiState = MutableStateFlow(AlertasUiState())
    val uiState: StateFlow<AlertasUiState> = _uiState.asStateFlow()

    fun cargar(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            zonaRepositorio.observarTodas().collect { zonasList ->
                _uiState.update { it.copy(zonas = zonasList) }
            }
        }
        viewModelScope.launch {
            alertaRepositorio.observarPorUsuario(usuarioId).catch { e ->
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }.collect { list ->
                _uiState.update { it.copy(alertas = list, cargando = false) }
            }
        }
    }

    fun crearAlerta(usuarioId: Int, tipoOp: TipoOperacion, min: Double, max: Double, zona: Zona?) {
        viewModelScope.launch {
            try {
                val alerta = AlertaBusqueda(0, tipoOp, min, max, true).apply {
                    this.zona = zona
                }
                servicioAlertas.crear(usuarioId, alerta)
                _uiState.update { it.copy(mensaje = "Alerta creada correctamente") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun cambiarActiva(alertaId: Int, activa: Boolean) {
        viewModelScope.launch {
            try {
                alertaRepositorio.cambiarActiva(alertaId, activa)
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun eliminar(alertaId: Int) {
        viewModelScope.launch {
            try {
                alertaRepositorio.eliminar(alertaId)
                _uiState.update { it.copy(mensaje = "Alerta eliminada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
