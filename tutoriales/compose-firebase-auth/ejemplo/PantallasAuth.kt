package com.example.cursofirebase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val fondo = Color(0xFF121023)
private val acento = Color(0xFF9DE8D6)
private val errorColor = Color(0xFFFFB4AB)

@Composable
fun PantallaInicioAuth(onRegistrar: () -> Unit, onAcceder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF352954), fondo)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Los Spacer de altura fija dan aire a cada bloque y funcionan con el scroll.
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier.size(72.dp).background(Color(0xFF5C477B), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("♫", color = acento, style = MaterialTheme.typography.headlineLarge)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Tu próxima canción empieza aquí",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AccionPrincipal("Crear cuenta", onRegistrar, Modifier.fillMaxWidth())
            // Google y Facebook son opciones visuales. Sus botones están desactivados.
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Continuar con Google", color = Color(0xFFBAB2C8))
            }
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Continuar con Facebook", color = Color(0xFFBAB2C8))
            }
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onAcceder) { Text("Iniciar sesión", color = acento) }
    }
}

// Registro e inicio de sesión comparten este formulario. onEnviar determina la acción.
@Composable
fun FormularioAuth(
    titulo: String,
    onEnviar: (String, String) -> Unit,
    onVolver: () -> Unit,
    cargando: Boolean = false,
    mensaje: String? = null,
    esError: Boolean = false,
    onEditar: () -> Unit = {},
) {
    // Se puede recuperar el correo al recrear la actividad. La contraseña queda en memoria.
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    val colores = TextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = Color(0xFFBAB2C8),
        focusedContainerColor = Color(0xFF3B3250),
        unfocusedContainerColor = Color(0xFF2A233B),
        disabledContainerColor = Color(0xFF2A233B),
        cursorColor = acento,
        focusedIndicatorColor = acento,
    )

    // imePadding reserva espacio para que el teclado no tape el formulario.
    Column(
        modifier = Modifier.fillMaxSize().background(fondo).imePadding()
            .verticalScroll(rememberScrollState()).padding(28.dp),
    ) {
        TextButton(onClick = onVolver, enabled = !cargando) {
            Text("‹ Volver", color = acento)
        }
        Spacer(Modifier.height(24.dp))
        Text("Correo electrónico", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        TextField(
            value = correo,
            onValueChange = {
                correo = it
                onEditar()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Correo electrónico") },
            colors = colores,
            singleLine = true,
            enabled = !cargando,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        Spacer(Modifier.height(20.dp))
        Text("Contraseña", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        TextField(
            value = clave,
            onValueChange = {
                clave = it
                onEditar()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            colors = colores,
            singleLine = true,
            enabled = !cargando,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        Spacer(Modifier.height(32.dp))
        // Se recortan los espacios del correo. La contraseña se entrega tal como se escribió.
        AccionPrincipal(
            texto = if (cargando) "Un momento…" else titulo,
            onClick = { onEnviar(correo.trim(), clave) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            enabled = !cargando && correo.isNotBlank() && clave.isNotEmpty(),
        )
        // El resultado llega desde la lógica de Firebase y se muestra bajo el botón.
        if (mensaje != null) {
            Spacer(Modifier.height(12.dp))
            Text(mensaje, color = if (esError) errorColor else acento)
        }
    }
}

@Composable
fun PantallaSesionAuth(correo: String, onCerrarSesion: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().background(fondo)
            .verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Sesión iniciada", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Text(correo, color = Color.White)
        AccionPrincipal("Cerrar sesión", onCerrarSesion)
    }
}

@Composable
private fun AccionPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = acento,
            contentColor = fondo,
            disabledContainerColor = Color(0xFF3B3250),
            disabledContentColor = Color(0xFFBAB2C8),
        ),
    ) { Text(texto, fontWeight = FontWeight.Bold) }
}

// Las vistas previas reutilizan las pantallas con acciones vacías.
@Preview(name = "Inicio", widthDp = 360, heightDp = 720)
@Composable
private fun PantallaInicioAuthPreview() {
    MaterialTheme {
        PantallaInicioAuth(onRegistrar = {}, onAcceder = {})
    }
}

@Preview(name = "Registro", widthDp = 360, heightDp = 720)
@Composable
private fun RegistroAuthPreview() {
    MaterialTheme {
        FormularioAuth(titulo = "Crear cuenta", onEnviar = { _, _ -> }, onVolver = {})
    }
}

@Preview(name = "Inicio de sesión", widthDp = 360, heightDp = 720)
@Composable
private fun AccesoAuthPreview() {
    MaterialTheme {
        FormularioAuth(titulo = "Iniciar sesión", onEnviar = { _, _ -> }, onVolver = {})
    }
}

@Preview(name = "Sesión iniciada", widthDp = 360, heightDp = 720)
@Composable
private fun SesionAuthPreview() {
    MaterialTheme {
        PantallaSesionAuth(correo = "alumno@example.com", onCerrarSesion = {})
    }
}
