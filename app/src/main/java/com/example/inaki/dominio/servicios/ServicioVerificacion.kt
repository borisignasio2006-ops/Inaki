package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAlmacenamientoArchivos
import com.example.inaki.dominio.abstracciones.IUsuarioRepositorio
import com.example.inaki.dominio.abstracciones.IVerificacionRepositorio
import com.example.inaki.dominio.enums.EstadoVerificacion
import com.example.inaki.dominio.enums.TipoVerificacion
import com.example.inaki.dominio.modelo.RolAnunciante
import com.example.inaki.dominio.modelo.Verificacion

class ServicioVerificacion(
    private val verificacionRepositorio: IVerificacionRepositorio,
    private val almacenamiento: IAlmacenamientoArchivos
) {
    suspend fun solicitar(usuarioId: Int, tipo: TipoVerificacion, evidencia: String): Int {
        val urlSubida = almacenamiento.subir(evidencia)
        val verificacion = Verificacion(0, tipo, EstadoVerificacion.PENDIENTE, java.util.Date(), urlSubida)
        return verificacionRepositorio.guardarDeUsuario(usuarioId, verificacion)
    }

    suspend fun revisar(verificacionId: Int, usuarioId: Int, decision: Boolean, usuarioRepositorio: IUsuarioRepositorio) {
        val nuevoEstado = if (decision) EstadoVerificacion.APROBADA else EstadoVerificacion.RECHAZADA
        verificacionRepositorio.actualizarEstado(verificacionId, nuevoEstado)

        if (decision) {
            val usuario = usuarioRepositorio.obtenerPorId(usuarioId)
            if (usuario != null) {
                val rolAnun = usuario.roles.filterIsInstance<RolAnunciante>().firstOrNull()
                if (rolAnun != null) {
                    rolAnun.verificado = true
                    usuarioRepositorio.actualizar(usuario)
                }
            }
        }
    }
}
