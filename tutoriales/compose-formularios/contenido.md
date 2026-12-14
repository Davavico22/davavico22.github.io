# Formularios con validación en Jetpack Compose

Vas a crear un formulario de inscripción a una ruta de paseo. Comprueba el nombre, el formato del correo electrónico y el número de plazas. Tras el primer intento, cada campo indica qué debes corregir. La comprobación se hace en el dispositivo: la práctica no envía datos a ningún servidor.

## Punto de partida

1. Crea en Android Studio un proyecto **Empty Activity** con Jetpack Compose y comprueba que se ejecuta en el emulador.
2. Copia [FormularioInscripcion.kt](ejemplo/FormularioInscripcion.kt) en la carpeta de `MainActivity.kt`. Cambia su primera línea, `package com.example.miapp`, por el paquete de tu proyecto.
3. En `MainActivity.kt`, sustituye el bloque `setContent` por este:

~~~kotlin
setContent {
    MiAppTheme { // Usa el nombre del tema que creó la plantilla.
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            FormularioInscripcion(modifier = Modifier.padding(innerPadding))
        }
    }
}
~~~

El resto de la guía explica cada parte de `FormularioInscripcion.kt`.

## Define las reglas del formulario

| Campo | Regla | Entrada de prueba |
| --- | --- | --- |
| Nombre | Debe contener algún carácter distinto de un espacio. | `Lucía` |
| Correo | Se recortan los espacios exteriores y se comprueba el formato con `Patterns.EMAIL_ADDRESS`. | `lucia@example.com` |
| Plazas | Debe ser un número entero entre 1 y 4. | `2` |

Un correo con formato válido puede corresponder a un buzón inexistente. En una aplicación que envíe inscripciones a un servidor, aplica allí las reglas que deciden si se acepta la solicitud, como el aforo disponible. [Patterns.EMAIL_ADDRESS](https://developer.android.com/reference/android/util/Patterns#EMAIL_ADDRESS).

## Separa el estado de las reglas

Con `rememberSaveable` se conservan los valores del formulario al recrear la actividad. Guarda **la entrada tal como se escribe** en un `String`. Si el usuario borra las plazas para corregirlas, el campo puede quedar vacío mientras escribe. `toIntOrNull()` permite comprobar si el texto representa un entero y devuelve `null` para una cantidad no interpretable.

`validarInscripcion` recibe los tres textos y devuelve un mensaje por cada campo incorrecto. Un valor `null` significa que ese campo cumple la regla. Así el botón y la interfaz usan el mismo resultado.

~~~kotlin
val cantidad = plazas.trim().toIntOrNull()
val plazasValidas = cantidad != null && cantidad in 1..4
~~~

## Muestra los errores al pulsar el botón

1. Con `intentoEnviar` inicialmente en `false`, deja los campos libres de errores visibles.
2. Al pulsar **Comprobar inscripción**, pon `intentoEnviar` a `true`. Pasa el mensaje del campo a `supportingText` y activa `isError` si hay un mensaje.
3. Cuando la persona modifica un campo, recalcula las reglas con el valor nuevo. El error desaparece cuando el valor es válido. Borra la confirmación anterior al editar para que la pantalla no la presente como válida para los datos nuevos.

Configura un teclado de correo y otro numérico. `KeyboardOptions` orienta al teclado, pero la regla de validación sigue siendo necesaria, por ejemplo, al pegar texto. En la muestra, la región de estado usa `LiveRegionMode.Polite` para anunciar el resultado a lectores de pantalla sin interrumpir el anuncio en curso. [Campos de texto en Compose](https://developer.android.com/develop/ui/compose/text/user-input) · [Semántica de accesibilidad](https://developer.android.com/develop/ui/compose/accessibility/semantics).

## Comprueba las reglas

1. Pulsa **Comprobar inscripción** con todos los campos vacíos. Deben aparecer tres mensajes de error.
2. Prueba `nombre@example`, `0`, `5` y `dos`. Corrige un campo cada vez y observa qué mensaje desaparece. Usa `lucia@example.com` y `2` para obtener la confirmación local.
3. Gira el dispositivo mientras rellenas el formulario y verifica que los textos se conservan.

| Archivo | Cambio |
| --- | --- |
| [FormularioInscripcion.kt](ejemplo/FormularioInscripcion.kt) | Incluye los campos, las reglas y una vista previa. |
| `MainActivity.kt` | Muestra el formulario dentro del tema. |
