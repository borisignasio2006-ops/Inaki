package com.example.inaki.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.example.inaki.data.local.entidades.FotoEntity
import com.example.inaki.data.local.entidades.InmuebleEntity
import com.example.inaki.data.local.entidades.ZonaEntity

data class InmuebleConDetalle(
    @Embedded val inmueble: InmuebleEntity,
    @Relation(
        parentColumn = "zonaId",
        entityColumn = "id"
    )
    val zona: ZonaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "inmuebleId"
    )
    val fotos: List<FotoEntity>
)
