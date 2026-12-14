# Estado observable y KDoc en Jetpack Compose

Vas a crear una lista de rutas de paseo que muestra cuántas has marcado como favoritas. Un `ViewModel` concentra los datos y las acciones. La interfaz observa los cambios con `StateFlow` y el código explica el contrato de las piezas públicas mediante KDoc.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador. El archivo del ejemplo no compilará hasta que añadas las dependencias de la sección siguiente.
2. Copia [RutasObservable.kt](ejemplo/RutasObservable.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            RutasObservable(modifier = Modifier.padding(innerPadding))
        }
    }
}
~~~

El resto de la guía explica cada parte de `RutasObservable.kt`.

## Añade el soporte de Lifecycle para Compose

Conserva la versión de Lifecycle de tu catálogo si es compatible con tu proyecto y añade los dos artefactos con esa misma versión. Este ejemplo usa la versión que muestra la documentación para la integración con Compose. Si la plantilla ya declara alguno, reutiliza su alias. [Estado en Compose](https://developer.android.com/develop/ui/compose/state) · [Versiones de Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle).

~~~kotlin
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
~~~

El primer artefacto aporta `viewModel()` para obtener un modelo del dueño de la pantalla. El segundo integra `collectAsStateWithLifecycle()`.

Lifecycle 2.11 requiere Android Gradle Plugin 9.2.0 o posterior. Si tu proyecto utiliza una versión anterior, conserva una serie de Lifecycle compatible con tu plantilla que ya incluya `collectAsStateWithLifecycle()`, como 2.10, y usa la misma versión en ambos artefactos. [Cambios de Lifecycle 2.11](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.11.0).

## Modela los datos de la interfaz

`RutasUiState` contiene la lista y un conjunto de favoritas. El contador se deriva con `favoritas.size`, así que siempre coincide con lo que muestra la lista. El `ViewModel` guarda un `MutableStateFlow` privado y expone la vista de solo lectura con `asStateFlow()`.

Al pulsar un botón, la UI envía la ruta a `alternarFavorita`. El modelo calcula un conjunto nuevo y emite un estado actualizado con `copy`. Evita modificar directamente una colección del estado anterior: la interfaz necesita una nueva instantánea para observar el cambio.

## Recoge el flujo siguiendo el ciclo de vida

~~~kotlin
val estado by modelo.estado.collectAsStateWithLifecycle()
ListaRutas(estado, modelo::alternarFavorita, modifier)
~~~

`collectAsStateWithLifecycle()` convierte el último valor en un estado que Compose puede leer. La recogida predeterminada se activa cuando el ciclo de vida llega a `STARTED` y se suspende si baja de ese estado. Los datos bajan a `ListaRutas` y las acciones regresan al modelo. Ese flujo en una dirección permite previsualizar la lista con datos de ejemplo. [Flujos y ciclo de vida](https://developer.android.com/topic/libraries/architecture/coroutines#lifecycle-aware) · [Arquitectura de Android](https://developer.android.com/topic/architecture/recommendations).

El `ViewModel` conserva la selección al girar el dispositivo. Para recuperarla tras cerrar la app y volver a abrirla, haría falta guardar el conjunto en un almacén persistente.

## Documenta lo que necesita saber quien usa el código

Escribe un bloque `/** ... */` justo encima de la declaración. La primera frase explica qué ofrece. Añade precondiciones, efectos o decisiones que no se deducen de su firma. Puedes usar Markdown y enlaces a símbolos con `[RutasUiState]`.

| Etiqueta | Cuándo usarla |
| --- | --- |
| `@param` | Explica un argumento, como el nombre de la ruta que recibe una acción. |
| `@property` | Describe el significado de una propiedad, por ejemplo si las favoritas representan solo la sesión. |
| `@return` | Aclara qué significa el valor devuelto cuando un resultado puede interpretarse de varias formas. |
| `@throws` | Documenta una excepción que el código que llama pueda manejar. |
| `@receiver` | Explica el objeto sobre el que actúa una función de extensión. |
| `@see` y `@sample` | Enlazan una declaración relacionada o incorporan un ejemplo de uso en la documentación generada. |

El ejemplo documenta por qué se ignora una ruta desconocida. Ese detalle ayuda más a quien llama a la función que repetir que `ruta` es un `String`. KDoc se puede leer en la documentación rápida del IDE. Dokka puede convertirlo en documentación navegable si el proyecto necesita publicarla. [Referencia de KDoc](https://kotlinlang.org/docs/kotlin-doc.html).

## Observa y comprueba

1. La vista previa incluida llama a `ListaRutas` con un estado de muestra.
2. Añade ambas rutas y quita una. La cifra de favoritas y el texto de cada botón deben actualizarse juntos.
3. Gira el dispositivo. La selección se mantiene. Abre la documentación rápida de `alternarFavorita` para revisar su contrato.

| Archivo | Cambio |
| --- | --- |
| `app/build.gradle.kts` o `gradle/libs.versions.toml` | Declara los artefactos de Lifecycle. |
| [RutasObservable.kt](ejemplo/RutasObservable.kt) | Contiene el estado, el modelo, la pantalla y su documentación. |
| `MainActivity.kt` | Muestra la pantalla dentro del tema. |
