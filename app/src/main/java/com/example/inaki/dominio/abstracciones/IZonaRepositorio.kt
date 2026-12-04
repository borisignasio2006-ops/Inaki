package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.Zona
import kotlinx.coroutines.flow.Flow

interface IZonaRepositorio {
    fun observarTodas(): Flow<List<Zona>>
}
