package com.example.inaki.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inaki.InakiApp
import com.example.inaki.dominio.enums.*
import com.example.inaki.dominio.modelo.*
import com.example.inaki.dominio.servicios.ServicioAlertas
import com.example.inaki.dominio.servicios.ServicioAnuncios
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

class AsistenteAnuncioViewModel(application: Application) : AndroidViewModel(application) {
    private val contenedor = (application as InakiApp).contenedor
    private val anuncioRepositorio = contenedor.anuncioRepositorio
    private val zonaRepositorio = contenedor.zonaRepositorio
    private val usuarioRepositorio = contenedor.usuarioRepositorio
    private val servicioAlertas = ServicioAlertas(contenedor.alertaRepositorio, com.example.inaki.dominio.abstracciones.NotificadorEmail())
    private val servicioAnuncios = ServicioAnuncios(anuncioRepositorio, object : com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos {
        override fun subir(archivo: String): String = archivo
    }, servicioAlertas)

    private val _uiState = MutableStateFlow(AsistenteAnuncioUiState())
    val uiState: StateFlow<AsistenteAnuncioUiState> = _uiState.asStateFlow()

    fun siguientePaso() {
        _uiState.update { it.copy(paso = (it.paso + 1).coerceAtMost(4)) }
    }

    fun anteriorPaso() {
        _uiState.update { it.copy(paso = (it.paso - 1).coerceAtLeast(1)) }
    }

    fun actualizarCampos(
        titulo: String? = null,
        descripcion: String? = null,
        tipoInmueble: TipoInmueble? = null,
        tipoOperacion: TipoOperacion? = null,
        precio: Double? = null,
        zonaId: Int? = null,
        superficieM2: Double? = null,
        dormitorios: Int? = null,
        banos: Int? = null,
        moneda: Moneda? = null
    ) {
        _uiState.update { current ->
            current.copy(
                titulo = titulo ?: current.titulo,
                descripcion = descripcion ?: current.descripcion,
                tipoInmueble = tipoInmueble ?: current.tipoInmueble,
                tipoOperacion = tipoOperacion ?: current.tipoOperacion,
                precio = precio ?: current.precio,
                zonaId = zonaId ?: current.zonaId,
                superficieM2 = superficieM2 ?: current.superficieM2,
                dormitorios = dormitorios ?: current.dormitorios,
                banos = banos ?: current.banos,
                moneda = moneda ?: current.moneda
            )
        }
    }

    private suspend fun construirAnuncio(usuarioId: Int, publicar: Boolean): Anuncio {
        val zonasList = zonaRepositorio.observarTodas().first()
        val zonaObj = zonasList.firstOrNull { it.id == _uiState.value.zonaId } ?: Zona(1, "Obrajes", "La Paz", "")
        val ubicacion = Ubicacion(-16.50, -68.12, "Dirección demo", false, zonaObj)
        val inmueble = Inmueble(0, _uiState.value.tipoInmueble, _uiState.value.superficieM2, _uiState.value.dormitorios, _uiState.value.banos, true, true, "Servicios básicos", ubicacion).apply {
            fotos.add(Foto(0, "demo://foto/1", 1, true))
        }

        val condicion: CondicionOperacion = when (_uiState.value.tipoOperacion) {
            TipoOperacion.ALQUILER -> Alquiler(_uiState.value.moneda, "", _uiState.value.precio, _uiState.value.precio, 12)
            TipoOperacion.VENTA -> Venta(_uiState.value.moneda, "", _uiState.value.precio, true)
            TipoOperacion.ANTICRETICO -> Anticretico(_uiState.value.moneda, "", _uiState.value.precio, 24)
        }

        return Anuncio(
            id = 0,
            titulo = _uiState.value.titulo.ifBlank { "Inmueble nuevo" },
            descripcion = _uiState.value.descripcion,
            fechaPublicacion = Date(),
            fechaUltimaConfirmacion = Date(),
            inmueble = inmueble,
            condicion = condicion
        ).apply {
            this.estado = if (publicar) Publicado() else Borrador()
        }
    }

    fun guardarBorrador(usuarioId: Int) {
        viewModelScope.launch {
            try {
                val anuncio = construirAnuncio(usuarioId, false)
                servicioAnuncios.crear(usuarioId, anuncio, usuarioRepositorio)
                _uiState.update { it.copy(mensaje = "Borrador guardado", completado = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun publicarAnuncio(usuarioId: Int) {
        viewModelScope.launch {
            try {
                val anuncio = construirAnuncio(usuarioId, true)
                servicioAnuncios.crear(usuarioId, anuncio, usuarioRepositorio)
                _uiState.update { it.copy(mensaje = "Anuncio publicado con éxito", completado = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = e.localizedMessage) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
