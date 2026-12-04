package com.example.inaki

import android.app.Application

class InakiApp : Application() {
    val contenedor: ContenedorApp by lazy {
        ContenedorApp(this)
    }
}
