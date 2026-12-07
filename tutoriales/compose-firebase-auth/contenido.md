# Firebase Authentication con Jetpack Compose

Construye el acceso de un catálogo musical. Primero montarás las pantallas y la navegación. Después conectarás el inicio de sesión y el registro con correo y contraseña a Firebase y comprobarás cómo se recupera la sesión al reabrir la app.

> **Nivel intermedio.** Antes de empezar, conviene saber crear composables, manejar el estado de un formulario y pasar acciones mediante lambdas. La práctica combina esos conocimientos con navegación, el ciclo de vida de la actividad y las respuestas asíncronas de Firebase. [Fundamentos de Compose](https://developer.android.com/codelabs/jetpack-compose-basics) · [Navegación en Compose](https://developer.android.com/codelabs/basic-android-kotlin-compose-navigation).
>
> **Punto de partida.** Abre un proyecto **Empty Activity** con Kotlin, Compose y Kotlin DSL que ya puedas ejecutar. Para las versiones del ejemplo, usa una plantilla reciente con Kotlin 2.2 o posterior y API 24 como mínimo. Trabaja con un proyecto Firebase de prácticas y cuentas de prueba.

## Vídeo de referencia

Puedes seguir esta práctica junto al capítulo de Authentication del curso de Mobile Dev by AristiDevs. En el vídeo se configura Firebase antes de empezar con el acceso. Puedes consultar el código tal como quedó al terminar ese capítulo. [Ver Authentication desde 15:48](https://www.youtube.com/watch?v=LxABxtwhrDE&t=948s) · [Código del capítulo de Authentication](https://github.com/ArisGuimera/Curso-Firebase-Lite/tree/027da4b4aaaec2fc080f0f28543f9be4180f5a87).

| Minuto aproximado del vídeo | Qué se muestra |
| --- | --- |
| 16:03 | Referencia visual y proyecto de partida en Android Studio. |
| 18:18 | Dependencias de Authentication y Navigation Compose. |
| 23:48 | Creación del `NavHost` en `NavigationWrapper.kt`. |
| 26:18–40:48 | Pantalla de bienvenida y opciones de acceso. |
| 45:48 | Activación de Authentication en Firebase Console. |
| 48:08 | Inicialización de Auth y consulta de `currentUser`. |
| 52:28 | Campos de correo y contraseña del inicio de sesión. |
| 56:28 | Llamada a `signInWithEmailAndPassword`. |
| 1:00:48–1:03:37 | Registro con `createUserWithEmailAndPassword` y comprobaciones en Logcat. |

## Registra la aplicación Android

En **Device Manager**, abre un emulador y ejecuta la pantalla de plantilla con **Run**. Si la app ya está conectada a Firebase, comprueba que existe `app/google-services.json` y que su `project_id` corresponde al proyecto abierto en la consola. Luego revisa las dependencias del apartado siguiente.

1. Busca el `applicationId` en `defaultConfig` de `app/build.gradle.kts`. Si tienes variantes con identificadores distintos, usa el de la variante que vas a ejecutar.
2. En la consola de Firebase, crea o abre tu proyecto de prácticas. Analytics es opcional para este ejercicio. Registra una app de tipo **Android** y escribe ese identificador como nombre de paquete.
3. Descarga `google-services.json` y cópialo en `app/`, junto a `app/build.gradle.kts`. Usa el nombre exacto del archivo. Quita el sufijo `(1)` si el navegador descargó una copia con ese nombre. Para correo y contraseña puedes dejar en blanco el SHA-1.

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

En el vídeo aparece `firebase-auth-ktx`. Desde el BoM 34.0.0, los módulos KTX separados quedaron fuera del BoM. El módulo principal `firebase-auth` ya incluye la extensión de Kotlin `Firebase.auth`. Si Android Studio marca `libs.navigation.compose`, revisa el alias del TOML. Si marca `firebase-auth`, comprueba que importaste el BoM con `platform(...)`. [Migración de los módulos KTX de Firebase](https://firebase.google.com/docs/android/kotlin-migration).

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
- **Registro e inicio de sesión.** Las dos rutas reutilizan `FormularioAuth` con un título y una acción distintos. El formulario incluye una flecha de regreso, campos de correo y contraseña y un botón principal. Usa teclado de correo, oculta la contraseña y activa el botón al completar ambos campos. `rememberSaveable` permite recuperar el correo al recrear la actividad. La contraseña se mantiene en memoria de la composición.
- **Estado de los botones.** El formulario recibe `cargando`, `mensaje` y `esError` para mostrar el resultado de la operación. Firebase se conectará mediante los callbacks `onRegistro` y `onAcceso` de `NavigationWrapper`.
- **Espaciado.** Los `Spacer` de altura fija separan el símbolo, el título y los botones. En los formularios, cada etiqueta queda cerca de su campo y hay más espacio entre los campos y el botón principal. Las pantallas conservan el desplazamiento vertical para ventanas pequeñas.

Para ver **Inicio**, **Registro**, **Inicio de sesión** y **Sesión iniciada**, abre `PantallasAuth.kt` en Android Studio y selecciona **Split** o **Design**. Cada función con `@Preview` llama al mismo composable que usa la app con acciones vacías. Puedes revisar el diseño antes de conectar Firebase. La plantilla **Empty Activity** suele incluir `ui-tooling-preview` en las dependencias del módulo y `ui-tooling` para depuración. [Vistas previas de Compose](https://developer.android.com/develop/ui/compose/tooling/previews).

Si tu proyecto ya usa el BoM de Compose pero le faltan esas bibliotecas, añade estas líneas al bloque `dependencies` de `app/build.gradle.kts` y sincroniza Gradle.

```kotlin
implementation("androidx.compose.ui:ui-tooling-preview")
debugImplementation("androidx.compose.ui:ui-tooling")
```

</details>

## Habilita el acceso por correo y contraseña

En Firebase Console, abre **Authentication** y pulsa **Comenzar** si es tu primera vez. En **Método de acceso** o **Método de inicio de sesión**, habilita **Correo electrónico/contraseña** y guarda. La opción de enlace por correo puede quedar desactivada. La pestaña **Usuarios** te permitirá comprobar el alta al terminar. [Autenticación con contraseña en Android](https://firebase.google.com/docs/auth/android/password-auth).

## Inicializa FirebaseAuth en MainActivity

Añade estos imports a `MainActivity.kt`.

```kotlin
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
```

Declara la propiedad dentro de la clase `MainActivity`, antes de `onCreate()`.

```kotlin
private lateinit var auth: FirebaseAuth
```

Dentro de `onCreate()`, asigna `auth` después de `super.onCreate(savedInstanceState)` y antes de `setContent`. Conserva el tema y la configuración de ventana de tu plantilla.

```kotlin
auth = Firebase.auth
```

`lateinit` permite declarar una propiedad no nula y asignarla más tarde. Aquí puedes usarla en varios métodos de la actividad. Si intentas leerla antes de asignarla, Kotlin lanza `UninitializedPropertyAccessException`. `Firebase.auth` y `FirebaseAuth.getInstance()` obtienen la misma instancia para la aplicación Firebase predeterminada. La actividad la crea una vez y se la pasa a Compose como parámetro, así que no hace falta guardarla con `remember` dentro de los composables. [Primeros pasos con Firebase Authentication](https://firebase.google.com/docs/auth/android/start/) · [Referencia de Firebase Auth para Kotlin](https://firebase.google.com/docs/reference/kotlin/com/google/firebase/auth/package-summary).

Añade este método en la misma clase. `onStart()` se llama cuando la actividad pasa a estar visible, también al regresar desde el fondo. Aquí lee `currentUser` y escribe un mensaje en Logcat. El SDK de Firebase conserva la sesión entre aperturas. Más adelante conectaremos el estado de sesión a la pantalla. [Gestionar usuarios de Firebase](https://firebase.google.com/docs/auth/android/manage-users).

```kotlin
override fun onStart() {
    super.onStart()
    val mensaje = if (auth.currentUser != null) {
        "Sesión disponible al iniciar la actividad"
    } else {
        "Sin sesión disponible al iniciar la actividad"
    }
    Log.d("FirebaseAuthPractica", mensaje)
}
```

## Prepara la respuesta de los botones

Crea `CursoFirebaseApp.kt` junto a `MainActivity.kt`. Usa el mismo `package` en ambos archivos. Esta función recibe la instancia de Firebase y prepara el estado que comparten los formularios.

```kotlin
package com.example.cursofirebase

import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

private const val TAG = "FirebaseAuthPractica"

@Composable
fun CursoFirebaseApp(auth: FirebaseAuth, modifier: Modifier = Modifier) {
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }

    fun ejecutar(
        correo: String,
        accion: String,
        operacion: () -> Task<AuthResult>,
    ) {
        if (cargando) return
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            esError = true
            mensaje = "Escribe un correo electrónico válido."
            return
        }

        cargando = true
        mensaje = null
        operacion().addOnCompleteListener { tarea ->
            cargando = false
            esError = !tarea.isSuccessful
            mensaje = if (tarea.isSuccessful) null else "No se pudo completar la operación. Revisa los datos."

            // Logcat recibe el nombre de la operación y el código, nunca las credenciales.
            if (tarea.isSuccessful) {
                Log.i(TAG, "$accion OK")
            } else {
                val codigo = (tarea.exception as? FirebaseAuthException)?.errorCode
                Log.w(TAG, "$accion KO (${codigo ?: "sin código"})")
            }
        }
    }

    NavigationWrapper(
        modifier = modifier,
        cargando = cargando,
        mensaje = mensaje,
        esError = esError,
        onCambiarPantalla = { mensaje = null },
        onEditar = { mensaje = null },
    )
}
```

`ejecutar` es una función local: está declarada dentro de `CursoFirebaseApp` y por eso puede leer y cambiar `cargando`, `mensaje` y `esError`. Recibe como último parámetro la operación de Firebase que debe lanzar, de modo que el registro y el inicio de sesión comparten la misma lógica. Valida el formato del correo antes de llamar a Firebase. El formulario ya recorta los espacios del correo y entrega la contraseña tal como se escribió. Mientras espera, el botón indica «Un momento…» y se desactiva. `addOnCompleteListener` recibe el resultado y `isSuccessful` permite distinguir entre éxito y fallo. En Logcat se registran el nombre de la operación y el código de error, sin escribir las credenciales.

En el `Scaffold` de `MainActivity.kt`, sustituye la llamada directa a `NavigationWrapper` por esta.

```kotlin
CursoFirebaseApp(auth = auth, modifier = Modifier.fillMaxSize().padding(innerPadding))
```

## Programa el inicio de sesión

Añade este argumento dentro de la llamada a `NavigationWrapper` en `CursoFirebaseApp.kt`. El botón **Iniciar sesión** entrega los valores del formulario y `signInWithEmailAndPassword` autentica una cuenta existente. Para probarlo en este punto, puedes usar una cuenta de prueba de **Authentication → Usuarios**.

```kotlin
onAcceso = { correo, clave ->
    ejecutar(correo, "Inicio de sesión") {
        auth.signInWithEmailAndPassword(correo, clave)
    }
},
```

## Programa el registro

En la misma llamada, añade `onRegistro`. `createUserWithEmailAndPassword` crea la cuenta y deja al usuario autenticado al completarse con éxito. Firebase aplica la política de contraseñas que tenga configurada tu proyecto.

```kotlin
onRegistro = { correo, clave ->
    ejecutar(correo, "Registro") {
        auth.createUserWithEmailAndPassword(correo, clave)
    }
},
```

## Observa la sesión y permite cerrarla

Con los dos botones conectados, la UI puede seguir el usuario actual. Añade el import de `androidx.compose.runtime.DisposableEffect` en `CursoFirebaseApp.kt` y coloca este bloque junto al estado del formulario, antes de `ejecutar`.

```kotlin
var usuario by remember(auth) { mutableStateOf(auth.currentUser) }
DisposableEffect(auth) {
    val listener = FirebaseAuth.AuthStateListener { usuario = it.currentUser }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
}
```

`onStart()` registra una lectura puntual. `AuthStateListener` recibe la sesión actual al registrarse y los cambios posteriores, aunque la actividad siga visible. Actualiza el estado de Compose al entrar o salir. `onDispose` retira el listener cuando `CursoFirebaseApp` sale de la composición. [Referencia de AuthStateListener](https://firebase.google.com/docs/reference/android/com/google/firebase/auth/FirebaseAuth.AuthStateListener).

Al final de `CursoFirebaseApp`, muestra la pantalla correspondiente a ese estado. Mueve la llamada a `NavigationWrapper` que ya tienes a la rama `else` con todos sus argumentos. El botón **Cerrar sesión** llama a `auth.signOut()`. Al quedar `usuario` en `null`, la navegación vuelve a montarse en la bienvenida. La cuenta sigue disponible en Firebase.

```kotlin
val cuenta = usuario
if (cuenta != null) {
    PantallaSesionAuth(
        correo = cuenta.email.orEmpty(),
        onCerrarSesion = { auth.signOut() },
        modifier = modifier,
    )
} else {
    // Coloca aquí tu llamada a NavigationWrapper con los callbacks de ambos formularios.
}
```

Puedes consultar los dos archivos finales con los imports completos. En `MainActivity.kt`, sustituye el `MaterialTheme` del ejemplo por el tema de tu plantilla si quieres conservarlo.

- [MainActivity.kt final](ejemplo/MainActivity.kt)
- [CursoFirebaseApp.kt final](ejemplo/CursoFirebaseApp.kt)

## Comprueba el registro, el acceso y la sesión

1. En Android Studio, abre **Logcat**, selecciona el emulador y filtra con `tag:FirebaseAuthPractica`.
2. Abre ambos formularios y vuelve atrás. Verifica que cada botón lleva a su ruta.
3. En **Crear cuenta**, registra un correo de prueba. Debes ver **Sesión iniciada**, encontrar `Registro OK` en Logcat y ver el correo en **Authentication → Usuarios** al actualizar la lista.
4. Cierra completamente la app y vuelve a abrirla. Debes ver **Sesión iniciada** y encontrar `Sesión disponible al iniciar la actividad` en Logcat.
5. Pulsa **Cerrar sesión**. Debes volver a la bienvenida.
6. Abre **Iniciar sesión**. Prueba primero una contraseña incorrecta y comprueba el mensaje y el registro `Inicio de sesión KO`. Repite con la correcta y verifica `Inicio de sesión OK`.
7. Cierra sesión e intenta registrar otra vez la misma cuenta. Firebase debe rechazar el alta y el formulario debe permitir otro intento.

### Si tu resultado es distinto

| Qué ves | Qué comprobar |
| --- | --- |
| Firebase falla al arrancar | El plugin Google Services está aplicado en `app` y `google-services.json` corresponde a su `applicationId`. |
| El proveedor no está permitido | Correo electrónico/contraseña está habilitado en el proyecto del JSON. |
| Logcat muestra un error de credenciales | Revisa ambos campos. Según la configuración, Firebase puede devolver el mismo error para varios casos. |
| La cuenta no aparece en Firebase Console | Actualiza **Usuarios** y compara el proyecto abierto con `project_id` en el JSON. |
| La app siempre vuelve a la bienvenida al reabrir | Comprueba que solo llamas a `signOut()` desde el botón **Cerrar sesión**. Si también aparece en `onStart()` o en `onCreate()`, la sesión se cierra cada vez que abres la app. |
| El formulario no aparece | Comprueba que las rutas de `navigate(...)` coinciden con las de `composable(...)`. |
| No aparece ningún evento | Revisa la conexión del emulador, el filtro de Logcat y si el botón está habilitado. Un correo con formato incorrecto se rechaza antes de contactar con Firebase. |

### Antes de entregar

- [ ] Puedo ir desde la bienvenida al registro o al inicio de sesión y volver.
- [ ] El registro crea una cuenta visible en Firebase y deja la sesión iniciada.
- [ ] Una contraseña incorrecta muestra un error y permite reintentar.
- [ ] La sesión se conserva al reabrir la app.
- [ ] Puedo cerrar sesión y entrar otra vez con la misma cuenta.
- [ ] Logcat muestra el resultado de las operaciones sin registrar contraseñas.

Explica qué demuestra cada evidencia que entregues. Una cuenta en la consola confirma el registro. La pantalla de sesión al reabrir y el mensaje de Logcat muestran que se recuperó la sesión. Una contraseña incorrecta comprueba el manejo del fallo.

## Archivos que debes modificar

| Archivo | Qué haces |
| --- | --- |
| `app/google-services.json` | Lo descargas de Firebase y lo colocas en el módulo `app`. |
| `gradle/libs.versions.toml`, `build.gradle.kts` y `app/build.gradle.kts` | Configuras el plugin de Google Services y las dependencias de Firebase y Navigation Compose. |
| `app/src/main/AndroidManifest.xml` | Añades el permiso de Internet si falta en el manifiesto combinado. |
| [NavigationWrapper.kt](ejemplo/NavigationWrapper.kt) y [PantallasAuth.kt](ejemplo/PantallasAuth.kt) | Copias la navegación y el diseño y ajustas el paquete. |
| [CursoFirebaseApp.kt](ejemplo/CursoFirebaseApp.kt) | Programas el inicio de sesión y el registro, y observas los cambios de sesión. |
| [MainActivity.kt](ejemplo/MainActivity.kt) | Inicializas `auth` en `onCreate()`, consultas la sesión en `onStart()` y pasas la instancia a Compose. |
