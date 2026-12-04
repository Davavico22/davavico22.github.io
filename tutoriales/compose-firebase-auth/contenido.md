# Firebase Authentication con Jetpack Compose

Construye el acceso de un catálogo musical. Primero montarás las pantallas y la navegación. Después conectarás el registro y el inicio de sesión con correo y contraseña a Firebase.

> **Punto de partida.** Abre un proyecto **Empty Activity** con Kotlin, Compose y Kotlin DSL que ya puedas ejecutar. Para las versiones del ejemplo, usa una plantilla reciente con Kotlin 2.2 o posterior y API 24 como mínimo. Trabaja con un proyecto Firebase de prácticas y cuentas de prueba.

## Vídeo de referencia

Puedes seguir esta práctica junto al capítulo de Authentication del curso de Mobile Dev by AristiDevs. En el vídeo se configura Firebase antes de empezar con el acceso. Puedes consultar el código tal como quedó al terminar ese capítulo. [Ver Authentication desde 15:48](https://www.youtube.com/watch?v=LxABxtwhrDE&t=948s) · [Código del capítulo de Authentication](https://github.com/ArisGuimera/Curso-Firebase-Lite/tree/027da4b4aaaec2fc080f0f28543f9be4180f5a87).

## Registra la aplicación Android

1. Busca el `applicationId` en `app/build.gradle.kts`. Si tienes variantes con identificadores distintos, usa el de la variante que vas a ejecutar.
2. En la consola de Firebase, crea o abre tu proyecto de prácticas, registra una app de tipo **Android** y escribe ese identificador como nombre de paquete.
3. Descarga `google-services.json` y cópialo en `app/`, junto a `app/build.gradle.kts`. Usa el nombre exacto del archivo. Para correo y contraseña puedes dejar en blanco el SHA-1.

Si Gradle avisa de que el JSON no contiene un cliente para el paquete, compara el `applicationId` de la variante instalada con el registrado en Firebase. [Configurar Firebase en Android](https://firebase.google.com/docs/android/setup).

## Añade Firebase Authentication a Gradle

Incorpora estas entradas al catálogo `gradle/libs.versions.toml`, dentro de las secciones que ya existen. Si tu proyecto ya declara alguna biblioteca, reutiliza su alias con una versión compatible. El BoM selecciona la versión de `firebase-auth`. El plugin de Google Services y Navigation Compose tienen sus propias versiones. [Versiones de Firebase para Android](https://firebase.google.com/support/release-notes/android) · [Navigation Compose](https://developer.android.com/jetpack/androidx/releases/navigation#2.9.8).

```toml
[versions]
firebaseBom = "35.2.0"
googleServices = "4.6.0"
navigationCompose = "2.9.8"

[libraries]
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-auth = { module = "com.google.firebase:firebase-auth" }
navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigationCompose" }

[plugins]
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

En el bloque `plugins` del `build.gradle.kts` de la raíz, declara el plugin.

```kotlin
alias(libs.plugins.google.services) apply false
```

En el bloque `plugins` de `app/build.gradle.kts`, aplícalo.

```kotlin
alias(libs.plugins.google.services)
```

En `dependencies` de ese mismo archivo, añade las bibliotecas y sincroniza Gradle. `firebase-auth` proporciona las operaciones de autenticación.

```kotlin
implementation(platform(libs.firebase.bom))
implementation(libs.firebase.auth)
implementation(libs.navigation.compose)
```

Comprueba que el manifiesto combinado incluye el permiso de Internet. Si falta, decláralo en `app/src/main/AndroidManifest.xml`, dentro de `<manifest>` y fuera de `<application>`.

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Prepara la navegación y las pantallas

Copia estos dos archivos junto a `MainActivity.kt` y cambia la primera línea de ambos por el mismo `package` de tu actividad.

- [NavigationWrapper.kt](ejemplo/NavigationWrapper.kt) conecta la pantalla inicial con los formularios de registro e inicio de sesión.
- [PantallasAuth.kt](ejemplo/PantallasAuth.kt) contiene la interfaz. Cada formulario entrega el correo y la contraseña mediante un callback cuando pulsas su botón.

En `MainActivity.kt`, dentro de `setContent` y del tema de tu plantilla, deja el `Scaffold` y llama a `NavigationWrapper` desde su contenido.

```kotlin
Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
    NavigationWrapper(modifier = Modifier.fillMaxSize().padding(innerPadding))
}
```

Usa **Alt+Enter** para importar `Scaffold`, `Modifier`, `fillMaxSize` o `padding` si faltan. Ejecuta la app. Debes poder abrir ambos formularios y regresar al inicio. Por ahora los botones de los formularios llaman a funciones vacías.

<details>
<summary>Cómo funciona NavigationWrapper y qué cambia con Navigation 3</summary>

- `rememberNavController()` conserva el controlador que gestiona el historial de pantallas.
- `NavHost` dibuja el destino activo y recibe `"initial"` como destino inicial. Cada `composable(...)` asocia una ruta a una pantalla.
- `navigate("signUp")` abre el registro y `navigate("logIn")` abre el inicio de sesión. `popBackStack()` quita el formulario del historial y vuelve a la pantalla anterior.

El vídeo y este archivo usan **Navigation 2**, con la dependencia `androidx.navigation:navigation-compose`. **Navigation 3** también está pensado para Compose. Usa otra API. Tu aplicación mantiene la pila de destinos como estado y `NavDisplay` muestra lo que hay en ella. Si sigues esta práctica, conserva la dependencia de Navigation 2 para poder usar el archivo tal cual. [Navigation con Compose](https://developer.android.com/develop/ui/compose/navigation) · [Navigation 3](https://developer.android.com/guide/navigation/navigation-3).

</details>

<details>
<summary>Qué contiene el diseño de las pantallas</summary>

- **Inicio.** La adaptación conserva la composición del vídeo con un fondo oscuro degradado, un motivo musical, el botón de registro, las opciones sociales y el enlace de inicio de sesión. Usa colores y un símbolo propios. Google y Facebook aparecen como elementos visuales desactivados.
- **Registro e inicio de sesión.** Las dos rutas reutilizan `FormularioAuth` con un título y una acción distintos. El formulario incluye una flecha de regreso, campos de correo y contraseña y un botón principal. Usa teclado de correo, oculta la contraseña y activa el botón al completar ambos campos.
- **Estado de los botones.** El formulario recibe `cargando`, `mensaje` y `esError` para mostrar el resultado de la operación. Firebase se conectará mediante los callbacks `onRegistro` y `onAcceso` de `NavigationWrapper`.

</details>

## Habilita el acceso por correo y contraseña

En la consola de Firebase, abre **Authentication → Método de inicio de sesión**. Selecciona **Correo electrónico/contraseña**, activa ese método y guarda. La opción de enlace por correo puede quedar desactivada. [Autenticación con contraseña en Android](https://firebase.google.com/docs/auth/android/password-auth).

## Prepara la respuesta de los botones

Crea `CursoFirebaseApp.kt` en el mismo paquete que `MainActivity.kt`. Si tu plantilla tiene otro paquete, cambia la primera línea. Aquí obtienes una instancia de `FirebaseAuth` y preparas el estado que comparten los formularios.

```kotlin
package com.example.cursofirebase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CursoFirebaseApp(modifier: Modifier = Modifier) {
    val auth = remember { FirebaseAuth.getInstance() }
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }

    fun ejecutar(
        operacion: () -> Task<AuthResult>,
        confirmacion: String,
        fallo: String,
    ) {
        if (cargando) return
        cargando = true
        mensaje = null

        operacion().addOnCompleteListener { tarea ->
            cargando = false
            esError = !tarea.isSuccessful
            mensaje = if (tarea.isSuccessful) confirmacion else fallo
        }
    }

    NavigationWrapper(
        modifier = modifier,
        cargando = cargando,
        mensaje = mensaje,
        esError = esError,
        onCambiarPantalla = { mensaje = null },
    )
}
```

`addOnCompleteListener` avisa cuando Firebase termina. Mientras espera, el formulario muestra «Un momento…» y desactiva el envío. `isSuccessful` permite elegir el mensaje al recibir la respuesta. Al cambiar de pantalla se borra el mensaje anterior.

En `MainActivity.kt`, sustituye la llamada al interior del `Scaffold` por esta.

```kotlin
CursoFirebaseApp(modifier = Modifier.fillMaxSize().padding(innerPadding))
```

## Programa el registro

Dentro de la llamada a `NavigationWrapper` en `CursoFirebaseApp.kt`, añade este argumento. Cuando el usuario pulsa **Crear cuenta**, el formulario entrega su correo y contraseña a `onRegistro`. `createUserWithEmailAndPassword` crea la cuenta y Firebase inicia una sesión para esa cuenta al completar el registro.

```kotlin
onRegistro = { correo, clave ->
    ejecutar(
        operacion = { auth.createUserWithEmailAndPassword(correo, clave) },
        confirmacion = "Cuenta creada.",
        fallo = "No se pudo crear la cuenta. Revisa los datos.",
    )
},
```

Ejecuta la app, abre **Crear cuenta** y registra una cuenta de prueba. Comprueba el mensaje en pantalla y busca el correo en **Authentication → Usuarios**.

## Programa el inicio de sesión

En la misma llamada a `NavigationWrapper`, conserva `onRegistro` y añade `onAcceso`. El botón **Iniciar sesión** llama ahora a `signInWithEmailAndPassword` para comprobar los datos de una cuenta existente.

```kotlin
onAcceso = { correo, clave ->
    ejecutar(
        operacion = { auth.signInWithEmailAndPassword(correo, clave) },
        confirmacion = "Sesión iniciada.",
        fallo = "No se pudo iniciar sesión. Revisa el correo y la contraseña.",
    )
},
```

Vuelve a la pantalla inicial y abre **Iniciar sesión**. Usa el correo que registraste. Prueba primero una contraseña incorrecta y después la correcta. El resultado se muestra en el propio formulario.

## Archivos que debes modificar

| Archivo | Qué haces |
| --- | --- |
| `app/google-services.json` | Lo descargas de Firebase y lo colocas en el módulo `app`. |
| `gradle/libs.versions.toml`, `build.gradle.kts` y `app/build.gradle.kts` | Configuras el plugin de Google Services y las dependencias de Firebase y Navigation Compose. |
| `app/src/main/AndroidManifest.xml` | Añades el permiso de Internet si falta en el manifiesto combinado. |
| [NavigationWrapper.kt](ejemplo/NavigationWrapper.kt) y [PantallasAuth.kt](ejemplo/PantallasAuth.kt) | Copias la navegación y el diseño y ajustas el paquete. |
| `CursoFirebaseApp.kt` | Programas el registro y el inicio de sesión. |
| `MainActivity.kt` | Muestras `CursoFirebaseApp` desde el tema y el `Scaffold` de la plantilla. |
