package com.example.inaki.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.example.inaki.data.local.entidades.FavoritoEntity

data class FavoritoConAnuncio(
    @Embedded val favorito: FavoritoEntity,
    @Relation(
        parentColumn = "anuncioId",
        entityColumn = "id",
        entity = com.example.inaki.data.local.entidades.AnuncioEntity::class
    )
    val anuncioConDetalle: AnuncioConDetalle
)
