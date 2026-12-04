package com.example.inaki.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.example.inaki.data.local.entidades.AnuncioEntity
import com.example.inaki.data.local.entidades.ReporteEntity

data class ReporteConAnuncio(
    @Embedded val reporte: ReporteEntity,
    @Relation(
        parentColumn = "anuncioId",
        entityColumn = "id",
        entity = AnuncioEntity::class
    )
    val anuncioConDetalle: AnuncioConDetalle
)
