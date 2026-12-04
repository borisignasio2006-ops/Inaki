package com.example.inaki.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.example.inaki.data.local.entidades.AnuncioEntity
import com.example.inaki.data.local.entidades.FotoEntity
import com.example.inaki.data.local.entidades.InmuebleEntity
import com.example.inaki.data.local.entidades.VerificacionEntity

data class AnuncioConDetalle(
    @Embedded val anuncio: AnuncioEntity,
    @Relation(
        parentColumn = "inmuebleId",
        entityColumn = "id"
    )
    val inmueble: InmuebleEntity,
    @Relation(
        parentColumn = "inmuebleId",
        entityColumn = "inmuebleId"
    )
    val fotos: List<FotoEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "anuncioId"
    )
    val verificaciones: List<VerificacionEntity>
)
