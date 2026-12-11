package com.example.inaki.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.inaki.data.local.dao.*
import com.example.inaki.data.local.entidades.*

@Database(
    entities = [
        ZonaEntity::class,
        PlanPublicacionEntity::class,
        UsuarioEntity::class,
        InmuebleEntity::class,
        FotoEntity::class,
        AnuncioEntity::class,
        FavoritoEntity::class,
        AlertaBusquedaEntity::class,
        ConsultaEntity::class,
        VisitaEntity::class,
        ReporteEntity::class,
        VerificacionEntity::class,
        HistorialBusquedaEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class InakiDatabase : RoomDatabase() {

    abstract fun zonaDao(): ZonaDao
    abstract fun planDao(): PlanDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun anuncioDao(): AnuncioDao
    abstract fun fotoDao(): FotoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun alertaDao(): AlertaDao
    abstract fun consultaDao(): ConsultaDao
    abstract fun visitaDao(): VisitaDao
    abstract fun reporteDao(): ReporteDao
    abstract fun verificacionDao(): VerificacionDao
    abstract fun historialDao(): HistorialDao

    companion object {
        @Volatile
        private var INSTANCE: InakiDatabase? = null

        fun obtenerInstancia(context: Context): InakiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InakiDatabase::class.java,
                    "inaki_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
