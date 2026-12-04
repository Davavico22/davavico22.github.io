package com.example.cursofirebase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun CursoFirebaseApp(modifier: Modifier = Modifier) {
    val auth = remember { FirebaseAuth.getInstance() }
    var usuario by remember(auth) { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { usuario = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val cuenta = usuario
    if (cuenta == null) {
        PantallasDeAcceso(auth, modifier)
    } else {
        Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Catálogo de prácticas", style = MaterialTheme.typography.headlineMedium)
            Text(if (cuenta.isAnonymous) "Sesión de invitado" else cuenta.email.orEmpty())
            TextButton(onClick = { auth.signOut() }) { Text("Cerrar sesión") }
        }
    }
}

@Composable
private fun PantallasDeAcceso(auth: FirebaseAuth, modifier: Modifier) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun ejecutar(accion: suspend () -> Unit) {
        if (cargando) return
        cargando = true
        error = null
        scope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseAuthWeakPasswordException) {
                error = "La contraseña no cumple la política del proyecto."
            } catch (e: FirebaseNetworkException) {
                error = "Comprueba tu conexión e inténtalo de nuevo."
            } catch (e: Exception) {
                error = "No se pudo completar la operación. Revisa los datos e inténtalo de nuevo."
            } finally {
                cargando = false
            }
        }
    }

    fun abrir(ruta: String) {
        error = null
        nav.navigate(ruta) { launchSingleTop = true }
    }

    fun volver() {
        error = null
        nav.popBackStack()
    }

    Column(modifier.imePadding()) {
        NavHost(nav, startDestination = "inicio", modifier = Modifier.weight(1f)) {
            composable("inicio") {
                ColumnaFormulario {
                    Text("Catálogo musical", style = MaterialTheme.typography.headlineMedium)
                    Button(onClick = { abrir("registro") }, enabled = !cargando) {
                        Text("Crear cuenta")
                    }
                    OutlinedButton(onClick = { abrir("acceso") }, enabled = !cargando) {
                        Text("Iniciar sesión")
                    }
                    TextButton(
                        onClick = { ejecutar { auth.signInAnonymously().await() } },
                        enabled = !cargando,
                    ) {
                        Text("Continuar como invitado")
                    }
                }
            }
            composable("registro") {
                FormularioAuth("Crear cuenta", cargando, ::volver) { correo, clave ->
                    ejecutar { auth.createUserWithEmailAndPassword(correo, clave).await() }
                }
            }
            composable("acceso") {
                FormularioAuth("Iniciar sesión", cargando, ::volver) { correo, clave ->
                    ejecutar { auth.signInWithEmailAndPassword(correo, clave).await() }
                }
            }
        }
        if (cargando) {
            Text("Un momento…", modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
        }
        error?.let {
            Text(
                it,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ColumnaFormulario(contenido: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { contenido() }
}

@Composable
private fun FormularioAuth(
    titulo: String,
    cargando: Boolean,
    volver: () -> Unit,
    enviar: (String, String) -> Unit,
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    ColumnaFormulario {
        TextButton(onClick = volver, enabled = !cargando) { Text("Volver") }
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Correo") },
            singleLine = true,
            enabled = !cargando,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            singleLine = true,
            enabled = !cargando,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        Button(
            onClick = { enviar(correo.trim(), clave) },
            enabled = !cargando && correo.isNotBlank() && clave.isNotEmpty(),
        ) { Text(titulo) }
    }
}
