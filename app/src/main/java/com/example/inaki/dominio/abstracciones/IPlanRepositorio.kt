package com.example.inaki.dominio.abstracciones

import com.example.inaki.dominio.modelo.PlanPublicacion
import kotlinx.coroutines.flow.Flow

interface IPlanRepositorio {
    fun observarTodos(): Flow<List<PlanPublicacion>>
}
