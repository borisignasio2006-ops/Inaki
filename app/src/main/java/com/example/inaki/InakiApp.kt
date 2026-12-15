package com.example.inaki

import android.app.Application
import com.example.inaki.util.AppCheckInstaller

class InakiApp : Application() {
    val contenedor: ContenedorApp by lazy {
        ContenedorApp(this)
    }

    override fun onCreate() {
        super.onCreate()
        AppCheckInstaller.instalar()
    }
}
