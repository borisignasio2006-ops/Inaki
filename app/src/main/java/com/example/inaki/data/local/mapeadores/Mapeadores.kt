package com.example.inaki.data.local.mapeadores

import com.example.inaki.data.local.dao.AnuncioConDetalle
import com.example.inaki.data.local.dao.ConsultaConDetalles
import com.example.inaki.data.local.dao.FavoritoConAnuncio
import com.example.inaki.data.local.dao.ReporteConAnuncio
import com.example.inaki.data.local.entidades.*
import com.example.inaki.dominio.enums.*
import com.example.inaki.dominio.modelo.*

fun ZonaEntity.aDominio(): Zona = Zona(id, nombre, ciudad, poligono)
fun Zona.aEntidad(): ZonaEntity = ZonaEntity(id, nombre, ciudad, poligono)

fun PlanPublicacionEntity.aDominio(): PlanPublicacion = PlanPublicacion(id, nombre, precioMensual, maxAnuncios, destacado)
fun PlanPublicacion.aEntidad(): PlanPublicacionEntity = PlanPublicacionEntity(id, nombre, precioMensual, maxAnuncios, destacado)

fun UsuarioEntity.aDominio(plan: PlanPublicacion? = null): Usuario {
    val cred = Credencial(contrasenaHash, ultimoCambioCredencial)
    return Usuario(id, nombre, correo, telefono, fechaRegistro, cred).apply {
        if (esBuscador) roles.add(RolBuscador())
        if (esAdministrador) roles.add(RolAdministrador())
        if (esAnunciante) {
            val tipo = try { TipoAnunciante.valueOf(tipoAnunciante ?: "PROPIETARIO") } catch (e: Exception) { TipoAnunciante.PROPIETARIO }
            roles.add(RolAnunciante(tipo, verificadoAnunciante).apply {
                this.plan = plan
            })
        }
    }
}

fun Usuario.aEntidad(): UsuarioEntity {
    val esBuscador = roles.any { it is RolBuscador }
    val esAdmin = roles.any { it is RolAdministrador }
    val rolAnun = roles.filterIsInstance<RolAnunciante>().firstOrNull()
    val esAnunciante = rolAnun != null
    return UsuarioEntity(
        id = id,
        nombre = nombre,
        correo = correo,
        telefono = telefono,
        fechaRegistro = fechaRegistro,
        contrasenaHash = credencial.contrasenaHash,
        ultimoCambioCredencial = credencial.ultimoCambio,
        esBuscador = esBuscador,
        esAdministrador = esAdmin,
        esAnunciante = esAnunciante,
        tipoAnunciante = rolAnun?.tipo?.name,
        verificadoAnunciante = rolAnun?.verificado ?: false,
        planId = rolAnun?.plan?.id
    )
}

fun VerificacionEntity.aDominio(): Verificacion {
    val t = try { TipoVerificacion.valueOf(tipo) } catch (e: Exception) { TipoVerificacion.IDENTIDAD }
    val e = try { EstadoVerificacion.valueOf(estado) } catch (e: Exception) { EstadoVerificacion.PENDIENTE }
    return Verificacion(id, t, e, fecha, evidenciaUrl)
}

fun Verificacion.aEntidad(usuarioId: Int?, anuncioId: Int?): VerificacionEntity {
    return VerificacionEntity(id, usuarioId, anuncioId, tipo.name, estado.name, fecha, evidenciaUrl)
}

