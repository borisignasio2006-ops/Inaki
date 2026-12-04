package com.example.inaki.data.local

import android.util.Log
import com.example.inaki.data.local.entidades.*
import com.example.inaki.datos.DatosDemo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SemillaDatos {
    suspend fun sembrarSiEstaVacio(database: InakiDatabase) {
        withContext(Dispatchers.IO) {
            val usuarioDao = database.usuarioDao()
            val count = usuarioDao.contarUsuarios()
            if (count == 0) {
                Log.d("SemillaDatos", "Sembrando datos iniciales desde DatosDemo...")
                val zList = DatosDemo.generarZonas()
                val pList = DatosDemo.generarPlanes()
                val (uList, aList) = DatosDemo.generarUsuarios(zList, pList)

                database.zonaDao().insertarTodas(zList.map { ZonaEntity(it.id, it.nombre, it.ciudad, it.poligono) })
                database.planDao().insertarTodos(pList.map { PlanPublicacionEntity(it.id, it.nombre, it.precioMensual, it.maxAnuncios, it.destacado) })

                for (u in uList) {
                    val esBuscador = u.roles.any { it is com.example.inaki.dominio.modelo.RolBuscador }
                    val esAdmin = u.roles.any { it is com.example.inaki.dominio.modelo.RolAdministrador }
                    val rolAnun = u.roles.filterIsInstance<com.example.inaki.dominio.modelo.RolAnunciante>().firstOrNull()
                    val uEntity = UsuarioEntity(
                        id = u.id,
                        nombre = u.nombre,
                        correo = u.correo,
                        telefono = u.telefono,
                        fechaRegistro = u.fechaRegistro,
                        contrasenaHash = u.credencial.contrasenaHash,
                        ultimoCambioCredencial = u.credencial.ultimoCambio,
                        esBuscador = esBuscador,
                        esAdministrador = esAdmin,
                        esAnunciante = rolAnun != null,
                        tipoAnunciante = rolAnun?.tipo?.name,
                        verificadoAnunciante = rolAnun?.verificado ?: false,
                        planId = rolAnun?.plan?.id
                    )
                    usuarioDao.insertar(uEntity)

                    for (v in u.verificaciones) {
                        database.verificacionDao().insertar(VerificacionEntity(v.id, u.id, null, v.tipo.name, v.estado.name, v.fecha, v.evidenciaUrl))
                    }
                    for (f in u.favoritos) {
                        database.favoritoDao().insertar(FavoritoEntity(f.id, u.id, f.anuncio.id, f.fecha))
                    }
                    for (al in u.alertas) {
                        database.alertaDao().insertar(AlertaBusquedaEntity(al.id, u.id, al.tipoOperacion.name, al.precioMin, al.precioMax, al.activa, al.zona?.id))
                    }
                    for (c in u.consultas) {
                        database.consultaDao().insertar(ConsultaEntity(c.id, u.id, c.anuncio.id, c.mensaje, c.canal.name, c.estado.name, c.fecha))
                        for (vis in c.visitas) {
                            database.visitaDao().insertar(VisitaEntity(vis.id, c.id, vis.fechaHora, vis.estado.name))
                        }
                    }
                    for (rep in u.reportes) {
                        database.reporteDao().insertar(ReporteEntity(rep.id, u.id, rep.anuncio.id, rep.motivo.name, rep.descripcion, rep.estado.name, rep.fecha))
                    }
                }

                val anuncioDao = database.anuncioDao()
                for (a in aList) {
                    val dueno = uList.find { it.anuncios.any { ann -> ann.id == a.id } } ?: uList.first()
                    val inm = a.inmueble
                    val inmEntity = InmuebleEntity(
                        id = inm.id,
                        tipo = inm.tipo.name,
                        superficieM2 = inm.superficieM2,
                        dormitorios = inm.dormitorios,
                        banos = inm.banos,
                        amoblado = inm.amoblado,
                        aceptaMascotas = inm.aceptaMascotas,
                        serviciosIncluidos = inm.serviciosIncluidos,
                        latitud = inm.ubicacion.latitud,
                        longitud = inm.ubicacion.longitud,
                        direccion = inm.ubicacion.direccion,
                        esAproximada = inm.ubicacion.esAproximada,
                        zonaId = inm.ubicacion.zona.id,
                        zonaNombre = inm.ubicacion.zona.nombre,
                        zonaCiudad = inm.ubicacion.zona.ciudad,
                        zonaPoligono = inm.ubicacion.zona.poligono
                    )
                    anuncioDao.insertarInmueble(inmEntity)
                    anuncioDao.insertarFotos(inm.fotos.map { FotoEntity(it.id, inm.id, it.url, it.orden, it.esPortada) })

                    val cond = a.condicion
                    val anuncioEntity = AnuncioEntity(
                        id = a.id,
                        duenoId = dueno.id,
                        inmuebleId = inm.id,
                        titulo = a.titulo,
                        descripcion = a.descripcion,
                        fechaPublicacion = a.fechaPublicacion,
                        fechaUltimaConfirmacion = a.fechaUltimaConfirmacion,
                        estado = when (a.estado) {
                            is com.example.inaki.dominio.modelo.Publicado -> "PUBLICADO"
                            is com.example.inaki.dominio.modelo.Pausado -> "PAUSADO"
                            is com.example.inaki.dominio.modelo.Cerrado -> "CERRADO"
                            else -> "BORRADOR"
                        },
                        tipoOperacion = cond.tipo().name,
                        moneda = cond.moneda.name,
                        condicionesExtra = cond.condicionesExtra,
                        precioMensual = (cond as? com.example.inaki.dominio.modelo.Alquiler)?.precioMensual,
                        garantia = (cond as? com.example.inaki.dominio.modelo.Alquiler)?.garantia,
                        mesesMinimos = (cond as? com.example.inaki.dominio.modelo.Alquiler)?.mesesMinimos,
                        precio = (cond as? com.example.inaki.dominio.modelo.Venta)?.precio,
                        negociable = (cond as? com.example.inaki.dominio.modelo.Venta)?.negociable,
                        montoAnticretico = (cond as? com.example.inaki.dominio.modelo.Anticretico)?.montoAnticretico,
                        plazoMeses = (cond as? com.example.inaki.dominio.modelo.Anticretico)?.plazoMeses
                    )
                    anuncioDao.insertarAnuncio(anuncioEntity)

                    for (v in a.verificaciones) {
                        database.verificacionDao().insertar(VerificacionEntity(v.id, null, a.id, v.tipo.name, v.estado.name, v.fecha, v.evidenciaUrl))
                    }
                }
                Log.d("SemillaDatos", "Semilla completada exitosamente.")
            }
        }
    }
}
