package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAlertaRepositorio
import com.example.inaki.dominio.abstracciones.INotificador
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.modelo.AlertaBusqueda
import com.example.inaki.dominio.modelo.Anuncio
import kotlinx.coroutines.flow.first

class ServicioAlertas(
    private val alertaRepositorio: IAlertaRepositorio,
    private val notificador: INotificador
) {
    suspend fun crear(usuarioId: Int, alerta: AlertaBusqueda): Int {
        return alertaRepositorio.guardar(usuarioId, alerta)
    }

    suspend fun evaluarCoincidencias(anuncio: Anuncio, usuarioRepositorio: IUsuarioRepositorio) {
        val todasAlertas = alertaRepositorio.observarTodas().first()
        for (alerta in todasAlertas) {
            if (alerta.coincideCon(anuncio)) {
                // Find user who configured the alert to notify them
                notificador.enviar("usuario_alerta", "¡Nuevo inmueble coincide con tu alerta: ${anuncio.titulo}!")
            }
        }
    }
}
