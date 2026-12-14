# OpenStreetMap con puntos y notificaciones en Android

Vas a mostrar un mapa de OpenStreetMap centrado en Aguadulce (Almería) con dos puntos de una ruta de paseo. Puedes tocar un punto y publicar un aviso con su nombre en la bandeja de Android. La notificación es inmediata y se dispara desde un botón. El mapa usa [MapLibre Compose](https://maplibre.org/maplibre-compose/) y los mapas gratuitos de [OpenFreeMap](https://openfreemap.org/), así que no hace falta crear ninguna cuenta, clave de API ni método de pago. El ejemplo utiliza coordenadas fijas y no pide acceso a la ubicación del dispositivo.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador. El archivo del ejemplo no compilará hasta que completes la configuración de las secciones siguientes.
2. Copia [MapaOsmConAvisos.kt](ejemplo/MapaOsmConAvisos.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            MapaOsmConAvisos(modifier = Modifier.padding(innerPadding))
        }
    }
}
~~~

El resto de la guía explica cada parte de `MapaOsmConAvisos.kt`.

## Qué piezas forman el mapa

| Pieza | Qué hace |
| --- | --- |
| OpenStreetMap | Proyecto colaborativo que reúne los datos del mapa: calles, edificios, parques. |
| OpenFreeMap | Servicio gratuito que entrega esos datos listos para dibujar, con un estilo visual llamado *Liberty*. |
| MapLibre Compose | Biblioteca de código abierto que dibuja el mapa en una pantalla de Compose. |

OpenFreeMap exige que el mapa muestre la atribución de OpenStreetMap y OpenMapTiles. MapLibre la añade sola: es el botón de información de una esquina del mapa. No lo ocultes.

## Revisa el proyecto y el emulador

1. Abre `app/build.gradle.kts`. MapLibre Compose necesita compilar con Android SDK 37.2 o posterior. Sustituye la línea `compileSdk = ...` dentro de `android { ... }` por este bloque:

    ~~~kotlin
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    ~~~

2. Abre **Tools > SDK Manager**. En la pestaña **SDK Platforms**, activa **Show Package Details** e instala la plataforma de Android 37 con la versión 37.2 o posterior. Pulsa **Apply**.
3. En `defaultConfig`, comprueba que `minSdk` es 24 o más y que `targetSdk` es 33 o más, porque el ejemplo pide el permiso de notificaciones.
4. Pulsa **Sync Now**. Si Gradle no reconoce el bloque `compileSdk` o pide una versión más reciente del plugin de Android, actualiza Android Studio antes de seguir.
5. En **Device Manager**, usa un emulador con una imagen de 64 bits (`x86_64` o `arm64`). Es la opción predeterminada en los emuladores actuales. MapLibre no incluye soporte para imágenes `x86` de 32 bits, y en ellas el mapa no se dibuja. No hace falta que la imagen tenga Google Play.

## Añade la dependencia

En el bloque `dependencies` de `app/build.gradle.kts`, añade la biblioteca y el motor de dibujo para Android. Mantén también la dependencia de AndroidX Core de la plantilla para `NotificationCompat`, por ejemplo `implementation(libs.androidx.core.ktx)` si el catálogo declara ese alias.

~~~kotlin
implementation("org.maplibre.compose:maplibre-compose:0.21.0")
runtimeOnly("org.maplibre.compose:maplibre-compose-runtime-opengl-android:0.21.0")
~~~

