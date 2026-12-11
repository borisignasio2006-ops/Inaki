package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.data.remote.ors.IsocronaResultado
import com.example.inaki.data.remote.ors.PerfilTransporte
import com.example.inaki.dominio.filtros.FiltroIsocrona
import com.example.inaki.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IsocronaUiState(
    val puntoReferencia: Pair<Double, Double>? = null, // lat, lon
    val minutos: Int = 15,
    val perfil: PerfilTransporte = PerfilTransporte.A_PIE,
    val areaGeoJson: String? = null,
    val filtro: FiltroIsocrona? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
)

class IsocronaViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val orsRepositorio = contenedor.orsRepositorio

    private val _uiState = MutableStateFlow(IsocronaUiState())
    val uiState: StateFlow<IsocronaUiState> = _uiState.asStateFlow()

    fun elegirPunto(lat: Double, lon: Double) {
        _uiState.update { it.copy(puntoReferencia = Pair(lat, lon), mensajeError = null) }
    }

    fun setMinutos(minutos: Int) {
        _uiState.update { it.copy(minutos = minutos) }
    }

    fun setPerfil(perfil: PerfilTransporte) {
        _uiState.update { it.copy(perfil = perfil) }
    }

    fun calcular(onResultado: (FiltroIsocrona?, String?, String?) -> Unit) {
        val punto = _uiState.value.puntoReferencia
        if (punto == null) {
            _uiState.update { it.copy(mensajeError = "Seleccione un punto de referencia en el mapa") }
            onResultado(null, null, "Seleccione un punto de referencia en el mapa")
            return
        }

        val minutos = _uiState.value.minutos
        val perfil = _uiState.value.perfil

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            val resultado = orsRepositorio.isocrona(punto.first, punto.second, minutos, perfil)
            when (resultado) {
                is Resultado.Exito<*> -> {
                    val datos = resultado.datos as IsocronaResultado
                    val filtro = FiltroIsocrona(datos.anillos)
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            areaGeoJson = datos.geoJsonCrudo,
                            filtro = filtro
                        )
                    }
                    onResultado(filtro, datos.geoJsonCrudo, null)
                }
                is Resultado.Error -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = resultado.mensaje
                        )
                    }
                    onResultado(null, null, resultado.mensaje)
                }
            }
        }
    }

    fun limpiar(onLimpiar: () -> Unit) {
        _uiState.update {
            it.copy(
                puntoReferencia = null,
                areaGeoJson = null,
                filtro = null,
                mensajeError = null
            )
        }
        onLimpiar()
    }
}
