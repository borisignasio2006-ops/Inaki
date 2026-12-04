package com.example.inaki.dominio.servicios

import com.example.inaki.dominio.abstracciones.IAnuncioRepositorio
import com.example.inaki.dominio.filtros.FiltroBusqueda
import com.example.inaki.dominio.modelo.Anuncio

class ServicioBusqueda(
    private val repositorio: IAnuncioRepositorio
) {
    fun buscar(anuncios: List<Anuncio>, filtros: List<FiltroBusqueda>): List<Anuncio> {
        val filtrados = anuncios.filter { anuncio ->
            filtros.all { it.cumple(anuncio) }
        }
        return filtrados
    }
}
