# Perfil de usuario con foto en Jetpack Compose

Vas a crear una pantalla de perfil que se guarda en el dispositivo. Permite elegir una fotografía, editar el nombre visible e indicar una actividad favorita. Al guardar, los datos se conservan para el siguiente arranque de la app.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador. Este ejemplo necesita Android 10 o superior: en `app/build.gradle.kts`, pon `minSdk = 29`, porque la plantilla usa un valor menor y `loadThumbnail` no existe antes de esa versión.
2. Copia [PerfilLocal.kt](ejemplo/PerfilLocal.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            PerfilLocal(modifier = Modifier.padding(innerPadding))
        }
    }
}
~~~

El resto de la guía explica cada parte de `PerfilLocal.kt`.

## Decide qué datos necesita la aplicación

| Dato | Para qué se utiliza | Condición |
| --- | --- | --- |
| Nombre visible | Identifica el perfil dentro de la app. | Obligatorio. |
| Actividad favorita | Personaliza los intereses de la persona. | Opcional. |
| Foto de perfil | Ayuda a identificar visualmente el perfil. | Opcional. |

El ejemplo guarda un único perfil en el dispositivo. Si tu app tiene cuentas de usuario, por ejemplo con Firebase Authentication, identifica cada perfil por el identificador de su cuenta.

## Abre el selector de fotos

`rememberLauncherForActivityResult` registra un receptor para el resultado de `PickVisualMedia`. Lanza `ImageOnly` desde el botón **Elegir foto**. Android devuelve un URI, una dirección que identifica la imagen elegida sin copiarla a tu app. Si el usuario cancela, devuelve `null` y la selección anterior se mantiene.

~~~kotlin
seleccionarFoto.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
)
~~~

El selector concede acceso al archivo elegido. Para este flujo no necesitas permisos generales de lectura de la galería. Usar `PickVisualMedia` requiere AndroidX Activity 1.7.0 o posterior. Si tu plantilla incluye `activity-compose` con una versión compatible, reutilízala. La API mínima del ejemplo es 29 por `ContentResolver.loadThumbnail`. [Selector de fotos de Android](https://developer.android.com/training/data-storage/shared/photo-picker) · [Referencia de loadThumbnail](https://developer.android.com/reference/android/content/ContentResolver#loadThumbnail(android.net.Uri,android.util.Size,android.os.CancellationSignal)).

## Muestra una miniatura

El URI es una referencia al documento. `produceState` inicia la lectura cuando cambia la referencia. El ejemplo solicita una miniatura de 256 × 256 con `loadThumbnail` fuera del hilo de UI y pasa el resultado a `Image`. `ContentScale.Crop` y el recorte circular dan forma al avatar.

Si la foto ya no está disponible o se revoca el acceso, aparece «Sin foto». Así puedes elegir otra sin impedir que la pantalla abra.

## Guarda el perfil y conserva el permiso

1. Valida el nombre al pulsar **Guardar perfil**. La actividad favorita puede quedar vacía.
2. Si hay una foto, solicita permiso persistente con `takePersistableUriPermission` antes de guardar su URI. Si Android lo rechaza, muestra el aviso y permite guardar sin foto.
3. Guarda los textos y el URI en `SharedPreferences`. Cuando se sustituye o elimina una foto, el ejemplo libera el permiso anterior. Si otra parte de tu app también utiliza ese URI, coordina la liberación con ella.

Guardar el URI conserva la referencia mientras la imagen siga disponible y la app mantenga su permiso. El fichero de preferencias contiene el URI, no la imagen. Consulta también [ajustes con SharedPreferences](../compose-ajustes/).

## Comprueba el perfil

1. En **Split** o **Design** puedes previsualizar los campos con datos ficticios.
2. Cancela el selector y comprueba que la selección se mantiene. Después elige una foto, introduce un nombre, guarda y vuelve a abrir la app. Deben recuperarse tanto la foto como los textos.
3. Quita la imagen, guarda y vuelve a abrir. Después intenta guardar con el nombre vacío para comprobar el mensaje del campo.

| Archivo | Cambio |
| --- | --- |
| [PerfilLocal.kt](ejemplo/PerfilLocal.kt) | Contiene el perfil, el selector, la miniatura y el guardado local. |
| `MainActivity.kt` | Muestra la pantalla dentro del tema. |
| `app/build.gradle.kts` o catálogo de versiones | Revisa la versión de AndroidX Activity y usa `minSdk` 29 para ejecutar este ejemplo tal como está. |
