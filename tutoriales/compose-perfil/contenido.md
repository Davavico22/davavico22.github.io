# Perfil de usuario con foto en Jetpack Compose

Crea un perfil local para **Agenda de barrio**. La pantalla permite elegir una fotografía, editar el nombre visible e indicar una actividad favorita. Al guardar se conservan los datos para el siguiente arranque de la app. Prepara un proyecto **Empty Activity** con Material 3 y un dispositivo con Android 10 o superior para este ejemplo.

## Decide qué datos necesita la aplicación

| Dato | Para qué se utiliza | Condición |
| --- | --- | --- |
| Nombre visible | Identifica el perfil dentro de la app. | Obligatorio. |
| Actividad favorita | Personaliza los intereses de la persona. | Opcional. |
| Foto de perfil | Ayuda a identificar visualmente el perfil. | Opcional. |

El ejemplo guarda un único perfil en el dispositivo. Si tu aplicación ya tiene cuentas de Firebase Authentication, identifica cada perfil por el UID de esa cuenta al diseñar un almacenamiento multiusuario. Puedes empezar por la [guía de Firebase Authentication](../compose-firebase-auth/).

## Abre el selector de fotos

`rememberLauncherForActivityResult` registra un receptor para el resultado de `PickVisualMedia`. Lanza `ImageOnly` desde el botón **Elegir foto**. Android devuelve un URI para la imagen seleccionada. Si el usuario cancela, devuelve `null` y la selección anterior se mantiene.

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

## Integra el ejemplo y comprueba el perfil

1. Copia [PerfilLocal.kt](ejemplo/PerfilLocal.kt) junto a `MainActivity.kt` y cambia el `package`.
2. Dentro del tema de tu plantilla, llama a `PerfilLocal()`. En **Split** o **Design** puedes previsualizar los campos con datos ficticios.
3. Cancela el selector y comprueba que la selección se mantiene. Después elige una foto, introduce un nombre, guarda y vuelve a abrir la app. Deben recuperarse tanto la foto como los textos.
4. Quita la imagen, guarda y vuelve a abrir. Después intenta guardar con el nombre vacío para comprobar el mensaje del campo.

| Archivo | Cambio |
| --- | --- |
| [PerfilLocal.kt](ejemplo/PerfilLocal.kt) | Contiene el perfil, el selector, la miniatura y el guardado local. |
| `MainActivity.kt` | Muestra la pantalla dentro del tema. |
| `app/build.gradle.kts` o catálogo de versiones | Revisa la versión de AndroidX Activity y usa `minSdk` 29 para ejecutar este ejemplo tal como está. |
