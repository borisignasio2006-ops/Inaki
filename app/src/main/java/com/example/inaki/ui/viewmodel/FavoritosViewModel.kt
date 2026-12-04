package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.servicios.ServicioFavoritos
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val favoritoRepositorio = contenedor.favoritoRepositorio
    private val servicioFavoritos = ServicioFavoritos(favoritoRepositorio)

    private val _uiState = MutableStateFlow(FavoritosUiState())
    val uiState: StateFlow<FavoritosUiState> = _uiState.asStateFlow()

    fun cargarFavoritos(usuarioId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            favoritoRepositorio.observarPorUsuario(usuarioId).catch { e ->
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }.collect { favs ->
                _uiState.update { it.copy(favoritos = favs, cargando = false) }
            }
        }
    }

    fun quitarFavorito(usuarioId: Int, anuncioId: Int) {
        viewModelScope.launch {
            try {
                servicioFavoritos.quitar(usuarioId, anuncioId)
                _uiState.update { it.copy(mensaje = "Eliminado de favoritos") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
