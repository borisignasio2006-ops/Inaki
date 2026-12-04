package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.abstracciones.NotificadorEmail
import com.example.inaki.dominio.enums.*
import com.example.inaki.dominio.modelo.*
import com.example.inaki.dominio.servicios.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

class DetalleAnuncioViewModel(
    application: Application,
    private val anuncioId: Int
) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val anuncioRepositorio = contenedor.anuncioRepositorio
    private val usuarioRepositorio = contenedor.usuarioRepositorio
    private val favoritoRepositorio = contenedor.favoritoRepositorio
    private val consultaRepositorio = contenedor.consultaRepositorio
    private val reporteRepositorio = contenedor.reporteRepositorio

    private val servicioFavoritos = ServicioFavoritos(favoritoRepositorio)
    private val servicioConsultas = ServicioConsultas(consultaRepositorio, NotificadorEmail())
    private val servicioVisitas = ServicioVisitas(consultaRepositorio)
    private val servicioReportes = ServicioReportes(reporteRepositorio)

    private val _uiState = MutableStateFlow(DetalleAnuncioUiState())
    val uiState: StateFlow<DetalleAnuncioUiState> = _uiState.asStateFlow()

    init {
        cargarDetalle()
    }

    private fun cargarDetalle() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val anuncio = anuncioRepositorio.obtenerPorId(anuncioId)
                val duenoId = anuncioRepositorio.duenoIdDeAnuncio(anuncioId)
                val dueno = duenoId?.let { usuarioRepositorio.obtenerPorId(it) }

                _uiState.update {
                    it.copy(
                        anuncio = anuncio,
                        dueno = dueno,
                        cargando = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, mensaje = e.localizedMessage) }
            }
        }
    }

    fun verificarFavorito(usuarioActual: Usuario?) {
        if (usuarioActual == null) return
        val esFav = usuarioActual.favoritos.any { it.anuncio.id == anuncioId }
        _uiState.update { it.copy(esFavorito = esFav) }
    }

    fun alternarFavorito(usuarioActual: Usuario?) {
        if (usuarioActual == null) {
            _uiState.update { it.copy(mensaje = "Debe iniciar sesión para guardar favoritos") }
            return
        }
        viewModelScope.launch {
            try {
                val actual = _uiState.value.esFavorito
                if (actual) {
                    servicioFavoritos.quitar(usuarioActual.id, anuncioId)
                    usuarioActual.favoritos.removeIf { it.anuncio.id == anuncioId }
                    _uiState.update { it.copy(esFavorito = false, mensaje = "Eliminado de favoritos") }
                } else {
                    servicioFavoritos.guardar(usuarioActual.id, anuncioId)
                    val anuncio = _uiState.value.anuncio
                    if (anuncio != null) {
                        usuarioActual.favoritos.add(Favorito(0, Date(), anuncio))
                    }
                    _uiState.update { it.copy(esFavorito = true, mensaje = "Agregado a favoritos") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun enviarConsulta(mensajeTexto: String, canal: CanalContacto, usuarioActual: Usuario?) {
        if (usuarioActual == null) {
            _uiState.update { it.copy(mensaje = "Debe iniciar sesión para enviar consultas") }
            return
        }
        val anuncio = _uiState.value.anuncio ?: return
        viewModelScope.launch {
            try {
                val consulta = Consulta(0, mensajeTexto, canal, EstadoConsulta.PENDIENTE, Date(), anuncio)
                servicioConsultas.enviar(usuarioActual.id, consulta)
                _uiState.update { it.copy(mensaje = "Consulta enviada con éxito") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun solicitarVisita(consultaId: Int, fechaHora: Date) {
        viewModelScope.launch {
            try {
                servicioVisitas.solicitar(consultaId, fechaHora)
                _uiState.update { it.copy(mensaje = "Visita solicitada con éxito") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun reportar(motivo: MotivoReporte, descripcion: String, usuarioActual: Usuario?) {
        if (usuarioActual == null) {
            _uiState.update { it.copy(mensaje = "Debe iniciar sesión para reportar") }
            return
        }
        val anuncio = _uiState.value.anuncio ?: return
        viewModelScope.launch {
            try {
                val reporte = Reporte(0, motivo, descripcion, EstadoReporte.ABIERTO, Date(), anuncio)
                servicioReportes.denunciar(usuarioActual.id, reporte)
                _uiState.update { it.copy(mensaje = "Reporte enviado correctamente") }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        fun provideFactory(application: Application, anuncioId: Int): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DetalleAnuncioViewModel(application, anuncioId) as T
                }
            }
    }
}
