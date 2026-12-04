package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.inaki.data.local.entidades.FotoEntity

@Dao
interface FotoDao {
    @Query("SELECT * FROM fotos WHERE inmuebleId = :inmuebleId")
    suspend fun obtenerPorInmueble(inmuebleId: Int): List<FotoEntity>
}
