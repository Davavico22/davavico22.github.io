package com.example.cursofirebase

import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

private const val TAG = "FirebaseAuthPractica"

@Composable
fun CursoFirebaseApp(auth: FirebaseAuth, modifier: Modifier = Modifier) {
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }

    // Firebase conserva la sesión. El listener traslada sus cambios al estado de Compose.
    var usuario by remember(auth) { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { usuario = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    fun ejecutar(
        correo: String,
        accion: String,
        operacion: () -> Task<AuthResult>,
    ) {
        if (cargando) return
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            esError = true
            mensaje = "Escribe un correo electrónico válido."
            return
        }

        cargando = true
        mensaje = null
        operacion().addOnCompleteListener { tarea ->
            cargando = false
            esError = !tarea.isSuccessful
            mensaje = if (tarea.isSuccessful) null else "No se pudo completar la operación. Revisa los datos."

            // Logcat recibe el nombre de la operación y el código, nunca las credenciales.
            if (tarea.isSuccessful) {
                Log.i(TAG, "$accion OK")
            } else {
                val codigo = (tarea.exception as? FirebaseAuthException)?.errorCode
                Log.w(TAG, "$accion KO (${codigo ?: "sin código"})")
            }
        }
    }

    val cuenta = usuario
    if (cuenta != null) {
        PantallaSesionAuth(
            correo = cuenta.email.orEmpty(),
            onCerrarSesion = { auth.signOut() },
            modifier = modifier,
        )
    } else {
        NavigationWrapper(
            modifier = modifier,
            onAcceso = { correo, clave ->
                ejecutar(correo, "Inicio de sesión") {
                    auth.signInWithEmailAndPassword(correo, clave)
                }
            },
            onRegistro = { correo, clave ->
                ejecutar(correo, "Registro") {
                    auth.createUserWithEmailAndPassword(correo, clave)
                }
            },
            cargando = cargando,
            mensaje = mensaje,
            esError = esError,
            onCambiarPantalla = { mensaje = null },
            onEditar = { mensaje = null },
        )
    }
}
