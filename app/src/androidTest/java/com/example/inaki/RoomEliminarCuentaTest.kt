package com.example.inaki

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inaki.data.local.InakiDatabase
import com.example.inaki.data.local.entidades.UsuarioEntity
import com.example.inaki.data.local.repositorios.UsuarioRepositorioLocal
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class RoomEliminarCuentaTest {
    private lateinit var db: InakiDatabase
    private lateinit var usuarioRepo: UsuarioRepositorioLocal

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, InakiDatabase::class.java).build()
        usuarioRepo = UsuarioRepositorioLocal(db.usuarioDao(), db.planDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun eliminarDatosCompletosDeUsuarioBorraTodo() = runBlocking {
        val uEntity = UsuarioEntity(
            id = 5,
            nombre = "Test User",
            correo = "test@inaki.bo",
            telefono = "70000000",
            fechaRegistro = Date(),
            contrasenaHash = "hash",
            ultimoCambioCredencial = Date(),
            esBuscador = true,
            esAdministrador = false,
            esAnunciante = false,
            tipoAnunciante = null,
            verificadoAnunciante = false,
            planId = null
        )
        db.usuarioDao().insertar(uEntity)

        val leidoAntes = db.usuarioDao().obtenerPorId(5)
        org.junit.Assert.assertNotNull(leidoAntes)

        db.usuarioDao().eliminarDatosCompletosDeUsuario(5)

        val leidoDespues = db.usuarioDao().obtenerPorId(5)
        assertNull(leidoDespues)
    }
}
