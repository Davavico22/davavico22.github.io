package com.example.miapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import org.maplibre.spatialk.geojson.dsl.addFeature
import org.maplibre.spatialk.geojson.dsl.buildFeatureCollection

private const val CANAL_ID = "puntos_ruta"
private const val AVISO_ID = 101

// Estilo de mapa gratuito de OpenFreeMap, con datos de OpenStreetMap. No necesita cuenta ni clave.
private const val ESTILO_MAPA = "https://tiles.openfreemap.org/styles/liberty"

private data class PuntoRuta(val id: String, val nombre: String, val posicion: Position)

// Dos puntos de Aguadulce (Almería), cerca uno del otro para verlos ambos al abrir el mapa.
private val puntos = listOf(
    PuntoRuta("encuentro", "Paseo marítimo de Aguadulce", Position(longitude = -2.5660, latitude = 36.8150)),
    PuntoRuta("descanso", "Puerto deportivo de Aguadulce", Position(longitude = -2.5608, latitude = 36.8166)),
)

// Los puntos se pasan al mapa en formato GeoJSON. Cada uno guarda su ID en las propiedades.
private val puntosGeoJson = buildFeatureCollection<Point, JsonObject?> {
    puntos.forEach { punto ->
        addFeature(geometry = Point(punto.posicion)) {
            properties = buildJsonObject { put("id", punto.id) }
        }
    }
}

@Composable
fun MapaOsmConAvisos(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var seleccionadoId by rememberSaveable { mutableStateOf(puntos.first().id) }
    var pendienteId by rememberSaveable { mutableStateOf<String?>(null) }
    var mensaje by rememberSaveable { mutableStateOf("") }
    val seleccionado = puntos.firstOrNull { it.id == seleccionadoId } ?: puntos.first()

    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        // El callback utiliza el punto solicitado, aunque haya cambiado la selección.
        val pendiente = puntos.firstOrNull { it.id == pendienteId }
        pendienteId = null
        if (pendiente != null) {
            mensaje = if (concedido) {
                publicarAviso(context, pendiente.nombre)
            } else {
                "Notificaciones sin permiso. Puedes activarlas en los ajustes de la app."
            }
        }
    }

    val estadoMapa = rememberMapState(
        baseStyle = BaseStyle.Uri(ESTILO_MAPA),
        initialCameraPosition = CameraPosition(center = puntos.first().posicion, zoom = 15.0),
    ) {
        // Este bloque declara lo que se dibuja encima del mapa base.
        val fuente = rememberGeoJsonSource(GeoJsonData.Features(puntosGeoJson))
        CircleLayer(
            id = "puntos-ruta",
            source = fuente,
            radius = const(10.dp),
            color = const(Color(0xFF5343AA)),
            strokeColor = const(Color.White),
            strokeWidth = const(2.dp),
            hitPadding = 12.dp,
            onClick = { tocados ->
                val id = tocados.first().properties?.get("id")?.jsonPrimitive?.contentOrNull
                if (id != null) {
                    seleccionadoId = id
                    mensaje = ""
                }
                ClickResult.Consume
            },
        )
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mapa de la ruta", style = MaterialTheme.typography.headlineSmall)
        MaplibreMap(
            modifier = Modifier.fillMaxWidth().weight(1f),
            state = estadoMapa,
        )
        Text("Punto seleccionado: ${seleccionado.nombre}")
        Button(
            enabled = pendienteId == null,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    pendienteId = seleccionado.id
                    pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    mensaje = publicarAviso(context, seleccionado.nombre)
                }
            },
        ) {
            Text("Mostrar aviso del punto")
        }
        if (mensaje.isNotEmpty()) Text(mensaje)
    }
}
private fun publicarAviso(context: Context, nombre: String): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return "Notificaciones sin permiso."
    }

    val sistema = context.getSystemService(NotificationManager::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        sistema.createNotificationChannel(
            NotificationChannel(CANAL_ID, "Puntos de la ruta", NotificationManager.IMPORTANCE_DEFAULT),
        )
        if (sistema.getNotificationChannel(CANAL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
            return "El canal Puntos de la ruta está desactivado en los ajustes."
        }
    }

    val avisos = NotificationManagerCompat.from(context)
    if (!avisos.areNotificationsEnabled()) return "Las notificaciones de la app están desactivadas."

    val abrirApp = Intent(context, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    val abrirAviso = PendingIntent.getActivity(
        context,
        0,
        abrirApp,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val aviso = NotificationCompat.Builder(context, CANAL_ID)
        .setSmallIcon(R.drawable.ic_aviso_ruta)
        .setContentTitle("Punto de la ruta")
        .setContentText(nombre)
        .setContentIntent(abrirAviso)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    return try {
        avisos.notify(AVISO_ID, aviso)
        "Aviso enviado a la bandeja de notificaciones."
    } catch (_: SecurityException) {
        "Android ha bloqueado el aviso. Revisa los permisos de la app."
    }
}
