package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.modelo.Anuncio
import com.example.inaki.dominio.servicios.ServicioModeracion
import com.example.inaki.dominio.servicios.ServicioReportes
import com.example.inaki.dominio.servicios.ServicioVerificacion
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val anuncioRepositorio = contenedor.anuncioRepositorio
    private val verificacionRepositorio = contenedor.verificacionRepositorio
    private val reporteRepositorio = contenedor.reporteRepositorio
    private val usuarioRepositorio = contenedor.usuarioRepositorio

    private val servicioModeracion = ServicioModeracion(anuncioRepositorio)
    private val servicioVerificacion = ServicioVerificacion(verificacionRepositorio, object : com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos {
        override fun subir(archivo: String): String = archivo
    })
    private val servicioReportes = ServicioReportes(reporteRepositorio)

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            anuncioRepositorio.observarTodos().collect { listA ->
                _uiState.update { it.copy(anuncios = listA) }
            }
        }
        viewModelScope.launch {
            verificacionRepositorio.observarTodas().collect { listV ->
                _uiState.update { it.copy(verificaciones = listV) }
            }
        }
        viewModelScope.launch {
            reporteRepositorio.observarTodos().collect { listR ->
                _uiState.update { it.copy(reportes = listR, cargando = false) }
            }
        }
    }

    fun moderarAnuncio(anuncio: Anuncio, decision: Boolean) {
        viewModelScope.launch {
            try {
                servicioModeracion.moderar(anuncio, decision)
                _uiState.update { it.copy(mensaje = "Anuncio moderado correctamente") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun revisarVerificacion(verificacionId: Int, usuarioId: Int, decision: Boolean) {
        viewModelScope.launch {
            try {
                servicioVerificacion.revisar(verificacionId, usuarioId, decision, usuarioRepositorio)
                _uiState.update { it.copy(mensaje = "Verificación revisada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun resolverReporte(reporteId: Int, decision: Boolean) {
        viewModelScope.launch {
            try {
                servicioReportes.resolver(reporteId, decision)
                _uiState.update { it.copy(mensaje = "Reporte resuelto") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
