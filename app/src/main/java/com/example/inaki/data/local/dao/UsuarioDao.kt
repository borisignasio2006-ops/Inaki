package com.example.inaki.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.inaki.data.local.entidades.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios")
    fun observarTodos(): Flow<List<UsuarioEntity>>

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun obtenerPorId(id: Int): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Update
    suspend fun actualizar(usuario: UsuarioEntity)

    @Query("SELECT duenoId FROM anuncios WHERE id = :anuncioId LIMIT 1")
    suspend fun duenoDeAnuncio(anuncioId: Int): Int?

    @Query("DELETE FROM visitas WHERE consultaId IN (SELECT id FROM consultas WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId))")
    suspend fun eliminarVisitasDeUsuario(usuarioId: Int)

    @Query("DELETE FROM consultas WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarConsultasDeUsuario(usuarioId: Int)

    @Query("DELETE FROM favoritos WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarFavoritosDeUsuario(usuarioId: Int)

    @Query("DELETE FROM alertas WHERE usuarioId = :usuarioId")
    suspend fun eliminarAlertasDeUsuario(usuarioId: Int)

    @Query("DELETE FROM verificaciones WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarVerificacionesDeUsuario(usuarioId: Int)

    @Query("DELETE FROM reportes WHERE usuarioId = :usuarioId OR anuncioId IN (SELECT id FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarReportesDeUsuario(usuarioId: Int)

    @Query("DELETE FROM historial_busqueda WHERE usuarioId = :usuarioId")
    suspend fun eliminarHistorialDeUsuario(usuarioId: Int)

    @Query("DELETE FROM fotos WHERE inmuebleId IN (SELECT inmuebleId FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarFotosDeUsuario(usuarioId: Int)

    @Query("DELETE FROM inmuebles WHERE id IN (SELECT inmuebleId FROM anuncios WHERE duenoId = :usuarioId)")
    suspend fun eliminarInmueblesDeUsuario(usuarioId: Int)

    @Query("DELETE FROM anuncios WHERE duenoId = :usuarioId")
    suspend fun eliminarAnunciosDeUsuario(usuarioId: Int)

    @Query("DELETE FROM usuarios WHERE id = :usuarioId")
    suspend fun eliminarUsuario(usuarioId: Int)

    @androidx.room.Transaction
    suspend fun eliminarDatosCompletosDeUsuario(usuarioId: Int) {
        eliminarVisitasDeUsuario(usuarioId)
        eliminarConsultasDeUsuario(usuarioId)
        eliminarFavoritosDeUsuario(usuarioId)
        eliminarAlertasDeUsuario(usuarioId)
        eliminarVerificacionesDeUsuario(usuarioId)
        eliminarReportesDeUsuario(usuarioId)
        eliminarHistorialDeUsuario(usuarioId)
        eliminarFotosDeUsuario(usuarioId)
        eliminarInmueblesDeUsuario(usuarioId)
        eliminarAnunciosDeUsuario(usuarioId)
        eliminarUsuario(usuarioId)
    }
}
