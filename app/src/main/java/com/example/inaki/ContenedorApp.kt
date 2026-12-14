package com.example.inaki

import android.content.Context
import com.example.inaki.data.local.InakiDatabase
import com.example.inaki.data.local.SemillaDatos
import com.example.inaki.data.local.repositorios.*
import com.example.inaki.data.remote.auth.AutenticacionFirebase
import com.example.inaki.data.remote.ia.BuscadorIARepositorio
import com.example.inaki.data.remote.ors.OrsRepositorio
import com.example.inaki.dominio.abstracciones.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ContenedorApp(context: Context) {
    private val database: InakiDatabase by lazy {
        InakiDatabase.obtenerInstancia(context)
    }

    val zonaRepositorio: IZonaRepositorio by lazy {
        ZonaRepositorioLocal(database.zonaDao())
    }

    val planRepositorio: IPlanRepositorio by lazy {
        PlanRepositorioLocal(database.planDao())
    }

    val usuarioRepositorio: IUsuarioRepositorio by lazy {
        UsuarioRepositorioLocal(database.usuarioDao(), database.planDao())
    }

    val anuncioRepositorio: IAnuncioRepositorio by lazy {
        AnuncioRepositorioLocal(database.anuncioDao())
    }

    val favoritoRepositorio: IFavoritoRepositorio by lazy {
        FavoritoRepositorioLocal(database.favoritoDao())
    }

    val alertaRepositorio: IAlertaRepositorio by lazy {
        AlertaRepositorioLocal(database.alertaDao(), database.zonaDao())
    }

    val consultaRepositorio: IConsultaRepositorio by lazy {
        ConsultaRepositorioLocal(database.consultaDao(), database.visitaDao())
    }

    val reporteRepositorio: IReporteRepositorio by lazy {
        ReporteRepositorioLocal(database.reporteDao())
    }

    val verificacionRepositorio: IVerificacionRepositorio by lazy {
        VerificacionRepositorioLocal(database.verificacionDao())
    }

    val historialRepositorio: IHistorialRepositorio by lazy {
        HistorialRepositorioLocal(database.historialDao())
    }

    val orsRepositorio: OrsRepositorio by lazy {
        OrsRepositorio()
    }

    val buscadorIA: BuscadorIARepositorio by lazy {
        BuscadorIARepositorio()
    }

    val buscadorIARepositorio: BuscadorIARepositorio by lazy {
        buscadorIA
    }

    val autenticacionRemota: IAutenticacionRemota by lazy {
        AutenticacionFirebase()
    }

    init {
        if (BuildConfig.DEBUG) {
            CoroutineScope(Dispatchers.IO).launch {
                SemillaDatos.sembrarSiEstaVacio(database)
            }
        }
    }
}