La primera línea aporta las funciones de Compose, como `MaplibreMap`. La segunda incluye el motor nativo que dibuja el mapa con OpenGL ES, que funciona en casi todos los móviles y emuladores. La documentación también ofrece un motor con Vulkan (`maplibre-compose-runtime-vulkan-android`), pero en equipos o emuladores sin un driver de Vulkan adecuado el mapa se queda en negro. Incluye solo uno de los dos motores y usa siempre la misma versión en las dos líneas. [Configuración de MapLibre Compose](https://maplibre.org/maplibre-compose/getting-started/) · [Plataformas compatibles](https://maplibre.org/maplibre-compose/platform-setup/).

MapLibre Compose todavía no ha publicado la versión 1.0, así que sus funciones pueden cambiar entre versiones. Si actualizas la biblioteca, revisa sus notas de versión antes de clase.

## Configura el manifiesto y el icono

Dentro de `<manifest>` y fuera de `<application>`, declara el permiso de red, que necesita el mapa para descargar sus datos, y el de notificaciones.

~~~xml
<!-- Dentro de <manifest>, fuera de <application> -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
~~~

Copia [ic_aviso_ruta.xml](ejemplo/ic_aviso_ruta.xml) en `app/src/main/res/drawable/`. `setSmallIcon` necesita este recurso para identificar el aviso en el sistema.

## Crea el mapa y su cámara

`rememberMapState` guarda el estado del mapa: el estilo que se dibuja y la posición inicial de la cámara. El estilo es una dirección de OpenFreeMap. La cámara se centra en el primer punto con un nivel de zoom 15, que muestra unas pocas calles.

~~~kotlin
val estadoMapa = rememberMapState(
    baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
    initialCameraPosition = CameraPosition(center = puntos.first().posicion, zoom = 15.0),
) {
    // Aquí se declaran los puntos que se dibujan encima del mapa.
}

MaplibreMap(
    modifier = Modifier.fillMaxWidth().weight(1f),
    state = estadoMapa,
)
~~~

`Position` recibe primero la longitud y después la latitud, al revés que en muchas webs de mapas. Escribe los nombres de los parámetros, `longitude =` y `latitude =`, para no confundirlos. En la vista previa de Android Studio el mapa aparece como un rectángulo gris: ejecútalo en el emulador para verlo.

## Dibuja los puntos y detecta cuál se toca

MapLibre no usa marcadores sueltos como Google Maps. Los puntos se describen en formato GeoJSON, un estándar para datos geográficos, y una **capa** decide cómo se dibujan.

1. `buildFeatureCollection` crea la colección de puntos. Cada punto guarda su ID en sus propiedades para saber cuál se ha tocado.
2. `rememberGeoJsonSource` convierte esa colección en una fuente de datos del mapa.
3. `CircleLayer` dibuja un círculo por punto, con su color, tamaño y borde.

~~~kotlin
CircleLayer(
    id = "puntos-ruta",
    source = fuente,
    radius = const(10.dp),
    color = const(Color(0xFF5343AA)),
    hitPadding = 12.dp,
    onClick = { tocados ->
        val id = tocados.first().properties?.get("id")?.jsonPrimitive?.contentOrNull
        if (id != null) seleccionadoId = id
        ClickResult.Consume
    },
)
~~~

`const(...)` envuelve un valor fijo: la capa también acepta expresiones que cambian según el punto o el zoom. `hitPadding` amplía la zona que cuenta como toque, porque un círculo pequeño es difícil de acertar con el dedo. `onClick` recibe los puntos tocados y devuelve `ClickResult.Consume` para indicar que el toque ya se ha atendido. El texto bajo el mapa muestra el punto seleccionado. [Capas y fuentes de datos](https://maplibre.org/maplibre-compose/layers/) · [Interacción con el mapa](https://maplibre.org/maplibre-compose/interaction/).

## Publica un aviso del punto seleccionado

1. En Android 13 o posterior, solicita `POST_NOTIFICATIONS` al pulsar **Mostrar aviso del punto**, si aún falta el permiso. Conserva el ID del punto que motivó la petición para usarlo cuando llegue el resultado.
2. Desde Android 8, las notificaciones necesitan un canal. Crea `puntos_ruta` antes de publicar y comprueba si el usuario ha bloqueado ese canal o los avisos de la aplicación.
3. Construye el aviso con `NotificationCompat.Builder`. El icono pequeño, el título y el punto elegido aparecen en la bandeja. Si se pulsa la notificación, un `PendingIntent` abre `MainActivity`.
4. Publica con `notify`. El ID constante hace que el siguiente aviso reemplace al anterior. Ante una denegación, la app informa en la propia pantalla y el mapa sigue disponible.

Un canal controla cómo se presenta un grupo de notificaciones. El ID del aviso identifica una notificación concreta. [Crear notificaciones en Android](https://developer.android.com/develop/ui/compose/notifications/create-notification) · [Permiso de notificaciones](https://developer.android.com/develop/ui/compose/notifications/notification-permission).

## Comprueba ambos flujos

1. Ejecuta la app en el emulador o en un dispositivo con acceso a red. `MapaOsmConAvisos.kt` abre `MainActivity` al pulsar el aviso, así que debe estar en el mismo paquete que la actividad.
2. Toca cada círculo y observa el nombre que muestra la pantalla. Publica el aviso y comprueba su texto en la bandeja.
3. En Android 13 o posterior, prueba también a denegar el permiso. Debe aparecer un mensaje sin perder la selección. Cuando lo concedas en los ajustes de la app, repite el aviso.
4. Si el mapa está en blanco o en negro, comprueba que usas el motor `opengl`, que el permiso `INTERNET` está fuera de `<application>`, que el emulador tiene conexión y que su imagen es de 64 bits. Después de cambiar el motor, desinstala la app y vuelve a ejecutarla. Si falta el aviso, revisa el permiso de Android y el estado del canal.

| Archivo | Cambio |
| --- | --- |
| `app/build.gradle.kts` | Sube `compileSdk` a 37.2 y añade MapLibre Compose. |
| `app/src/main/AndroidManifest.xml` | Declara los permisos de red y de notificaciones. |
| [ic_aviso_ruta.xml](ejemplo/ic_aviso_ruta.xml) | Proporciona el icono pequeño que requiere Android. |
| [MapaOsmConAvisos.kt](ejemplo/MapaOsmConAvisos.kt) | Contiene el mapa, los puntos y las notificaciones. |
| `MainActivity.kt` | Muestra la pantalla y recibe la pulsación sobre el aviso. |
