package com.example.cursofirebase

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// Las acciones vacías permiten probar la navegación antes de conectar Firebase.
@Composable
fun NavigationWrapper(
    modifier: Modifier = Modifier,
    onRegistro: (String, String) -> Unit = { _, _ -> },
    onAcceso: (String, String) -> Unit = { _, _ -> },
    cargando: Boolean = false,
    mensaje: String? = null,
    esError: Boolean = false,
    onCambiarPantalla: () -> Unit = {},
    onEditar: () -> Unit = {},
) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()

    // Al cambiar de ruta, la app puede borrar el mensaje del formulario anterior.
    LaunchedEffect(entrada?.destination?.route) { onCambiarPantalla() }

    NavHost(navController = nav, startDestination = "initial", modifier = modifier) {
        composable("initial") {
            // launchSingleTop evita duplicar el formulario si ya está arriba en el historial.
            PantallaInicioAuth(
                onRegistrar = { nav.navigate("signUp") { launchSingleTop = true } },
                onAcceder = { nav.navigate("logIn") { launchSingleTop = true } },
            )
        }
        // Las dos rutas reutilizan el diseño y le pasan una acción de envío distinta.
        composable("signUp") {
            FormularioAuth(
                titulo = "Crear cuenta",
                onEnviar = onRegistro,
                cargando = cargando,
                mensaje = mensaje,
                esError = esError,
                onEditar = onEditar,
                onVolver = { nav.popBackStack() },
            )
        }
        composable("logIn") {
            FormularioAuth(
                titulo = "Iniciar sesión",
                onEnviar = onAcceso,
                cargando = cargando,
                mensaje = mensaje,
                esError = esError,
                onEditar = onEditar,
                onVolver = { nav.popBackStack() },
            )
        }
    }

    // Mientras Firebase responde, se consume el botón Atrás del sistema.
    BackHandler(enabled = cargando) {}
}
