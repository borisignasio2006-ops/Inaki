package com.example.inaki.data.remote.auth

import com.example.inaki.dominio.abstracciones.IAutenticacionRemota
import com.example.inaki.dominio.abstracciones.SesionRemota
import com.example.inaki.util.Resultado
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AutenticacionFirebase(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : IAutenticacionRemota {

    override fun sesionActual(): SesionRemota? = auth.currentUser?.aSesion()

    override fun observarSesion(): Flow<SesionRemota?> = callbackFlow {
        val oyente = FirebaseAuth.AuthStateListener { fa -> trySend(fa.currentUser?.aSesion()) }
        auth.addAuthStateListener(oyente)
        awaitClose { auth.removeAuthStateListener(oyente) }
    }

    override suspend fun iniciarSesion(correo: String, clave: String) =
        llamar { auth.signInWithEmailAndPassword(correo, clave).await() }
    override suspend fun registrar(correo: String, clave: String) =
        llamar { auth.createUserWithEmailAndPassword(correo, clave).await() }
    override suspend fun enviarCorreoDeRecuperacion(correo: String) =
        llamar { auth.sendPasswordResetEmail(correo).await() }
    override fun cerrarSesion() = auth.signOut()

    private fun FirebaseUser.aSesion() = SesionRemota(uid = uid, correo = email.orEmpty())

    private suspend fun llamar(bloque: suspend () -> Unit): Resultado<Unit> =
        try {
            bloque()
            Resultado.Exito(Unit)
        } catch (e: CancellationException) {
            throw e   // cancelar no es un error: debe propagarse
        } catch (e: Exception) {
            Resultado.Error(traducir(e))
        }

    private fun traducir(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Usa al menos 6 caracteres."
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo."
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo."
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseNetworkException -> "No hay conexión a internet. Revisa tu red e inténtalo de nuevo."
        else -> "No se pudo completar la operación. Inténtalo de nuevo."
    }
}
