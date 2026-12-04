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

@Composable
fun NavigationWrapper(
    modifier: Modifier = Modifier,
    onRegistro: (String, String) -> Unit = { _, _ -> },
    onAcceso: (String, String) -> Unit = { _, _ -> },
    cargando: Boolean = false,
    mensaje: String? = null,
    esError: Boolean = false,
    onCambiarPantalla: () -> Unit = {},
) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()

    LaunchedEffect(entrada?.destination?.route) { onCambiarPantalla() }

    NavHost(navController = nav, startDestination = "initial", modifier = modifier) {
        composable("initial") {
            PantallaInicioAuth(
                onRegistrar = { nav.navigate("signUp") { launchSingleTop = true } },
                onAcceder = { nav.navigate("logIn") { launchSingleTop = true } },
            )
        }
        composable("signUp") {
            FormularioAuth(
                titulo = "Crear cuenta",
                onEnviar = onRegistro,
                cargando = cargando,
                mensaje = mensaje,
                esError = esError,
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
                onVolver = { nav.popBackStack() },
            )
        }
    }

    BackHandler(enabled = cargando) {}
}
