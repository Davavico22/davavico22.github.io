package com.example.agendadebarrio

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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

private const val CANAL_ID = "puntos_ruta"
private const val AVISO_ID = 101

private data class PuntoRuta(val id: String, val nombre: String, val posicion: LatLng)

// Coordenadas de demostración en una misma zona para ver ambos marcadores al abrir el mapa.
private val puntos = listOf(
    PuntoRuta("encuentro", "Punto de encuentro", LatLng(37.7804, -3.7872)),
    PuntoRuta("descanso", "Parada de descanso", LatLng(37.7818, -3.7854)),
)

@Composable
fun MapaConAvisos(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(puntos.first().posicion, 15f)
    }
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

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mapa de la ruta", style = MaterialTheme.typography.headlineSmall)
        GoogleMap(
            modifier = Modifier.fillMaxWidth().weight(1f),
            cameraPositionState = camara,
        ) {
            puntos.forEach { punto ->
                key(punto.id) {
                    Marker(
                        state = rememberUpdatedMarkerState(position = punto.posicion),
                        title = punto.nombre,
                        onClick = {
                            seleccionadoId = punto.id
                            mensaje = ""
                            false // Permite que Maps abra su ventana de información.
                        },
                    )
                }
            }
        }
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
