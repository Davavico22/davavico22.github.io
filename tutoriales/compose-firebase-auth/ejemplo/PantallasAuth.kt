package com.example.cursofirebase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val fondo = Color(0xFF121023)
private val acento = Color(0xFF9DE8D6)
private val errorColor = Color(0xFFFFB4AB)

@Composable
fun PantallaInicioAuth(onRegistrar: () -> Unit, onAcceder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF352954), fondo)))
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(72.dp).background(Color(0xFF5C477B), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("♫", color = acento, style = MaterialTheme.typography.headlineLarge)
        }
        Text(
            "Tu próxima canción empieza aquí",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        AccionPrincipal("Crear cuenta", onRegistrar, Modifier.fillMaxWidth())
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text("Continuar con Google", color = Color(0xFFBAB2C8))
        }
        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text("Continuar con Facebook", color = Color(0xFFBAB2C8))
        }
        TextButton(onClick = onAcceder) { Text("Iniciar sesión", color = acento) }
    }
}

@Composable
fun FormularioAuth(
    titulo: String,
    onEnviar: (String, String) -> Unit,
    onVolver: () -> Unit,
    cargando: Boolean = false,
    mensaje: String? = null,
    esError: Boolean = false,
) {
    var correo by remember { mutableStateOf("") }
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

    Column(
        modifier = Modifier.fillMaxSize().background(fondo).imePadding()
            .verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onVolver, enabled = !cargando) {
            Text("‹ Volver", color = acento)
        }
        Text("Correo electrónico", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = correo,
            onValueChange = { correo = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Correo electrónico") },
            colors = colores,
            singleLine = true,
            enabled = !cargando,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        Text("Contraseña", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = clave,
            onValueChange = { clave = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            colors = colores,
            singleLine = true,
            enabled = !cargando,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        AccionPrincipal(
            texto = if (cargando) "Un momento…" else titulo,
            onClick = { onEnviar(correo.trim(), clave) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            enabled = !cargando && correo.isNotBlank() && clave.isNotEmpty(),
        )
        if (mensaje != null) {
            Text(mensaje, color = if (esError) errorColor else acento)
        }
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
