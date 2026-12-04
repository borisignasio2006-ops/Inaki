package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.data.remote.ia.CriteriosBusqueda
import com.example.inaki.dominio.filtros.FiltroCompuesto
import com.example.inaki.dominio.filtros.aFiltroCompuesto
import com.example.inaki.dominio.modelo.Zona
import com.example.inaki.util.Resultado
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BusquedaIAUiState(
    val consulta: String = "",
    val criterios: CriteriosBusqueda? = null,
    val filtroCompuesto: FiltroCompuesto? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

class BusquedaIAViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val buscadorIARepositorio = contenedor.buscadorIA
    private val zonaRepositorio = contenedor.zonaRepositorio

    private val _uiState = MutableStateFlow(BusquedaIAUiState())
    val uiState: StateFlow<BusquedaIAUiState> = _uiState.asStateFlow()

    private var zonasCache: List<Zona> = emptyList()

    init {
        viewModelScope.launch {
            try {
                zonasCache = zonaRepositorio.observarTodas().first()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun setConsulta(texto: String) {
        _uiState.update { it.copy(consulta = texto) }
    }

    fun buscar(onResultado: (FiltroCompuesto?) -> Unit) {
        val texto = _uiState.value.consulta
        if (texto.isBlank()) return
        if (_uiState.value.cargando) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            if (zonasCache.isEmpty()) {
                try {
                    zonasCache = zonaRepositorio.observarTodas().first()
                } catch (e: Exception) {
                    // ignore
                }
            }
            val zonasNombres = zonasCache.map { it.nombre }
            val res = buscadorIARepositorio.interpretar(texto, zonasNombres)
            when (res) {
                is Resultado.Exito<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val criterios = res.datos as CriteriosBusqueda
                    val filtroCompuesto = criterios.aFiltroCompuesto(zonasCache)
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            criterios = criterios,
                            filtroCompuesto = filtroCompuesto
                        )
                    }
                    onResultado(filtroCompuesto)
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = res.mensaje
                        )
                    }
                    onResultado(null)
                }
            }
        }
    }

    fun quitarTipoOperacion(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(tipoOperacion = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarTipoInmueble(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(tipoInmueble = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarZona(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(zona = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarPrecio(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(precioMin = null, precioMax = null, moneda = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarDormitorios(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(dormitoriosMin = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarBanos(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(banosMin = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarMascotas(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(aceptaMascotas = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun quitarAmoblado(onUpdate: (FiltroCompuesto?) -> Unit) {
        _uiState.update { current ->
            val nuevosCriterios = current.criterios?.copy(amoblado = null)
            val nuevoFiltro = nuevosCriterios?.aFiltroCompuesto(zonasCache)
            current.copy(criterios = nuevosCriterios, filtroCompuesto = nuevoFiltro)
        }
        onUpdate(_uiState.value.filtroCompuesto)
    }

    fun limpiar(onLimpiar: () -> Unit) {
        _uiState.update { BusquedaIAUiState() }
        onLimpiar()
    }
}
