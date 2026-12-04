package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.abstracciones.PasarelaQR
import com.example.inaki.dominio.modelo.PlanPublicacion
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.dominio.servicios.ServicioSuscripcion
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlanesViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val planRepositorio = contenedor.planRepositorio
    private val usuarioRepositorio = contenedor.usuarioRepositorio
    private val servicioSuscripcion = ServicioSuscripcion(planRepositorio, PasarelaQR())

    private val _uiState = MutableStateFlow(PlanesUiState())
    val uiState: StateFlow<PlanesUiState> = _uiState.asStateFlow()

    init {
        cargarPlanes()
    }

    private fun cargarPlanes() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            planRepositorio.observarTodos().catch { e ->
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }.collect { list ->
                _uiState.update { it.copy(planes = list, cargando = false) }
            }
        }
    }

    fun contratarPlan(usuarioId: Int, anunciante: RolAnunciante, plan: PlanPublicacion) {
        viewModelScope.launch {
            try {
                val exito = servicioSuscripcion.contratarPlan(usuarioId, anunciante, plan, usuarioRepositorio)
                if (exito) {
                    _uiState.update { it.copy(mensaje = "Plan ${plan.nombre} contratado con éxito") }
                } else {
                    _uiState.update { it.copy(mensaje = "No se pudo procesar el pago") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
