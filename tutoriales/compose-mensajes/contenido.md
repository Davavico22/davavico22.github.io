# Acerca de, snackbar y toast en Jetpack Compose

Vas a crear la pantalla de una ruta de paseo con tres tipos de mensaje: un diálogo «Acerca de», un snackbar que confirma cuando añades la ruta a favoritos y un toast que muestra un código corto. La pantalla recuerda el favorito aunque se recree la actividad, por ejemplo al girar el dispositivo.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador. `MensajesRuta` ya incluye su propio `Scaffold`, así que no hace falta el de la plantilla.
2. Copia [MensajesRuta.kt](ejemplo/MensajesRuta.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        MensajesRuta()
    }
}
~~~

El resto de la guía explica cada parte de `MensajesRuta.kt`.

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

## Muestra el toast desde el diálogo

El diálogo **Acerca de** tiene un segundo botón, **Mostrar código**, que cierra el diálogo y muestra el toast. Obtén el `Context` con `LocalContext.current`. Llama a `Toast.makeText(...).show()` cuando se pulse ese botón. Como se ejecuta en `onClick`, recomponer la pantalla no repite el mensaje. En aplicaciones que apuntan a Android 12 o superior, Android limita los toasts de texto a dos líneas.

## Comprueba la pantalla

1. Abre **Acerca de** y prueba **Cerrar**, Atrás y el toque fuera. Vuelve a abrirlo y pulsa **Mostrar código** para ver el toast.
2. Añade la ruta a favoritos y pulsa **Deshacer**. Vuelve a añadirla y deja desaparecer el aviso. En esa segunda prueba, el favorito debe seguir activo.

| Archivo | Cambio |
| --- | --- |
| [MensajesRuta.kt](ejemplo/MensajesRuta.kt) | Contiene el diálogo, los mensajes, el estado y una vista previa. |
| `MainActivity.kt` | Muestra la pantalla dentro del tema. |
