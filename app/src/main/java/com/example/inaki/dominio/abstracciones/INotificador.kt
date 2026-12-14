package com.example.inaki.dominio.abstracciones

import android.util.Log
import com.example.inaki.BuildConfig

interface INotificador {
    fun enviar(destinatario: String, mensaje: String)
}

class NotificadorEmail : INotificador {
    override fun enviar(destinatario: String, mensaje: String) {
        if (BuildConfig.DEBUG) {
            Log.d("NotificadorEmail", "Enviando a $destinatario: $mensaje")
        }
    }
}

class NotificadorWhatsApp : INotificador {
    override fun enviar(destinatario: String, mensaje: String) {
        if (BuildConfig.DEBUG) {
            Log.d("NotificadorWhatsApp", "Enviando a $destinatario: $mensaje")
        }
    }
}

class NotificadorPush : INotificador {
    override fun enviar(destinatario: String, mensaje: String) {
        if (BuildConfig.DEBUG) {
            Log.d("NotificadorPush", "Enviando a $destinatario: $mensaje")
        }
    }
}
