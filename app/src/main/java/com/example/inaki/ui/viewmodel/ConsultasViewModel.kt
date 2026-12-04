package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.abstracciones.NotificadorEmail
import com.example.inaki.dominio.servicios.ServicioConsultas
import com.example.inaki.dominio.servicios.ServicioVisitas
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

class ConsultasViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val consultaRepositorio = contenedor.consultaRepositorio
    private val servicioConsultas = ServicioConsultas(consultaRepositorio, NotificadorEmail())
    private val servicioVisitas = ServicioVisitas(consultaRepositorio)

    private val _uiState = MutableStateFlow(ConsultasUiState())
    val uiState: StateFlow<ConsultasUiState> = _uiState.asStateFlow()

    fun cargar(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            consultaRepositorio.observarPorBuscador(usuarioId).collect { listB ->
                _uiState.update { it.copy(consultasBuscador = listB) }
            }
        }
        viewModelScope.launch {
            consultaRepositorio.observarPorDuenoDeAnuncio(usuarioId).collect { listA ->
                _uiState.update { it.copy(consultasAnunciante = listA, cargando = false) }
            }
        }
    }

    fun responder(consultaId: Int, texto: String) {
        viewModelScope.launch {
            try {
                servicioConsultas.responder(consultaId, texto)
                _uiState.update { it.copy(mensaje = "Consulta respondida") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun solicitarVisita(consultaId: Int, fechaHora: Date) {
        viewModelScope.launch {
            try {
                servicioVisitas.solicitar(consultaId, fechaHora)
                _uiState.update { it.copy(mensaje = "Visita solicitada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun confirmarVisita(visitaId: Int) {
        viewModelScope.launch {
            try {
                // update visit state to confirmed
                _uiState.update { it.copy(mensaje = "Visita confirmada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun cancelarVisita(visitaId: Int) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(mensaje = "Visita cancelada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
