# Google Maps con marcadores y notificaciones en Android

En **Agenda de barrio**, el mapa muestra dos puntos de una ruta. Puedes tocar un marcador y publicar un aviso del punto seleccionado en la bandeja de Android. La notificación es inmediata y se dispara desde un botón. El ejemplo utiliza coordenadas fijas, así que no solicita acceso a la ubicación del dispositivo.

## Prepara Google Maps para Android

1. Abre un proyecto **Empty Activity** con Compose y Gradle Kotlin DSL. Para Maps Compose 8.4.0 instala **Android SDK 37**, usa `compileSdk` 37 o posterior y una plantilla con Kotlin 2.4.10 o posterior. El ejemplo solicita explícitamente el permiso de avisos, así que configura `targetSdk` en 33 o posterior. Prueba en un dispositivo o en un emulador con una imagen de **Google Play**.
2. En un proyecto de Google Cloud con facturación habilitada, activa **Maps SDK for Android** y crea una clave para el ejercicio. Consulta las condiciones de tu proyecto antes de usarlo. [Configuración del SDK de Maps](https://developers.google.com/maps/documentation/android-sdk/cloud-setup).
3. En las restricciones de la clave, selecciona **Aplicaciones de Android** y registra el `applicationId` y la huella SHA‑1 del certificado con el que firmas la variante instalada. Para depuración, puedes ejecutar la tarea `signingReport` de Gradle y buscar el SHA‑1 de la variante `debug`.
4. Restringe además la clave al **Maps SDK for Android**. Los certificados de depuración de dos ordenadores pueden ser distintos. Si la clave funciona en un equipo y en otro aparece un mapa vacío, compara sus huellas. [Restricciones de claves de Google Maps](https://developers.google.com/maps/api-security-best-practices#restricting-api-keys).

## Declara las dependencias y la clave local

En el bloque `plugins` del `build.gradle.kts` de la raíz, añade el plugin. El repositorio de plugins debe incluir `google()`, que suele venir en la plantilla.

~~~kotlin
id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin") version "2.0.1" apply false
~~~

En el bloque `plugins` de `app/build.gradle.kts`, aplica el plugin.

~~~kotlin
id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
~~~

Añade la dependencia de Maps al bloque `dependencies`. Mantén también la dependencia de AndroidX Core de la plantilla para `NotificationCompat`, por ejemplo `implementation(libs.androidx.core.ktx)` si el catálogo declara ese alias.

~~~kotlin
implementation("com.google.maps.android:maps-compose:8.4.0")
~~~

En la raíz del proyecto Android, excluye `secrets.properties` en `.gitignore` antes de guardarlo. Añade `MAPS_API_KEY=TU_CLAVE` en ese archivo local. Sustituye el valor por tu clave en el equipo de desarrollo. Después configura el plugin en `app/build.gradle.kts`.

~~~kotlin
secrets {
    propertiesFileName = "secrets.properties"
}
~~~

Este archivo evita versionar la clave. Android la necesita dentro de la app instalada, por eso las restricciones por aplicación y API siguen siendo necesarias. [Configuración de la clave en Android](https://developers.google.com/maps/documentation/android-sdk/config) · [Biblioteca Maps Compose](https://developers.google.com/maps/documentation/android-sdk/maps-compose).

## Configura el manifiesto y el icono

Dentro de `<manifest>` y fuera de `<application>`, comprueba el permiso de red y declara el de notificaciones. Dentro de `<application>`, añade el metadato de Google Maps.

~~~xml
<!-- Dentro de <manifest>, fuera de <application> -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Dentro de <application> -->
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
~~~

Copia [ic_aviso_ruta.xml](ejemplo/ic_aviso_ruta.xml) en `app/src/main/res/drawable/`. `setSmallIcon` necesita este recurso para identificar el aviso en el sistema.

## Añade la cámara y selecciona marcadores

`rememberCameraPositionState` conserva la posición de cámara mientras interactúas con el mapa. El estado inicial centra el mapa en el primer punto. Crea un `Marker` por punto y usa `rememberUpdatedMarkerState` para su posición. El ejemplo da a cada punto un ID que sirve para mantener su identidad y recuperar la selección.

El `onClick` registra el punto como seleccionado. Devolver `false` conserva la acción habitual de Maps, que abre la ventana con el título. El texto bajo el mapa también informa de qué punto está seleccionado.

## Publica un aviso del punto seleccionado

1. En Android 13 o posterior, solicita `POST_NOTIFICATIONS` al pulsar **Mostrar aviso del punto**, si aún falta el permiso. Conserva el ID del punto que motivó la petición para usarlo cuando llegue el resultado.
2. Desde Android 8, las notificaciones necesitan un canal. Crea `puntos_ruta` antes de publicar y comprueba si el usuario ha bloqueado ese canal o los avisos de la aplicación.
3. Construye el aviso con `NotificationCompat.Builder`. El icono pequeño, el título y el punto elegido aparecen en la bandeja. Si se pulsa la notificación, un `PendingIntent` abre `MainActivity`.
4. Publica con `notify`. El ID constante hace que el siguiente aviso reemplace al anterior. Ante una denegación, la app informa en la propia pantalla y el mapa sigue disponible.

Un canal controla cómo se presenta un grupo de notificaciones. El ID del aviso identifica una notificación concreta. [Crear notificaciones en Android](https://developer.android.com/develop/ui/compose/notifications/create-notification) · [Permiso de notificaciones](https://developer.android.com/develop/ui/compose/notifications/notification-permission).

## Integra el ejemplo y comprueba ambos flujos

1. Copia [MapaConAvisos.kt](ejemplo/MapaConAvisos.kt) junto a `MainActivity.kt` y cambia el `package`. Mantén la actividad en ese paquete o importa la clase real usada por el `Intent`.
2. Dentro del tema en `setContent`, muestra `MapaConAvisos()`. Si el contenido vive en un `Scaffold`, pasa `Modifier.padding(innerPadding)`. Prueba la superficie de mapa en el emulador o en un dispositivo con acceso a red.
3. Toca cada marcador y observa el nombre que muestra la pantalla. Publica el aviso y comprueba su texto en la bandeja.
4. En Android 13 o posterior, prueba también a denegar el permiso. Debe aparecer un mensaje sin perder la selección. Cuando lo concedas en los ajustes de la app, repite el aviso.
5. Si el mapa está vacío, revisa el metadato de la clave, el SDK habilitado y las restricciones por paquete y SHA‑1. Si falta el aviso, revisa el permiso de Android y el estado del canal.

| Archivo | Cambio |
| --- | --- |
| `build.gradle.kts` y `app/build.gradle.kts` | Declaran el plugin y añaden Maps Compose. |
| `.gitignore` y `secrets.properties` | Excluyen y guardan la clave local. |
| `app/src/main/AndroidManifest.xml` | Configura la clave y los permisos. |
| [ic_aviso_ruta.xml](ejemplo/ic_aviso_ruta.xml) | Proporciona el icono pequeño que requiere Android. |
| [MapaConAvisos.kt](ejemplo/MapaConAvisos.kt) | Contiene el mapa, el selector de punto y las notificaciones. |
| `MainActivity.kt` | Muestra la pantalla y recibe la pulsación sobre el aviso. |
