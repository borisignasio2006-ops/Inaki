package com.example.inaki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.example.inaki.ui.navegacion.Pantalla
import com.example.inaki.ui.pantallas.*
import com.example.inaki.ui.theme.InakiTheme
import com.example.inaki.ui.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {
    private val sesionViewModel: SesionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Firebase.initialize(context = this)
        // AppCheckInstaller.instalar() // Desactivado temporalmente para evitar errores de token en desarrollo

        enableEdgeToEdge()
        setContent {
            InakiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val state by sesionViewModel.uiState.collectAsState()

                    if (state.restaurandoSesion) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        when (val pantalla = state.pantallaActual) {
                            is Pantalla.Login -> LoginScreen(sesionViewModel)
                            is Pantalla.Registro -> RegistroScreen(sesionViewModel)
                            is Pantalla.Main -> MainScreen(sesionViewModel)
                            is Pantalla.DetalleAnuncio -> DetalleAnuncioScreen(sesionViewModel, pantalla.anuncioId)
                        }
                    }
                }
            }
        }
    }
}
