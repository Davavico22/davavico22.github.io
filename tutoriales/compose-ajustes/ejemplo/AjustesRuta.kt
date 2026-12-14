package com.example.agendadebarrio

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private data class PreferenciasRuta(
    val temaOscuro: Boolean = false,
    val mostrarDetalles: Boolean = true,
)

private class AlmacenAjustes(context: Context) {
    private val archivo = context.getSharedPreferences(
        "${context.packageName}.ajustes_ruta",
        Context.MODE_PRIVATE,
    )

    fun leer() = PreferenciasRuta(
        temaOscuro = archivo.getBoolean(TEMA_OSCURO, false),
        mostrarDetalles = archivo.getBoolean(MOSTRAR_DETALLES, true),
    )

    fun guardar(nuevas: PreferenciasRuta) {
        // Un editor reúne ambos cambios en una misma escritura.
        archivo.edit()
            .putBoolean(TEMA_OSCURO, nuevas.temaOscuro)
            .putBoolean(MOSTRAR_DETALLES, nuevas.mostrarDetalles)
            .apply()
    }

    private companion object {
        const val TEMA_OSCURO = "tema_oscuro"
        const val MOSTRAR_DETALLES = "mostrar_detalles"
    }
}

@Composable
fun AjustesRuta(modifier: Modifier = Modifier) {
    val contexto = LocalContext.current.applicationContext
    val almacen = remember(contexto) { AlmacenAjustes(contexto) }
    var ajustes by remember(almacen) { mutableStateOf(almacen.leer()) }

    MaterialTheme(colorScheme = if (ajustes.temaOscuro) darkColorScheme() else lightColorScheme()) {
        Surface(modifier = modifier.fillMaxSize()) {
            PantallaAjustes(
                ajustes = ajustes,
                onCambiar = { nuevos ->
                    // Compose recibe el estado nuevo y el almacén lo conserva para el próximo arranque.
                    ajustes = nuevos
                    almacen.guardar(nuevos)
                },
            )
        }
    }
}

@Composable
private fun PantallaAjustes(ajustes: PreferenciasRuta, onCambiar: (PreferenciasRuta) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineSmall)
        InterruptorAjuste("Tema oscuro", ajustes.temaOscuro) {
            onCambiar(ajustes.copy(temaOscuro = it))
        }
        InterruptorAjuste("Mostrar detalles de las rutas", ajustes.mostrarDetalles) {
            onCambiar(ajustes.copy(mostrarDetalles = it))
        }
        Text("Paseo por el barrio", style = MaterialTheme.typography.titleMedium)
        if (ajustes.mostrarDetalles) {
            Text("Recorrido de 30 minutos con dos paradas.")
        }
    }
}

@Composable
private fun InterruptorAjuste(nombre: String, activo: Boolean, onCambiar: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = activo,
            role = Role.Switch,
            onValueChange = onCambiar,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(nombre, modifier = Modifier.weight(1f))
        Switch(
            checked = activo,
            onCheckedChange = null,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AjustesRutaPreview() {
    MaterialTheme { PantallaAjustes(PreferenciasRuta(), onCambiar = {}) }
}
