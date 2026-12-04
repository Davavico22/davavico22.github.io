# Acerca de, snackbar y toast en Jetpack Compose

En **Agenda de barrio**, la pantalla de una ruta tiene un diálogo «Acerca de», confirma con un snackbar cuando añades la ruta a favoritos y muestra un código corto mediante un toast. Abre un proyecto **Empty Activity** con Material 3. La práctica usa el estado de la pantalla para recordar el favorito durante una recreación de la actividad.

## Elige el mensaje según la acción

| Componente | Cuándo usarlo | En este ejemplo |
| --- | --- | --- |
| `AlertDialog` | Cuando el usuario debe leer información o tomar una decisión antes de continuar. | Acerca de la aplicación. |
| `Snackbar` | Cuando una acción necesita confirmación breve o una opción como Deshacer. | Añadir una ruta a favoritos. |
| `Toast` | Para un aviso corto sin acciones que se cierra solo. | Mostrar el identificador de la práctica. |

Si el mensaje ofrece una acción, un snackbar permite situarla en la interfaz. Para pedir una decisión explícita, usa un diálogo con botones. [Diálogos de Compose](https://developer.android.com/develop/ui/compose/components/dialog) · [Snackbar](https://developer.android.com/develop/ui/compose/components/snackbar) · [Toast en Android](https://developer.android.com/guide/topics/ui/notifiers/toasts).

## Monta el diálogo Acerca de

Declara `acercaDeVisible` con `rememberSaveable`. Al pulsar **Acerca de**, ponlo a `true`. Muestra `AlertDialog` dentro de un `if`. Tanto el botón **Cerrar** como `onDismissRequest` ponen el estado a `false`. Este último se usa al pulsar Atrás o tocar fuera del diálogo con el comportamiento predeterminado.

## Confirma con un snackbar que permita deshacer

Conserva una sola instancia de `SnackbarHostState` con `remember`. Pásala a `SnackbarHost` dentro de `Scaffold`. Respeta el relleno que entrega `Scaffold` para que la pantalla y el aviso queden bien situados.

Al añadir la ruta, actualiza primero el estado `favorita`. Ejecuta `showSnackbar` dentro de `rememberCoroutineScope().launch` porque es una función suspendida. Su resultado llega cuando se pulsa la acción o se cierra el aviso.

~~~kotlin
if (resultado == SnackbarResult.ActionPerformed) {
    favorita = false
}
~~~

Con `SnackbarDuration.Long` el mensaje desaparece por sí solo. Si la persona toca **Deshacer**, la ruta vuelve a estar disponible para guardar. El estado se usa aquí para enseñar la interacción. Para conservarlo como dato de la aplicación, necesitarías escribirlo en un almacenamiento local.

## Muestra el toast desde el botón

Obtén el `Context` con `LocalContext.current`. Llama a `Toast.makeText(...).show()` cuando se pulse el botón **Mostrar código**. Como se ejecuta en `onClick`, recomponer la pantalla no repite el mensaje. En aplicaciones que apuntan a Android 12 o superior, Android limita los toasts de texto a dos líneas.

## Monta y comprueba la pantalla

1. Copia [MensajesRuta.kt](ejemplo/MensajesRuta.kt) junto a `MainActivity.kt` y cambia el `package` por el de tu app.
2. En `setContent`, dentro del tema de tu plantilla, llama a `MensajesRuta()`. La función ya incluye `Scaffold`.
3. Abre **Acerca de** y prueba **Cerrar**, Atrás y el toque fuera. Luego pulsa **Mostrar código** y comprueba el toast.
4. Añade la ruta a favoritos y pulsa **Deshacer**. Vuelve a añadirla y deja desaparecer el aviso. En esa segunda prueba, el favorito debe seguir activo.

| Archivo | Cambio |
| --- | --- |
| [MensajesRuta.kt](ejemplo/MensajesRuta.kt) | Contiene el diálogo, los mensajes, el estado y una vista previa. |
| `MainActivity.kt` | Muestra la pantalla dentro del tema. |
