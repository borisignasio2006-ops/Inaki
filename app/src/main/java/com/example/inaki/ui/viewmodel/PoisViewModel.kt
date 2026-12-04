package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.data.remote.ors.CategoriaCercana
import com.example.inaki.data.remote.ors.PoiCercano
import com.example.inaki.util.Resultado
import com.example.inaki.util.distanciaHaversineMetros
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PoisUiState(
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val esAproximada: Boolean = false,
    val categoriaSeleccionada: CategoriaCercana = CategoriaCercana.FARMACIA,
    val radioMetros: Int = 500,
    val todosLosPois: List<PoiCercano> = emptyList(),
    val poisFiltrados: List<PoiCercano> = emptyList(),
    val resumenServicios: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

class PoisViewModel(
    application: Application,
    private val latitud: Double,
    private val longitud: Double,
    private val esAproximada: Boolean
) : AndroidViewModel(application) {
    private val orsRepositorio = (application as InakiApp).contenedor.orsRepositorio

    private val radioInicial = if (esAproximada) 500 else 500

    private val _uiState = MutableStateFlow(
        PoisUiState(
            latitud = latitud,
            longitud = longitud,
            esAproximada = esAproximada,
            radioMetros = radioInicial
        )
    )
    val uiState: StateFlow<PoisUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun seleccionarCategoria(categoria: CategoriaCercana) {
        _uiState.update { current ->
            val filtrados = current.todosLosPois.filter { it.categoria == categoria }
            current.copy(categoriaSeleccionada = categoria, poisFiltrados = filtrados)
        }
    }

    fun setRadio(radio: Int) {
        val radioAjustado = if (esAproximada) maxOf(500, radio) else radio
        if (_uiState.value.radioMetros == radioAjustado) return
        _uiState.update { it.copy(radioMetros = radioAjustado) }
        cargar()
    }

    fun cargar() {
        val radio = _uiState.value.radioMetros
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            val res = orsRepositorio.pois(latitud, longitud, radio, CategoriaCercana.entries, limite = 40)
            when (res) {
                is Resultado.Exito<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val rawPois = res.datos as List<PoiCercano>
                    val poisConDistancia = rawPois.map { poi ->
                        val d = poi.distanciaMetros ?: distanciaHaversineMetros(latitud, longitud, poi.latitud, poi.longitud)
                        poi.copy(distanciaMetros = d)
                    }.sortedBy { it.distanciaMetros ?: Double.MAX_VALUE }

                    val categoriasPresentes = poisConDistancia
                        .filter { (it.distanciaMetros ?: Double.MAX_VALUE) <= 500.0 }
                        .map { it.categoria }
                        .distinct()
                    val totalCats = CategoriaCercana.entries.size
                    val resumen = "Entorno: ${categoriasPresentes.size} de $totalCats servicios a menos de 500 m"

                    val catSel = _uiState.value.categoriaSeleccionada
                    val filtrados = poisConDistancia.filter { it.categoria == catSel }

                    _uiState.update {
                        it.copy(
                            cargando = false,
                            todosLosPois = poisConDistancia,
                            poisFiltrados = filtrados,
                            resumenServicios = resumen
                        )
                    }
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = res.mensaje
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            latitud: Double,
            longitud: Double,
            esAproximada: Boolean
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PoisViewModel(application, latitud, longitud, esAproximada) as T
            }
        }
    }
}
