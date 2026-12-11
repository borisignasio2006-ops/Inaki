package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.TipoOperacion
import com.example.inaki.dominio.filtros.FiltroBusqueda
import com.example.inaki.dominio.modelo.Anuncio
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExplorarViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val anuncioRepositorio = contenedor.anuncioRepositorio
    private val historialRepositorio = contenedor.historialRepositorio

    private val usuarioIdDemo = 1

    private val _uiState = MutableStateFlow(ExplorarUiState())
    val uiState: StateFlow<ExplorarUiState> = _uiState.asStateFlow()

    init {
        observarAnuncios()
        observarHistorial()
    }

    private fun observarAnuncios() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            anuncioRepositorio.observarPublicados().catch { e ->
                _uiState.update { it.copy(cargando = false, mensajeError = e.localizedMessage) }
            }.collect { anuncios ->
                _uiState.update { current ->
                    val filtrados = filtrarYOrdenar(
                        anuncios,
                        current.textoBusqueda,
                        current.operacionSeleccionada,
                        current.filtrosActivos,
                        current.filtrosExtra
                    )
                    current.copy(
                        anuncios = anuncios,
                        anunciosFiltrados = filtrados,
                        cargando = false
                    )
                }
            }
        }
    }

    private fun observarHistorial() {
        viewModelScope.launch {
            historialRepositorio.observarHistorial(usuarioIdDemo).collect { historial ->
                _uiState.update { it.copy(historialBusqueda = historial) }
            }
        }
    }

    fun setTexto(texto: String) {
        _uiState.update { current ->
            val filtrados = filtrarYOrdenar(
                current.anuncios,
                texto,
                current.operacionSeleccionada,
                current.filtrosActivos,
                current.filtrosExtra
            )
            current.copy(textoBusqueda = texto, anunciosFiltrados = filtrados)
        }
    }

    fun ejecutarBusqueda(termino: String) {
        setTexto(termino)
        viewModelScope.launch {
            historialRepositorio.guardarBusqueda(usuarioIdDemo, termino)
        }
        setMostrarHistorial(false)
    }

    fun limpiarHistorial() {
        viewModelScope.launch {
            historialRepositorio.limpiarHistorial(usuarioIdDemo)
        }
    }

    fun setMostrarHistorial(mostrar: Boolean) {
        _uiState.update { it.copy(mostrarHistorial = mostrar) }
    }

    fun setOperacion(op: TipoOperacion?) {
        _uiState.update { current ->
            val filtrados = filtrarYOrdenar(
                current.anuncios,
                current.textoBusqueda,
                op,
                current.filtrosActivos,
                current.filtrosExtra
            )
            current.copy(operacionSeleccionada = op, anunciosFiltrados = filtrados)
        }
    }

    fun aplicarFiltros(filtros: List<FiltroBusqueda>) {
        _uiState.update { current ->
            val filtrados = filtrarYOrdenar(
                current.anuncios,
                current.textoBusqueda,
                current.operacionSeleccionada,
                filtros,
                current.filtrosExtra
            )
            current.copy(filtrosActivos = filtros, anunciosFiltrados = filtrados)
        }
    }

    fun aplicarFiltroExtra(clave: String, filtro: FiltroBusqueda?) {
        _uiState.update { current ->
            val nuevosExtra = current.filtrosExtra.toMutableMap()
            if (filtro == null) {
                nuevosExtra.remove(clave)
            } else {
                nuevosExtra[clave] = filtro
            }
            val filtrados = filtrarYOrdenar(
                current.anuncios,
                current.textoBusqueda,
                current.operacionSeleccionada,
                current.filtrosActivos,
                nuevosExtra
            )
            current.copy(filtrosExtra = nuevosExtra, anunciosFiltrados = filtrados)
        }
    }

    fun setVerMapa(ver: Boolean) {
        _uiState.update { it.copy(verMapa = ver) }
    }

    fun seleccionar(id: Int?) {
        _uiState.update { it.copy(anuncioSeleccionadoId = id) }
    }

    private fun filtrarYOrdenar(
        anuncios: List<Anuncio>,
        texto: String,
        op: TipoOperacion?,
        filtrosBottomSheet: List<FiltroBusqueda>,
        filtrosExtra: Map<String, FiltroBusqueda>
    ): List<Anuncio> {
        val lista = anuncios.filter { anuncio ->
            val coincideTexto = texto.isBlank() ||
                    anuncio.titulo.contains(texto, ignoreCase = true) ||
                    anuncio.inmueble.ubicacion.zona.nombre.contains(texto, ignoreCase = true) ||
                    anuncio.inmueble.ubicacion.direccion.contains(texto, ignoreCase = true)

            val coincideOp = op == null || anuncio.condicion.tipo() == op
            val cumpleBottomSheet = filtrosBottomSheet.all { it.cumple(anuncio) }
            val cumpleExtra = filtrosExtra.values.all { it.cumple(anuncio) }

            coincideTexto && coincideOp && cumpleBottomSheet && cumpleExtra
        }
        return lista
    }
}
