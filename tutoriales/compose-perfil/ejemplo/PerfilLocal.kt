package com.example.agendadebarrio

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val NOMBRE = "nombre"
private const val INTERES = "interes"
private const val FOTO = "foto"

@Composable
fun PerfilLocal(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val preferencias = remember(context) {
        context.getSharedPreferences("${context.packageName}.perfil_demo", Context.MODE_PRIVATE)
    }
    val resolver = context.contentResolver
    var nombre by rememberSaveable { mutableStateOf(preferencias.getString(NOMBRE, "").orEmpty()) }
    var interes by rememberSaveable { mutableStateOf(preferencias.getString(INTERES, "").orEmpty()) }
    var foto by rememberSaveable { mutableStateOf(preferencias.getString(FOTO, null)) }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var nombreIncorrecto by rememberSaveable { mutableStateOf(false) }

    val seleccionarFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        // Si se cancela el selector, se conserva la imagen actual.
        if (uri != null) {
            foto = uri.toString()
            mensaje = ""
        }
    }

    val miniatura by produceState<Bitmap?>(null, foto) {
        value = null
        val uri = foto?.let(Uri::parse) ?: return@produceState
        value = withContext(Dispatchers.IO) {
            try {
                resolver.loadThumbnail(uri, Size(256, 256), null)
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            }
        }
    }

    PerfilCampos(
        nombre = nombre,
        interes = interes,
        nombreIncorrecto = nombreIncorrecto,
        mensaje = mensaje,
        modifier = modifier,
        foto = miniatura,
        tieneFoto = foto != null,
        onNombre = {
            nombre = it
            nombreIncorrecto = false
            mensaje = ""
        },
        onInteres = {
            interes = it
            mensaje = ""
        },
        onElegirFoto = {
            seleccionarFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onQuitarFoto = {
            foto = null
            mensaje = ""
        },
        onGuardar = guardar@{
            val nombreLimpio = nombre.trim()
            if (nombreLimpio.isEmpty()) {
                nombreIncorrecto = true
                mensaje = ""
                return@guardar
            }

            val antes = preferencias.getString(FOTO, null)
            val nuevaFoto = foto
            if (nuevaFoto != null) {
                val uri = Uri.parse(nuevaFoto)
                try {
                    // El URI guardado también necesita permiso de lectura para el próximo arranque.
                    resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {
                    mensaje = "No se pudo conservar el acceso a la foto. Elige otra o guarda sin foto."
                    return@guardar
                }
            }

            preferencias.edit()
                .putString(NOMBRE, nombreLimpio)
                .putString(INTERES, interes.trim())
                .putString(FOTO, nuevaFoto)
                .apply()

            // En este ejemplo solo el perfil utiliza el permiso de la imagen anterior.
            if (antes != null && antes != nuevaFoto) {
                try {
                    resolver.releasePersistableUriPermission(Uri.parse(antes), Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {
                    // El sistema puede haber retirado ya el permiso.
                }
            }
            mensaje = "Perfil guardado."
        },
    )
}

@Composable
private fun PerfilCampos(
    nombre: String,
    interes: String,
    nombreIncorrecto: Boolean,
    mensaje: String,
    foto: Bitmap?,
    tieneFoto: Boolean,
    onNombre: (String) -> Unit,
    onInteres: (String) -> Unit,
    onElegirFoto: () -> Unit,
    onQuitarFoto: () -> Unit,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineSmall)
        if (foto == null) {
            Surface(
                modifier = Modifier.size(104.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) { Text("Sin foto") }
            }
        } else {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Foto de perfil",
                modifier = Modifier.size(104.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
        }
        TextButton(onClick = onElegirFoto) { Text("Elegir foto") }
        if (tieneFoto) {
            TextButton(onClick = onQuitarFoto) { Text("Quitar foto") }
        }
        OutlinedTextField(
            value = nombre,
            onValueChange = onNombre,
            label = { Text("Nombre visible") },
            singleLine = true,
            isError = nombreIncorrecto,
            supportingText = if (nombreIncorrecto) ({ Text("Indica cómo quieres aparecer.") }) else null,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = interes,
            onValueChange = onInteres,
            label = { Text("Actividad favorita (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onGuardar) { Text("Guardar perfil") }
        if (mensaje.isNotEmpty()) Text(mensaje)
    }
}

@Preview(showBackground = true)
@Composable
private fun PerfilLocalPreview() {
    MaterialTheme {
        PerfilCampos(
            nombre = "Lucía",
            interes = "Rutas a pie",
            nombreIncorrecto = false,
            mensaje = "",
            foto = null,
            tieneFoto = false,
            onNombre = {},
            onInteres = {},
            onElegirFoto = {},
            onQuitarFoto = {},
            onGuardar = {},
        )
    }
}
