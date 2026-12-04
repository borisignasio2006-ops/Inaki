package com.example.inaki.data.local.repositorios

import com.example.inaki.data.local.dao.AnuncioDao
import com.example.inaki.data.local.entidades.*
import com.example.inaki.data.local.mapeadores.aDominio
import com.example.inaki.dominio.abstracciones.IAnuncioRepositorio
import com.example.inaki.dominio.modelo.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnuncioRepositorioLocal(private val anuncioDao: AnuncioDao) : IAnuncioRepositorio {
    override fun observarTodos(): Flow<List<Anuncio>> =
        anuncioDao.observarTodos().map { list -> list.map { it.aDominio() } }

    override fun observarPublicados(): Flow<List<Anuncio>> =
        anuncioDao.observarPublicados().map { list -> list.map { it.aDominio() } }

    override fun observarPorDueno(usuarioId: Int): Flow<List<Anuncio>> =
        anuncioDao.observarPorDueno(usuarioId).map { list -> list.map { it.aDominio() } }

    override fun observarPorId(id: Int): Flow<Anuncio?> =
        anuncioDao.observarPorId(id).map { it?.aDominio() }

    override suspend fun obtenerPorId(id: Int): Anuncio? =
        anuncioDao.obtenerPorId(id)?.aDominio()

    override suspend fun guardar(anuncio: Anuncio, duenoId: Int): Int {
        val inm = anuncio.inmueble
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
        anuncioDao.eliminarFotosDeInmueble(inm.id)
        anuncioDao.insertarFotos(inm.fotos.map { FotoEntity(it.id, inm.id, it.url, it.orden, it.esPortada) })

        val cond = anuncio.condicion
        val anuncioEntity = AnuncioEntity(
            id = anuncio.id,
            duenoId = duenoId,
            inmuebleId = inm.id,
            titulo = anuncio.titulo,
            descripcion = anuncio.descripcion,
            fechaPublicacion = anuncio.fechaPublicacion,
            fechaUltimaConfirmacion = anuncio.fechaUltimaConfirmacion,
            estado = when (anuncio.estado) {
                is Publicado -> "PUBLICADO"
                is Pausado -> "PAUSADO"
                is Cerrado -> "CERRADO"
                else -> "BORRADOR"
            },
            tipoOperacion = cond.tipo().name,
            moneda = cond.moneda.name,
            condicionesExtra = cond.condicionesExtra,
            precioMensual = (cond as? Alquiler)?.precioMensual,
            garantia = (cond as? Alquiler)?.garantia,
            mesesMinimos = (cond as? Alquiler)?.mesesMinimos,
            precio = (cond as? Venta)?.precio,
            negociable = (cond as? Venta)?.negociable,
            montoAnticretico = (cond as? Anticretico)?.montoAnticretico,
            plazoMeses = (cond as? Anticretico)?.plazoMeses
        )
        anuncioDao.insertarAnuncio(anuncioEntity)
        return anuncio.id
    }

    override suspend fun actualizarEstado(anuncio: Anuncio) {
        val existente = anuncioDao.obtenerPorId(anuncio.id) ?: return
        val nuevoEstadoStr = when (anuncio.estado) {
            is Publicado -> "PUBLICADO"
            is Pausado -> "PAUSADO"
            is Cerrado -> "CERRADO"
            else -> "BORRADOR"
        }
        val actualizado = existente.anuncio.copy(estado = nuevoEstadoStr, fechaUltimaConfirmacion = anuncio.fechaUltimaConfirmacion)
        anuncioDao.actualizarAnuncio(actualizado)
    }

    override suspend fun duenoIdDeAnuncio(anuncioId: Int): Int? =
        anuncioDao.duenoIdDeAnuncio(anuncioId)
}
