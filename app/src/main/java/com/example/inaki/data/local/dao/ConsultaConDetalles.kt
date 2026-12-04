package com.example.inaki.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.example.inaki.data.local.entidades.AnuncioEntity
import com.example.inaki.data.local.entidades.ConsultaEntity
import com.example.inaki.data.local.entidades.VisitaEntity

data class ConsultaConDetalles(
    @Embedded val consulta: ConsultaEntity,
    @Relation(
        parentColumn = "anuncioId",
        entityColumn = "id",
        entity = AnuncioEntity::class
    )
    val anuncioConDetalle: AnuncioConDetalle,
    @Relation(
        parentColumn = "id",
        entityColumn = "consultaId"
    )
    val visitas: List<VisitaEntity>
)
