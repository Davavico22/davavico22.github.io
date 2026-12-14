package com.example.agendadebarrio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Datos que necesita la pantalla de rutas para dibujar su contenido.
 *
 * @property rutas Nombres de las rutas disponibles.
 * @property favoritas Rutas marcadas durante esta sesión de la pantalla.
 */
data class RutasUiState(
    val rutas: List<String> = listOf("Ruta del mercado", "Paseo del parque"),
    val favoritas: Set<String> = emptySet(),
)

/** Gestiona la selección de favoritas durante el ciclo de vida de la pantalla. */
class RutasViewModel : ViewModel() {
    private val _estado = MutableStateFlow(RutasUiState())

    /** Expone la versión actual de [RutasUiState] para que Compose la observe. */
    val estado: StateFlow<RutasUiState> = _estado.asStateFlow()

    /**
     * Alterna una ruta entre añadida y quitada de favoritos.
     *
     * Se ignoran los nombres que no pertenecen a la lista de rutas.
     *
     * @param ruta Nombre de la ruta que ha pulsado el usuario.
     */
    fun alternarFavorita(ruta: String) {
        _estado.update { actual ->
            if (ruta !in actual.rutas) return@update actual
            val favoritas = if (ruta in actual.favoritas) {
                actual.favoritas - ruta
            } else {
                actual.favoritas + ruta
            }
            actual.copy(favoritas = favoritas)
        }
    }
}

/**
 * Conecta el estado observable a [ListaRutas] respetando el ciclo de vida.
 *
 * @param modelo Fuente del estado y destino de las acciones de la pantalla.
 * @param modifier Ajustes de diseño aplicados al contenedor principal.
 */
@Composable
fun RutasObservable(modifier: Modifier = Modifier, modelo: RutasViewModel = viewModel()) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    ListaRutas(estado, modelo::alternarFavorita, modifier)
}

@Composable
private fun ListaRutas(
    estado: RutasUiState,
    onAlternarFavorita: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Rutas del barrio", style = MaterialTheme.typography.headlineSmall)
        Text("Favoritas: ${estado.favoritas.size}")
        estado.rutas.forEach { ruta ->
            Button(onClick = { onAlternarFavorita(ruta) }) {
                val accion = if (ruta in estado.favoritas) "Quitar de favoritas" else "Añadir a favoritas"
                Text("$accion · $ruta")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListaRutasPreview() {
    MaterialTheme {
        ListaRutas(RutasUiState(favoritas = setOf("Ruta del mercado")), onAlternarFavorita = {})
    }
}
