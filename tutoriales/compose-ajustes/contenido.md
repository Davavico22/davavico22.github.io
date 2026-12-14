# Ajustes con SharedPreferences en Jetpack Compose

Crea los ajustes de **Agenda de barrio**. Un interruptor cambia la apariencia y otro controla si se muestran los detalles de las rutas. Ambos se guardan en el dispositivo y se recuperan al volver a abrir la app. El ejemplo utiliza Material 3 y las preferencias de Android.

## Elige las claves y los valores predeterminados

| Clave | Tipo | Valor inicial | Efecto |
| --- | --- | --- | --- |
| `tema_oscuro` | `Boolean` | `false` | Aplica el tema claro al principio. |
| `mostrar_detalles` | `Boolean` | `true` | Presenta la duración y las paradas. |

`getSharedPreferences(nombre, Context.MODE_PRIVATE)` abre un fichero de preferencias con nombre. `getBoolean(clave, valorInicial)` usa el segundo argumento si la clave aún no existe. Mantén estables el nombre del archivo, las claves y sus tipos para recuperar los ajustes de versiones anteriores.

Android recomienda DataStore para nuevos almacenes de preferencias. Esta práctica usa `SharedPreferences` para enseñar su API de clave y valor y entender código Android que ya la utiliza. Reserva este archivo de ejemplo para ajustes simples como los de la tabla. [Guardar datos simples con SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences) · [DataStore](https://developer.android.com/topic/libraries/architecture/datastore).

## Carga los ajustes y vincúlalos a la pantalla

En `AjustesRuta`, crea el almacén usando el contexto de la aplicación. Inicializa el estado de Compose con `almacen.leer()`. La pantalla recibe una copia lógica de las preferencias mediante la clase inmutable `PreferenciasRuta`. Si cambia un interruptor, `copy` crea un objeto nuevo con la propiedad modificada.

~~~kotlin
InterruptorAjuste("Mostrar detalles de las rutas", ajustes.mostrarDetalles) {
    onCambiar(ajustes.copy(mostrarDetalles = it))
}
~~~

El composable principal recibe el objeto nuevo, lo asigna al estado y lo guarda. El cambio visual es inmediato. Al abrir la app de nuevo, el estado inicial se recupera del almacenamiento.

La fila usa `Modifier.toggleable` con `Role.Switch` para activar el ajuste al tocar el texto o el interruptor. `Switch` recibe `onCheckedChange = null` porque la fila recibe el toque y agrupa la etiqueta y el estado para accesibilidad.

## Guarda los cambios con apply

`edit()` crea un editor. `putBoolean()` prepara cada cambio y `apply()` los aplica en memoria de inmediato y los escribe en disco de forma asíncrona. `commit()` devuelve si se completó la escritura, pero realiza trabajo síncrono. El ejemplo usa `apply()` desde la interacción de pantalla.

El ejemplo ofrece dos estados de apariencia. Para añadir la opción **Sistema** con una selección de tres valores, consulta la guía de [temas claro y oscuro en Compose](../compose-temas/).

## Integra y prueba los ajustes

1. Copia [AjustesRuta.kt](ejemplo/AjustesRuta.kt) junto a `MainActivity.kt` y adapta su `package`.
2. Desde `setContent`, muestra `AjustesRuta()`. El ejemplo aplica su propio `MaterialTheme` para que se vea el cambio inmediatamente. Si tu app ya tiene un tema propio, pasa el valor guardado al parámetro que controle esa apariencia.
3. Activa el tema oscuro, desactiva los detalles y vuelve a abrir la aplicación. Comprueba los interruptores y la apariencia del ejemplo.
4. Borra los datos de la app de prácticas desde los ajustes del dispositivo. Al abrirla, los controles deben volver a sus valores iniciales.

| Archivo | Cambio |
| --- | --- |
| [AjustesRuta.kt](ejemplo/AjustesRuta.kt) | Contiene el almacén, la pantalla y una vista previa sin leer preferencias reales. |
| `MainActivity.kt` | Muestra los ajustes en la pantalla de la actividad. |
