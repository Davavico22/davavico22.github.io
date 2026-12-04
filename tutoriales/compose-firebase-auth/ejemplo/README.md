# Ejemplo de Firebase Authentication con Compose

Parte de un proyecto **Empty Activity** con Kotlin y Compose. La [guía](../) indica qué añadir a los archivos Gradle, dónde colocar `google-services.json` y cómo habilitar los dos proveedores en Firebase.

1. Copia [AuthUi.kt](AuthUi.kt) junto a `MainActivity.kt` y adapta su declaración `package`.
2. Conserva el tema de la plantilla y llama a `CursoFirebaseApp` dentro del `Scaffold`. Pásale `Modifier.fillMaxSize().padding(innerPadding)` para respetar el margen de la plantilla.
3. Ejecuta el proyecto y comprueba el registro, el inicio de sesión, el acceso anónimo y el cierre de sesión.
