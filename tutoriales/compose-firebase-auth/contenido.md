# Firebase Authentication con Jetpack Compose

Construye el acceso de un catálogo musical. Podrás crear una cuenta con correo y contraseña, volver a entrar, continuar como invitado y cerrar sesión. Una pantalla de prueba te permitirá ver qué usuario reconoce Firebase.

> **Punto de partida.** Abre un proyecto **Empty Activity** con Kotlin, Compose y Kotlin DSL que ya puedas ejecutar. Para las versiones del ejemplo, usa una plantilla reciente con Kotlin 2.2 o posterior y API 24 como mínimo. Trabaja con un proyecto Firebase de prácticas y cuentas de prueba.

## Vídeo de referencia

Puedes seguir esta práctica junto al capítulo de Authentication del curso de Mobile Dev by AristiDevs. En el vídeo se configura Firebase antes de empezar con el acceso. Aquí tienes los pasos de configuración necesarios para probar Authentication desde un proyecto vacío. [Ver el capítulo desde 15:48 en YouTube](https://www.youtube.com/watch?v=LxABxtwhrDE&t=948s).

## Registra la aplicación Android

1. Busca el `applicationId` en `app/build.gradle.kts`. Si tienes variantes con identificadores distintos, usa el de la variante que vas a ejecutar.
2. En la consola de Firebase, crea o abre tu proyecto de prácticas, registra una app de tipo **Android** y escribe ese identificador como nombre de paquete.
3. Descarga `google-services.json` y cópialo en `app/`, junto a `app/build.gradle.kts`. Usa el nombre exacto del archivo. Para correo y contraseña e invitado puedes dejar en blanco el SHA-1.
4. En **Authentication → Método de inicio de sesión**, habilita **Correo electrónico/contraseña** y **Anónimo**. Si quieres una experiencia solo con cuentas, puedes quitar el botón de invitado y omitir el proveedor anónimo.

Si Gradle avisa de que el JSON no contiene un cliente para el paquete, compara el `applicationId` de la variante instalada con el registrado en Firebase. [Configurar Firebase en Android](https://firebase.google.com/docs/android/setup).

## Añade Firebase Authentication a Gradle

Incorpora estas entradas al catálogo `gradle/libs.versions.toml`, dentro de las secciones que ya existen. Si tu proyecto ya declara alguna biblioteca, reutiliza su alias con una versión compatible. El BoM selecciona la versión de `firebase-auth`. El plugin de Google Services y Navigation Compose tienen sus propias versiones. [Versiones de Firebase para Android](https://firebase.google.com/support/release-notes/android) · [Navigation Compose](https://developer.android.com/jetpack/androidx/releases/navigation#2.9.8).

```toml
[versions]
firebaseBom = "35.2.0"
googleServices = "4.6.0"
navigationCompose = "2.9.8"
coroutinesPlayServices = "1.10.2"

[libraries]
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-auth = { module = "com.google.firebase:firebase-auth" }
navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
coroutines-play-services = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-play-services", version.ref = "coroutinesPlayServices" }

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

En `dependencies` de ese mismo archivo, añade las bibliotecas y sincroniza Gradle. `firebase-auth` es el módulo principal y `kotlinx-coroutines-play-services` permite esperar las tareas de Firebase con `await()` sin bloquear la interfaz. [Módulos de Firebase para Kotlin](https://firebase.google.com/docs/android/kotlin-migration) · [Referencia de `Task.await()`](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-play-services/kotlinx.coroutines.tasks/await.html).

```kotlin
implementation(platform(libs.firebase.bom))
implementation(libs.firebase.auth)
implementation(libs.navigation.compose)
implementation(libs.coroutines.play.services)
```

Comprueba que el manifiesto combinado incluye el permiso de Internet. Si falta, decláralo en `app/src/main/AndroidManifest.xml`, dentro de `<manifest>` y fuera de `<application>`.

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Conecta el formulario con la sesión

Copia [AuthUi.kt](ejemplo/AuthUi.kt) junto a `MainActivity.kt` y sustituye `com.example.cursofirebase` por el paquete que aparece al principio de tu actividad.

| Acción | Qué hace Firebase |
| --- | --- |
| **Crear cuenta** | `createUserWithEmailAndPassword` crea la cuenta y deja la sesión iniciada. |
| **Iniciar sesión** | `signInWithEmailAndPassword` comprueba las credenciales de una cuenta existente. |
| **Continuar como invitado** | `signInAnonymously` crea o reutiliza un usuario anónimo con su propio UID. |
| **Cerrar sesión** | `signOut()` termina la sesión en ese dispositivo. La cuenta sigue existiendo. |

`NavHost` organiza el inicio, el registro y el acceso. El `AuthStateListener` avisa a Compose cuando cambia la sesión. Si hay usuario, se muestra el catálogo de prueba. Si se cierra la sesión, se vuelve al inicio. `DisposableEffect` retira el listener cuando el componente sale de la composición. El formulario mantiene la contraseña en memoria y desactiva los botones mientras espera la respuesta. [API de FirebaseAuth](https://firebase.google.com/docs/reference/android/com/google/firebase/auth/FirebaseAuth).

En `MainActivity.kt`, conserva el tema Compose de tu plantilla. Dentro de ese tema, coloca `CursoFirebaseApp` en el contenido del `Scaffold` y pásale el margen que evita las barras del sistema. Si la plantilla ya tiene un `Scaffold`, sustituye su contenido.

```kotlin
Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
    CursoFirebaseApp(Modifier.fillMaxSize().padding(innerPadding))
}
```

Para ese bloque necesitas los imports de `Scaffold`, `Modifier`, `fillMaxSize` y `padding`. Si alguno no está en la plantilla, Android Studio puede añadirlo con **Alt+Enter**.

## Comprueba los cuatro recorridos

| Prueba | Resultado esperado |
| --- | --- |
| Crea una cuenta con un correo nuevo y una contraseña que cumpla la política del proyecto. | Aparece el catálogo y el usuario figura en **Authentication → Usuarios**. |
| Cierra sesión, vuelve a entrar con ese correo y abre la app de nuevo. | Firebase recupera la sesión y aparece el catálogo. |
| Intenta entrar con una contraseña incorrecta. | El formulario muestra un aviso y permite reintentar. |
| Cierra sesión y prueba **Continuar como invitado**. | Aparece «Sesión de invitado» y la consola muestra un usuario anónimo. |

Si falta un proveedor, comprueba los dos interruptores en **Método de inicio de sesión** y que instalaste la variante enlazada al proyecto de prácticas. La pantalla del catálogo permite comprobar el estado de sesión. El acceso a datos de Firebase se controla con las reglas del servicio que almacena esos datos. [Correo y contraseña](https://firebase.google.com/docs/auth/android/password-auth) · [Autenticación anónima](https://firebase.google.com/docs/auth/android/anonymous-auth).

## Archivos que debes modificar

| Archivo | Qué debes hacer |
| --- | --- |
| `gradle/libs.versions.toml` | Añade las versiones, los alias de las bibliotecas y el plugin. |
| `build.gradle.kts` | Declara el plugin con `apply false`. |
| `app/build.gradle.kts` | Aplica el plugin y añade las cuatro dependencias del ejemplo. |
| `app/google-services.json` | Copia el archivo descargado para tu aplicación Android. |
| `app/src/main/AndroidManifest.xml` | Añade el permiso de Internet si falta en el manifiesto combinado. |
| `AuthUi.kt` | Cópialo al paquete de tu actividad y adapta la declaración `package`. |
| `MainActivity.kt` | Muestra `CursoFirebaseApp` dentro del tema de la plantilla. |

Además, habilita los proveedores en la consola de Firebase. El ejemplo de la guía incluye los archivos que puedes copiar a tu proyecto. [Instrucciones del ejemplo](ejemplo/README.md).

## Código completo de AuthUi.kt

Descarga [AuthUi.kt](ejemplo/AuthUi.kt) o copia el bloque completo. Adapta la línea `package` al usarlo.

```kotlin
package com.example.cursofirebase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun CursoFirebaseApp(modifier: Modifier = Modifier) {
    val auth = remember { FirebaseAuth.getInstance() }
    var usuario by remember(auth) { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { usuario = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val cuenta = usuario
    if (cuenta == null) {
        PantallasDeAcceso(auth, modifier)
    } else {
        Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Catálogo de prácticas", style = MaterialTheme.typography.headlineMedium)
            Text(if (cuenta.isAnonymous) "Sesión de invitado" else cuenta.email.orEmpty())
            TextButton(onClick = { auth.signOut() }) { Text("Cerrar sesión") }
        }
    }
}

@Composable
private fun PantallasDeAcceso(auth: FirebaseAuth, modifier: Modifier) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun ejecutar(accion: suspend () -> Unit) {
        if (cargando) return
        cargando = true
        error = null
        scope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseAuthWeakPasswordException) {
                error = "La contraseña no cumple la política del proyecto."
            } catch (e: FirebaseNetworkException) {
                error = "Comprueba tu conexión e inténtalo de nuevo."
            } catch (e: Exception) {
                error = "No se pudo completar la operación. Revisa los datos e inténtalo de nuevo."
            } finally {
                cargando = false
            }
        }
    }

    fun abrir(ruta: String) {
        error = null
        nav.navigate(ruta) { launchSingleTop = true }
    }

    fun volver() {
        error = null
        nav.popBackStack()
    }

    Column(modifier.imePadding()) {
        NavHost(nav, startDestination = "inicio", modifier = Modifier.weight(1f)) {
            composable("inicio") {
                ColumnaFormulario {
                    Text("Catálogo musical", style = MaterialTheme.typography.headlineMedium)
                    Button(onClick = { abrir("registro") }, enabled = !cargando) {
                        Text("Crear cuenta")
                    }
                    OutlinedButton(onClick = { abrir("acceso") }, enabled = !cargando) {
                        Text("Iniciar sesión")
                    }
                    TextButton(
                        onClick = { ejecutar { auth.signInAnonymously().await() } },
                        enabled = !cargando,
                    ) {
                        Text("Continuar como invitado")
                    }
                }
            }
            composable("registro") {
                FormularioAuth("Crear cuenta", cargando, ::volver) { correo, clave ->
                    ejecutar { auth.createUserWithEmailAndPassword(correo, clave).await() }
                }
            }
            composable("acceso") {
                FormularioAuth("Iniciar sesión", cargando, ::volver) { correo, clave ->
                    ejecutar { auth.signInWithEmailAndPassword(correo, clave).await() }
                }
            }
        }
        if (cargando) {
            Text("Un momento…", modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
        }
        error?.let {
            Text(
                it,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ColumnaFormulario(contenido: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { contenido() }
}

@Composable
private fun FormularioAuth(
    titulo: String,
    cargando: Boolean,
    volver: () -> Unit,
    enviar: (String, String) -> Unit,
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    ColumnaFormulario {
        TextButton(onClick = volver, enabled = !cargando) { Text("Volver") }
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Correo") },
            singleLine = true,
            enabled = !cargando,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            singleLine = true,
            enabled = !cargando,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        Button(
            onClick = { enviar(correo.trim(), clave) },
            enabled = !cargando && correo.isNotBlank() && clave.isNotEmpty(),
        ) { Text(titulo) }
    }
}
```
