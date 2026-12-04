package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import com.example.inaki.data.local.entidades.VisitaEntity

@Dao
interface VisitaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(visita: VisitaEntity): Long

    @Update
    suspend fun actualizar(visita: VisitaEntity)
}