fun AnuncioConDetalle.aDominio(): Anuncio {
    val zona = Zona(inmueble.zonaId, inmueble.zonaNombre, inmueble.zonaCiudad, inmueble.zonaPoligono)
    val ubicacion = Ubicacion(inmueble.latitud, inmueble.longitud, inmueble.direccion, inmueble.esAproximada, zona)
    val tipoInm = try { TipoInmueble.valueOf(inmueble.tipo) } catch (e: Exception) { TipoInmueble.DEPARTAMENTO }
    val inmuebleObj = Inmueble(
        id = inmueble.id,
        tipo = tipoInm,
        superficieM2 = inmueble.superficieM2,
        dormitorios = inmueble.dormitorios,
        banos = inmueble.banos,
        amoblado = inmueble.amoblado,
        aceptaMascotas = inmueble.aceptaMascotas,
        serviciosIncluidos = inmueble.serviciosIncluidos,
        ubicacion = ubicacion
    ).apply {
        this.fotos.addAll(fotos.map { Foto(it.id, it.url, it.orden, it.esPortada) })
    }

    val moneda = try { Moneda.valueOf(anuncio.moneda) } catch (e: Exception) { Moneda.BOB }
    val tipoOp = try { TipoOperacion.valueOf(anuncio.tipoOperacion) } catch (e: Exception) { TipoOperacion.ALQUILER }

    val condicion: CondicionOperacion = when (tipoOp) {
        TipoOperacion.ALQUILER -> Alquiler(moneda, anuncio.condicionesExtra, anuncio.precioMensual ?: 0.0, anuncio.garantia ?: 0.0, anuncio.mesesMinimos ?: 12)
        TipoOperacion.VENTA -> Venta(moneda, anuncio.condicionesExtra, anuncio.precio ?: 0.0, anuncio.negociable ?: true)
        TipoOperacion.ANTICRETICO -> Anticretico(moneda, anuncio.condicionesExtra, anuncio.montoAnticretico ?: 0.0, anuncio.plazoMeses ?: 24)
    }

    val detalleRef = this
    return Anuncio(
        id = anuncio.id,
        titulo = anuncio.titulo,
        descripcion = anuncio.descripcion,
        fechaPublicacion = anuncio.fechaPublicacion,
        fechaUltimaConfirmacion = anuncio.fechaUltimaConfirmacion,
        inmueble = inmuebleObj,
        condicion = condicion
    ).apply {
        this.estado = when (anuncio.estado.uppercase()) {
            "PUBLICADO" -> Publicado()
            "PAUSADO" -> Pausado()
            "CERRADO" -> Cerrado()
            else -> Borrador()
        }
        this.verificaciones.addAll(detalleRef.verificaciones.map { v ->
            val t = try { TipoVerificacion.valueOf(v.tipo) } catch (e: Exception) { TipoVerificacion.IDENTIDAD }
            val est = try { EstadoVerificacion.valueOf(v.estado) } catch (e: Exception) { EstadoVerificacion.PENDIENTE }
            Verificacion(v.id, t, est, v.fecha, v.evidenciaUrl)
        })
    }
}

fun FavoritoConAnuncio.aDominio(): Favorito {
    return Favorito(favorito.id, favorito.fecha, anuncioConDetalle.aDominio())
}

fun AlertaBusquedaEntity.aDominio(zona: Zona?): AlertaBusqueda {
    val top = try { TipoOperacion.valueOf(tipoOperacion) } catch (e: Exception) { TipoOperacion.ALQUILER }
    return AlertaBusqueda(id, top, precioMin, precioMax, activa).apply {
        this.zona = zona
    }
}

fun AlertaBusqueda.aEntidad(usuarioId: Int): AlertaBusquedaEntity {
    return AlertaBusquedaEntity(
        id = id,
        usuarioId = usuarioId,
        tipoOperacion = tipoOperacion.name,
        precioMin = precioMin,
        precioMax = precioMax,
        activa = activa,
        zonaId = zona?.id
    )
}

fun ConsultaConDetalles.aDominio(): Consulta {
    val can = try { CanalContacto.valueOf(consulta.canal) } catch (e: Exception) { CanalContacto.APP }
    val est = try { EstadoConsulta.valueOf(consulta.estado) } catch (e: Exception) { EstadoConsulta.PENDIENTE }
    return Consulta(
        id = consulta.id,
        mensaje = consulta.mensaje,
        canal = can,
        estado = est,
        fecha = consulta.fecha,
        anuncio = anuncioConDetalle.aDominio()
    ).apply {
        val detalleRef = this@aDominio
        this.visitas.addAll(detalleRef.visitas.map { v ->
            val estV = try { EstadoVisita.valueOf(v.estado) } catch (e: Exception) { EstadoVisita.SOLICITADA }
            Visita(v.id, v.fechaHora, estV)
        })
    }
}

fun ReporteConAnuncio.aDominio(): Reporte {
    val mot = try { MotivoReporte.valueOf(reporte.motivo) } catch (e: Exception) { MotivoReporte.OTRO }
    val est = try { EstadoReporte.valueOf(reporte.estado) } catch (e: Exception) { EstadoReporte.DESCARTADO }
    return Reporte(
        id = reporte.id,
        motivo = mot,
        descripcion = reporte.descripcion,
        estado = est,
        fecha = reporte.fecha,
        anuncio = anuncioConDetalle.aDominio()
    )
}
