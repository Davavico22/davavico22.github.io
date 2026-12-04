package com.example.agendadebarrio

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun MensajesRuta() {
    val context = LocalContext.current
    val mensajes = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var acercaDeVisible by rememberSaveable { mutableStateOf(false) }
    var favorita by rememberSaveable { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(mensajes) }) { paddingInterior ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingInterior).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Paseo por el barrio", style = MaterialTheme.typography.headlineSmall)
            Text(if (favorita) "En tus favoritos" else "Disponible para guardar")
            Button(
                enabled = !favorita,
                onClick = {
                    favorita = true
                    scope.launch {
                        // El resultado distingue pulsar Deshacer de cerrar el aviso.
                        val resultado = mensajes.showSnackbar(
                            message = "Ruta añadida a favoritos",
                            actionLabel = "Deshacer",
                            withDismissAction = true,
                            duration = SnackbarDuration.Long,
                        )
                        if (resultado == SnackbarResult.ActionPerformed) favorita = false
                    }
                },
            ) {
                Text("Añadir a favoritos")
            }
            TextButton(onClick = { acercaDeVisible = true }) {
                Text("Acerca de")
            }
        }
    }

    if (acercaDeVisible) {
        AlertDialog(
            onDismissRequest = { acercaDeVisible = false },
            title = { Text("Acerca de Agenda de barrio") },
            text = { Text("Consulta rutas y actividades del barrio. Identificador de la práctica: RB-01.") },
            confirmButton = {
                TextButton(onClick = { acercaDeVisible = false }) { Text("Cerrar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    acercaDeVisible = false
                    Toast.makeText(context, "Código: RB-01", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Mostrar código")
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MensajesRutaPreview() {
    MaterialTheme { MensajesRuta() }
}
