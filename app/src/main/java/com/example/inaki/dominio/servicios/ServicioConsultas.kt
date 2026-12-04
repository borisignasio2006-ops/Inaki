package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IConsultaRepositorio
import com.example.inaki.dominio.abstracciones.INotificador
import com.example.inaki.dominio.enums.EstadoConsulta
import com.example.inaki.dominio.modelo.Consulta

class ServicioConsultas(
    private val repositorio: IConsultaRepositorio,
    private val notificador: INotificador
) {
    suspend fun enviar(usuarioId: Int, consulta: Consulta): Int {
        val id = repositorio.guardar(usuarioId, consulta)
        notificador.enviar("anunciante", "Nueva consulta sobre anuncio: ${consulta.mensaje}")
        return id
    }

    suspend fun responder(consultaId: Int, texto: String) {
        repositorio.actualizarEstado(consultaId, EstadoConsulta.RESPONDIDA)
        notificador.enviar("buscador", "Su consulta fue respondida: $texto")
    }
}
