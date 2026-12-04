package com.example.inaki

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inaki.data.local.InakiDatabase
import com.example.inaki.data.local.repositorios.AnuncioRepositorioLocal
import com.example.inaki.dominio.enums.Moneda
import com.example.inaki.dominio.enums.TipoInmueble
import com.example.inaki.dominio.modelo.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class RoomAnuncioTest {
    private lateinit var db: InakiDatabase
    private lateinit var repo: AnuncioRepositorioLocal

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, InakiDatabase::class.java).build()
        repo = AnuncioRepositorioLocal(db.anuncioDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun guardarYLeerAnuncioAlquiler() = runBlocking {
        val zona = Zona(1, "Obrajes", "La Paz", "")
        val ubicacion = Ubicacion(-16.5, -68.1, "Calle 1", false, zona)
        val inmueble = Inmueble(10, TipoInmueble.DEPARTAMENTO, 90.0, 2, 1, true, true, "", ubicacion)
        val condicion = Alquiler(Moneda.BOB, "Extra", 2500.0, 2500.0, 12)
        val anuncio = Anuncio(100, "Depto Prueba", "Desc", Date(), Date(), inmueble, condicion)

        repo.guardar(anuncio, 1)
        val leido = repo.obtenerPorId(100)

        assertEquals("Depto Prueba", leido?.titulo)
        assertEquals(2500.0, (leido?.condicion as? Alquiler)?.precioMensual ?: 0.0, 0.01)
        assertEquals("Obrajes", leido?.inmueble?.ubicacion?.zona?.nombre)
    }
}
