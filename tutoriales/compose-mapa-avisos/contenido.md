# Google Maps con marcadores y notificaciones en Android

Vas a mostrar un mapa con dos puntos de una ruta de paseo. Puedes tocar un marcador y publicar un aviso del punto seleccionado en la bandeja de Android. La notificación es inmediata y se dispara desde un botón. El ejemplo utiliza coordenadas fijas, así que no solicita acceso a la ubicación del dispositivo.

> **Antes de empezar.** Google Maps exige un proyecto de Google Cloud con un método de pago vinculado. Si no puedes o no quieres usarlo, por ejemplo con alumnado menor de edad, sigue la [versión con OpenStreetMap](../compose-mapa-osm/): hace lo mismo sin cuenta, clave ni pago.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador. Usa Gradle Kotlin DSL, que es la opción predeterminada. El archivo del ejemplo no compilará hasta que completes la configuración de las secciones siguientes.
2. Copia [MapaConAvisos.kt](ejemplo/MapaConAvisos.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            MapaConAvisos(modifier = Modifier.padding(innerPadding))
        }
    }
}
~~~

El resto de la guía explica cada parte de `MapaConAvisos.kt`.

## Prepara Google Maps para Android

Esta parte se hace una sola vez, antes de escribir código. Tienes que preparar tres cosas: el proyecto de Android Studio, un proyecto de Google Cloud con una clave de Maps y la huella del certificado con el que se firma la app.

### Revisa el proyecto y el emulador

1. Abre `app/build.gradle.kts`. Dentro de `android { ... }` comprueba estos valores:
    - `compileSdk` debe ser 37 o posterior. Si es menor, abre **Tools > SDK Manager**, marca **Android SDK 37** en la pestaña **SDK Platforms**, pulsa **Apply** y cambia el número en el archivo.
    - En `defaultConfig`, `targetSdk` debe ser 33 o posterior, porque el ejemplo pide el permiso de notificaciones.
    - Anota el valor de `applicationId`, por ejemplo `com.example.miapp`. Lo necesitarás para restringir la clave.
2. Pulsa **Sync Now** en la barra amarilla que aparece al cambiar el archivo. Si Gradle avisa de que Maps Compose necesita una versión más reciente de Kotlin o de Android Studio, actualiza Android Studio antes de seguir.
3. Abre **Device Manager** y comprueba que tu emulador usa una imagen con **Google Play**: en la lista aparece el icono de la tienda junto al dispositivo. Si no lo tiene, crea uno nuevo con **+ > Create Virtual Device**, elige un modelo con el icono de Play Store y una imagen del sistema de API 33 o posterior. Sin Google Play, el mapa no se dibuja.

### Crea el proyecto de Google Cloud y activa Maps

1. Entra en [Google Cloud Console](https://console.cloud.google.com/) con tu cuenta de Google.
2. En el selector de proyectos de la barra superior, pulsa **Proyecto nuevo**, escribe un nombre como `practica-mapas` y pulsa **Crear**. Cuando termine, selecciónalo en ese mismo selector.
3. Abre el menú **☰ > Facturación** y vincula una cuenta de facturación al proyecto. Si no tienes ninguna, Google te pedirá crearla con una tarjeta. Maps SDK for Android no funciona en un proyecto sin facturación. Consulta los precios y las condiciones antes de usarlo: [Uso y facturación de Maps SDK for Android](https://developers.google.com/maps/documentation/android-sdk/usage-and-billing).
4. En el buscador de la consola, escribe `Maps SDK for Android`, abre el resultado y pulsa **Habilitar**. Si ya estaba activado, verás **Administrar**. La activación puede tardar unos minutos.

### Crea la clave de API

1. Abre **Google Maps Platform > Credenciales** (en inglés, **Keys & Credentials**) y comprueba que está seleccionado tu proyecto.
2. Pulsa **Crear credenciales > Clave de API**. Copia la clave que aparece y guárdala de momento en un lugar privado. Si la pierdes, podrás verla después con **Mostrar clave**.

### Obtén la huella SHA-1 de depuración

Cada ordenador tiene su propio certificado de depuración, que Android Studio crea la primera vez que ejecutas una app. Su huella SHA-1 identifica las apps que firmas en ese equipo.

1. En Android Studio, abre la pestaña **Terminal** de la parte inferior. Debe estar en la carpeta raíz del proyecto.
2. Ejecuta `.\gradlew signingReport` en Windows o `./gradlew signingReport` en macOS y Linux.
3. En el resultado, busca el bloque que empieza por `Variant: debug` y copia el valor de la línea `SHA1`. Tiene este aspecto: `BB:0D:AC:74:D3:21:E1:43:...`.

### Restringe la clave a tu app y a Maps

1. Vuelve a **Credenciales** y pulsa el nombre de la clave que has creado.
2. En **Restricciones de aplicaciones**, elige **Apps de Android**.
3. Pulsa **+ Agregar** (nombre del paquete y huella digital). En **Nombre del paquete**, pega el `applicationId` del paso anterior. En **Huella digital del certificado SHA-1**, pega la huella copiada.
4. En **Restricciones de API**, elige **Restringir clave** y marca solo **Maps SDK for Android** en la lista.
5. Pulsa **Guardar**. Los cambios en las restricciones pueden tardar unos minutos en aplicarse. [Restricciones de claves de Google Maps](https://developers.google.com/maps/api-security-best-practices#restricting-api-keys).

> **En clase.** Si todo el grupo usa la misma clave, cada ordenador tiene una huella distinta. Añade una entrada de paquete y huella por cada equipo, o que cada alumno cree su propia clave. Si el mapa sale vacío solo en un equipo, compara su huella con las registradas.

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

En la raíz del proyecto Android, excluye `secrets.properties` en `.gitignore` antes de guardarlo. Añade `MAPS_API_KEY=TU_CLAVE` en ese archivo local. Sustituye `TU_CLAVE` por la clave que copiaste en Google Cloud. Después configura el plugin en `app/build.gradle.kts`.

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

## Comprueba ambos flujos

1. Ejecuta la app en el emulador o en un dispositivo con acceso a red. `MapaConAvisos.kt` abre `MainActivity` al pulsar el aviso, así que debe estar en el mismo paquete que la actividad.
2. Toca cada marcador y observa el nombre que muestra la pantalla. Publica el aviso y comprueba su texto en la bandeja.
3. En Android 13 o posterior, prueba también a denegar el permiso. Debe aparecer un mensaje sin perder la selección. Cuando lo concedas en los ajustes de la app, repite el aviso.
4. Si el mapa está vacío, revisa el metadato de la clave, el SDK habilitado y las restricciones por paquete y SHA‑1. Si falta el aviso, revisa el permiso de Android y el estado del canal.

| Archivo | Cambio |
| --- | --- |
| `build.gradle.kts` y `app/build.gradle.kts` | Declaran el plugin y añaden Maps Compose. |
| `.gitignore` y `secrets.properties` | Excluyen y guardan la clave local. |
| `app/src/main/AndroidManifest.xml` | Configura la clave y los permisos. |
| [ic_aviso_ruta.xml](ejemplo/ic_aviso_ruta.xml) | Proporciona el icono pequeño que requiere Android. |
| [MapaConAvisos.kt](ejemplo/MapaConAvisos.kt) | Contiene el mapa, el selector de punto y las notificaciones. |
| `MainActivity.kt` | Muestra la pantalla y recibe la pulsación sobre el aviso. |
