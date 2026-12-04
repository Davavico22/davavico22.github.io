package com.example.agendadebarrio

import android.util.Patterns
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private data class ErroresInscripcion(
    val nombre: String?,
    val correo: String?,
    val plazas: String?,
) {
    val hayErrores: Boolean get() = nombre != null || correo != null || plazas != null
}

private fun validarInscripcion(nombre: String, correo: String, plazas: String): ErroresInscripcion {
    val cantidad = plazas.trim().toIntOrNull()
    return ErroresInscripcion(
        nombre = if (nombre.isBlank()) "Escribe tu nombre." else null,
        correo = if (Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) {
            null
        } else {
            "Introduce un correo con un formato válido."
        },
        plazas = if (cantidad != null && cantidad in 1..4) null else "Indica entre 1 y 4 plazas.",
    )
}

@Composable
fun FormularioInscripcion(modifier: Modifier = Modifier) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var plazas by rememberSaveable { mutableStateOf("") }
    var intentoEnviar by rememberSaveable { mutableStateOf(false) }
    var resultado by rememberSaveable { mutableStateOf("") }
    val errores = validarInscripcion(nombre, correo, plazas)

    Column(
        modifier = modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Inscripción a la ruta", style = MaterialTheme.typography.headlineSmall)
        CampoInscripcion("Nombre", nombre, errores.nombre.takeIf { intentoEnviar }) {
            nombre = it
            resultado = ""
        }
        CampoInscripcion("Correo electrónico", correo, errores.correo.takeIf { intentoEnviar }, KeyboardType.Email) {
            correo = it
            resultado = ""
        }
        CampoInscripcion("Plazas", plazas, errores.plazas.takeIf { intentoEnviar }, KeyboardType.Number) {
            plazas = it
            resultado = ""
        }
        Button(onClick = {
            intentoEnviar = true
            resultado = if (errores.hayErrores) {
                "Revisa los campos indicados."
            } else {
                "Solicitud revisada para ${nombre.trim()}. La práctica no realiza ninguna reserva."
            }
        }) {
            Text("Comprobar inscripción")
        }
        Text(resultado, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
}

@Composable
private fun CampoInscripcion(
    etiqueta: String,
    valor: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    onCambiar: (String) -> Unit,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambiar,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun FormularioInscripcionPreview() {
    MaterialTheme { FormularioInscripcion() }
}
