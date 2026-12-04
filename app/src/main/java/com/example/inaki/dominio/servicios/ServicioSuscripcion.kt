package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IPasarelaPago
import com.example.inaki.dominio.abstracciones.IPlanRepositorio
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.modelo.PlanPublicacion
import com.example.inaki.dominio.modelo.RolAnunciante

class ServicioSuscripcion(
    private val planRepositorio: IPlanRepositorio,
    private val pasarela: IPasarelaPago
) {
    suspend fun contratarPlan(usuarioId: Int, anunciante: RolAnunciante, plan: PlanPublicacion, usuarioRepositorio: IUsuarioRepositorio): Boolean {
        val exito = pasarela.cobrar(plan.precioMensual, com.example.inaki.dominio.enums.Moneda.BOB, "QR")
        if (exito) {
            anunciante.plan = plan
            val usuario = usuarioRepositorio.obtenerPorId(usuarioId)
            if (usuario != null) {
                usuarioRepositorio.actualizar(usuario)
            }
        }
        return exito
    }
}
