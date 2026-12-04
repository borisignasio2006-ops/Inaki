package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.modelo.*
import com.example.inaki.dominio.servicios.ServicioAlertas
import com.example.inaki.dominio.servicios.ServicioAnuncios
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MisAnunciosViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val anuncioRepositorio = contenedor.anuncioRepositorio
    private val usuarioRepositorio = contenedor.usuarioRepositorio
    private val servicioAlertas = ServicioAlertas(contenedor.alertaRepositorio, com.example.inaki.dominio.abstracciones.NotificadorEmail())
    private val servicioAnuncios = ServicioAnuncios(anuncioRepositorio, object : com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos {
        override fun subir(archivo: String): String = archivo
    }, servicioAlertas)

    private val _uiState = MutableStateFlow(MisAnunciosUiState())
    val uiState: StateFlow<MisAnunciosUiState> = _uiState.asStateFlow()

    fun cargar(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            anuncioRepositorio.observarPorDueno(usuarioId).catch { e ->
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }.collect { list ->
                _uiState.update { it.copy(misAnuncios = list, cargando = false) }
            }
        }
    }

    fun publicar(anuncio: Anuncio) {
        viewModelScope.launch {
            try {
                anuncio.estado = Publicado()
                anuncioRepositorio.actualizarEstado(anuncio)
                _uiState.update { it.copy(mensaje = "Anuncio publicado") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun pausar(anuncio: Anuncio) {
        viewModelScope.launch {
            try {
                anuncio.estado = Pausado()
                anuncioRepositorio.actualizarEstado(anuncio)
                _uiState.update { it.copy(mensaje = "Anuncio pausado") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun cerrar(anuncio: Anuncio) {
        viewModelScope.launch {
            try {
                anuncio.estado = Cerrado()
                anuncioRepositorio.actualizarEstado(anuncio)
                _uiState.update { it.copy(mensaje = "Anuncio cerrado") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun confirmarDisponibilidad(anuncioId: Int) {
        viewModelScope.launch {
            try {
                servicioAnuncios.confirmarDisponibilidad(anuncioId)
                _uiState.update { it.copy(mensaje = "Disponibilidad confirmada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
