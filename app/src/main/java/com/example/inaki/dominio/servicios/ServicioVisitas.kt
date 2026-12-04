package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IConsultaRepositorio
import com.example.inaki.dominio.modelo.Visita
import java.util.Date

class ServicioVisitas(
    private val repositorio: IConsultaRepositorio
) {
    suspend fun solicitar(consultaId: Int, fechaHora: Date): Int {
        val visita = Visita(id = 0, fechaHora = fechaHora, estado = com.example.inaki.dominio.enums.EstadoVisita.SOLICITADA)
        return repositorio.agregarVisita(consultaId, visita)
    }
}
