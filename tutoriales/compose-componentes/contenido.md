# Componentes Fundamentales de Jetpack Compose

Esta guía de estudio detalla los elementos principales que utilizaremos para construir interfaces declarativas en Android. Si nunca has usado Compose, empieza por la primera sección: explica las piezas que aparecen en todos los ejemplos.

## Fundamentos de Compose

En Compose describes la interfaz con funciones de Kotlin. No creas vistas ni las modificas a mano: escribes cómo debe verse la pantalla para el estado actual y Compose la vuelve a dibujar cuando ese estado cambia.

```text
Estado actual → funciones @Composable → interfaz → el usuario interactúa → nuevo estado
```

### Crea y ejecuta un proyecto

En Android Studio, elige **New Project → Empty Activity** con Kotlin y Kotlin DSL, y pulsa **Run** con un emulador abierto. La plantilla genera estos archivos:

| Archivo | Para qué sirve |
| --- | --- |
| `MainActivity.kt` | Punto de entrada. `setContent { ... }` indica qué interfaz de Compose se muestra. |
| `ui/theme/Theme.kt` | Define el tema de la app, una función con un nombre como `MiAppTheme`. |
| `res/` | Recursos: imágenes en `drawable/`, textos en `values/strings.xml` y el tema XML en `values/themes.xml`. |
| `app/build.gradle.kts` | Dependencias del módulo. Después de cambiarlo, pulsa **Sync Now**. |

Copia cada ejemplo de esta guía en `MainActivity.kt`, fuera de la clase, o en un archivo `.kt` nuevo del mismo paquete. Después llámalo desde `setContent`:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiAppTheme {         // Usa el nombre del tema de tu plantilla.
                Saludo("Ana")    // El ejemplo que quieres probar.
            }
        }
    }
}
```

Cuando falte un import, coloca el cursor sobre el nombre en rojo y pulsa **Alt+Enter** (**Option+Enter** en macOS). Si Android Studio ofrece dos opciones, elige la de `androidx.compose.material3`, no la de `androidx.compose.material`.

### Funciones @Composable

Una función con la anotación `@Composable` describe un trozo de interfaz. No devuelve nada: los componentes que llama dentro, como `Text` o `Button`, son los que aparecen en pantalla. Solo se puede llamar desde otra función `@Composable`, y por convención su nombre empieza en mayúscula.

```kotlin
@Composable
fun Saludo(nombre: String) {
    Text("¡Hola, $nombre!")
}
```

Para ver el resultado sin ejecutar la app, añade una vista previa y abre el modo **Split** del editor:

```kotlin
@Preview(showBackground = true)
@Composable
fun SaludoPreview() {
    Saludo("Ana")
}
```

### Lambdas y bloques de contenido

Muchos parámetros reciben una lambda de Kotlin, es decir, un bloque de código entre llaves. Algunas son acciones, como `onClick = { ... }`. Otras son el contenido del componente. Cuando el último parámetro es una lambda, Kotlin permite escribirla fuera de los paréntesis:

```kotlin
Button(onClick = { /* Acción al pulsar */ }) {
    Text("Guardar")   // Contenido del botón.
}
```

Si una lambda recibe un único valor, puedes llamarlo `it` o darle un nombre: `{ nuevoTexto -> nombre = nuevoTexto }`.

### Modifier

`Modifier` ajusta tamaño, márgenes, fondo, forma o interacción de un componente. Se encadena con puntos y se aplica en orden, así que el orden cambia el resultado:

```kotlin
// El fondo cubre también el espacio interior de 16 dp.
Text("A", Modifier.background(Color.Yellow).padding(16.dp))
// El espacio queda fuera y el fondo solo rodea la letra.
Text("B", Modifier.padding(16.dp).background(Color.Yellow))
```

Las medidas usan `dp`, píxeles independientes de la densidad de la pantalla. El tamaño de texto usa `sp`, que además respeta el tamaño de letra que el usuario elige en Ajustes.

### Distribución: Column, Row y Box

`Column` apila sus hijos en vertical, `Row` los coloca en horizontal y `Box` los superpone. `Spacer` deja un hueco fijo entre ellos.

```kotlin
@Composable
fun Ficha() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).background(Color.LightGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("A")
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Ana García", fontWeight = FontWeight.Bold)
            Text("2.º de DAM")
        }
    }
}
```

`verticalArrangement` y `horizontalArrangement` reparten el espacio en la dirección principal (por ejemplo, `Arrangement.spacedBy(8.dp)`). `horizontalAlignment` y `verticalAlignment` alinean en la otra dirección.

### Estado y recomposición

Una variable normal no actualiza la pantalla. Para que Compose reaccione a un cambio, el valor tiene que ser **estado**:

```kotlin
@Composable
fun Contador() {
    var cuenta by remember { mutableStateOf(0) }
    Button(onClick = { cuenta++ }) {
        Text("Pulsaciones: $cuenta")
    }
}
```

- `mutableStateOf(0)` crea un valor observable. Cuando cambia, Compose vuelve a ejecutar las funciones que lo leen. Este proceso se llama **recomposición**.
- `remember` conserva el valor entre recomposiciones. Sin él, `cuenta` volvería a 0 cada vez.
- `by` permite usar el estado como una variable normal (`cuenta++`). Necesita los imports `androidx.compose.runtime.getValue` y `setValue`.
- `remember` pierde el valor si Android recrea la actividad, por ejemplo al girar la pantalla. `rememberSaveable` lo conserva.

Los componentes de formulario siguen el mismo patrón: reciben el valor actual (`value`, `checked`, `selected`) y una lambda que avisa del cambio (`onValueChange`, `onCheckedChange`, `onClick`). El componente no cambia el valor por sí solo: lo cambias tú en la lambda. Los valores bajan y los eventos suben.

### APIs experimentales

Algunos componentes de Material 3 están marcados como experimentales y Android Studio exige confirmarlo. Para hacerlo, añade `@OptIn(ExperimentalMaterial3Api::class)` encima de la función que los usa. Es una advertencia de que la API puede cambiar, no un error.

Consulta el [codelab de fundamentos de Compose](https://developer.android.com/codelabs/jetpack-compose-basics) y la [guía de estado](https://developer.android.com/develop/ui/compose/state) para ampliar.

---

## Text

* **Qué es:** Es el componente principal para renderizar cadenas de texto en pantalla, equivalente al antiguo `TextView` del sistema de vistas XML.
* **Uso:** Se emplea para mostrar títulos, párrafos descriptivos, etiquetas de datos o mensajes para el usuario.

### Parámetros principales

* **`text` (Obligatorio):** La cadena de caracteres (`String`) que se va a mostrar en pantalla.
* **`fontSize`:** El tamaño de la fuente. En Android **siempre se debe usar la unidad `sp`** (Scale-independent Pixels) en lugar de `dp`, para que el texto respete las preferencias de tamaño de accesibilidad del usuario.
* **`fontWeight`:** Define el grosor del trazo de la letra (ej. `FontWeight.Bold` para negrita, `FontWeight.Light` para fina).
* **`color`:** Establece el color de la fuente.
* **`textAlign`:** Alinea el texto dentro de su contenedor (ej. `TextAlign.Center`, `TextAlign.End`, `TextAlign.Justify`).
* **`maxLines` y `overflow`:** Trabajan juntos. `maxLines` limita el número de líneas visibles, y `overflow` define qué pasa con el texto sobrante (por ejemplo, `TextOverflow.Ellipsis` añade los clásicos tres puntos "...").

### Modificadores comunes
* `Modifier.padding()`: Añade espacio interno o externo alrededor del texto.
* `Modifier.fillMaxWidth()`: Fuerza al componente a ocupar todo el ancho de su contenedor padre.
* `Modifier.background()`: Aplica un color de fondo específico al área del texto.

**Ejemplo de código:**
```kotlin
Text(
    text = "¡Bienvenidos al módulo de DAM!",
    fontSize = 24.sp,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.padding(16.dp)
)
```

**Resultado**
<p style="text-align: center"><img src="./imagenes/texto.webp" alt="Ejemplo de componente Text" width="386" height="132"></p>

### Ejemplos de Text

Copia cada función dentro de un archivo Kotlin de tu proyecto y llámala desde una pantalla Compose. Las imágenes son vistas ilustrativas; el resultado puede variar según el tema, la fuente del dispositivo y el ancho disponible.

<details><summary>Imports de los ejemplos</summary>

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
```

</details>

#### Texto básico

Pasa el nombre como parámetro y Compose lo insertará en el saludo. Para reproducir la imagen, llama a `Saludo("Ana")`.

```kotlin
@Composable
fun Saludo(nombre: String) {
    Text("¡Hola, $nombre!")
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-saludo.webp" alt="Saludo ¡Hola, Ana!" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Texto básico</figcaption>
</figure>

#### Negrita y espaciado entre letras

Agrupa varios atributos en `TextStyle`. En este caso, las letras tienen un poco más de separación y se dibujan en negrita.

```kotlin
@Composable
fun TextoDestacado() {
    Text(
        "Texto destacado",
        style = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )
    )
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-negrita.webp" alt="Texto destacado en negrita con letras separadas" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Negrita y espaciado entre letras</figcaption>
</figure>

#### Color, familia y cursiva

`FontFamily.Serif` cambia la familia y `FontStyle.Italic` inclina las letras.

```kotlin
@Composable
fun TextoEnCursiva() {
    Text(
        "Texto en azul",
        color = Color.Blue,
        fontSize = 20.sp,
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Italic
    )
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-cursiva.webp" alt="Texto azul en cursiva y con serifas" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Color, familia y cursiva</figcaption>
</figure>

#### Texto largo en una sola línea

Limita el ancho para poder comprobar el efecto incluso en una pantalla grande. `Ellipsis` muestra puntos suspensivos cuando la frase no cabe.

```kotlin
@Composable
fun TituloRecortado() {
    Text(
        "Este título es demasiado largo para una sola línea",
        modifier = Modifier.width(184.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-recorte.webp" alt="Un título limitado a una línea con puntos suspensivos" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Texto largo en una sola línea</figcaption>
</figure>

#### Texto que cambia al escribir

El campo actualiza el estado y el texto de debajo lo lee. Escribe «Compose» para ver el resultado de la imagen.

```kotlin
@Composable
fun TextoEnDirecto() {
    var entrada by remember { mutableStateOf("") }
    Column {
        TextField(
            value = entrada,
            onValueChange = { entrada = it },
            label = { Text("Escribe aquí") }
        )
        Text("Has escrito: $entrada")
    }
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-estado.webp" alt="Campo con la palabra Compose y el texto Has escrito: Compose debajo" width="720" height="216">
    <figcaption>Vista previa ilustrativa · Texto que cambia al escribir</figcaption>
</figure>

#### Una acción dentro del texto

Usa `LinkAnnotation.Clickable` para que solo «Ver detalles» ejecute el callback. Pasa desde la pantalla una acción como abrir un diálogo. Los dos ejemplos de enlaces requieren Compose UI 1.7 o posterior.

```kotlin
@Composable
fun TextoConAccion(onDetalles: () -> Unit) {
    Text(buildAnnotatedString {
        withStyle(SpanStyle(color = Color.Red)) {
            append("Aviso: ")
        }
        withLink(
            LinkAnnotation.Clickable(
                tag = "detalles",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Color.Blue,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                ),
                linkInteractionListener = { onDetalles() }
            )
        ) {
            append("Ver detalles")
        }
    })
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-accion.webp" alt="Aviso en rojo seguido de Ver detalles en azul y subrayado" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Una acción dentro del texto</figcaption>
</figure>

#### Un enlace a una página web

Usa `LinkAnnotation.Url` cuando el destino sea una dirección web. Al tocar «documentación», Compose solicita abrir la URL.

```kotlin
@Composable
fun TextoConEnlace() {
    Text(buildAnnotatedString {
        append("Consulta la ")
        withLink(
            LinkAnnotation.Url(
                url = "https://developer.android.com/develop/ui/compose/text",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Color.Blue,
                        textDecoration = TextDecoration.Underline
                    )
                )
            )
        ) {
            append("documentación")
        }
        append(" de Compose.")
    })
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-enlace.webp" alt="Frase con la palabra documentación en azul y subrayada" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Un enlace a una página web</figcaption>
</figure>

#### Separación entre líneas

`lineHeight` fija la altura de cada línea. Este ejemplo pone tres líneas explícitas para que puedas comparar la separación al cambiar `24.sp`.

```kotlin
@Composable
fun TextoConInterlineado() {
    Text(
        "Aprender Compose paso a paso\n" +
            "ayuda a entender cómo cambia\n" +
            "la interfaz con cada ajuste.",
        style = TextStyle(fontSize = 18.sp, lineHeight = 24.sp)
    )
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-interlineado.webp" alt="Tres líneas de texto separadas con interlineado amplio" width="720" height="216">
    <figcaption>Vista previa ilustrativa · Separación entre líneas</figcaption>
</figure>

#### Un TextStyle reutilizable

Guarda un `TextStyle` en una variable para aplicarlo a varios textos. Si el estilo forma parte del diseño de toda la app, defínelo en `MaterialTheme.typography`.

```kotlin
@Composable
fun EtiquetaConEstilo() {
    val estiloEtiqueta = TextStyle(
        color = Color.DarkGray,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
    )
    Text("Notas personales", style = estiloEtiqueta)
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-estilo.webp" alt="Notas personales en gris oscuro y negrita" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Un TextStyle reutilizable</figcaption>
</figure>

#### Alineación y altura por párrafo

`ParagraphStyle` afecta a un párrafo completo. Aquí se centra el título dentro de los `220.dp` disponibles y se mantiene el cuerpo alineado al inicio.

```kotlin
@Composable
fun TextoConParrafos() {
    Text(
        text = buildAnnotatedString {
            withStyle(ParagraphStyle(textAlign = TextAlign.Center, lineHeight = 28.sp)) {
                append("Mis notas")
            }
            withStyle(ParagraphStyle(textAlign = TextAlign.Start, lineHeight = 24.sp)) {
                append("Organiza tus ideas\nen un solo lugar.")
            }
        },
        modifier = Modifier.width(220.dp),
        fontSize = 18.sp
    )
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-parrafo.webp" alt="Título Mis notas centrado sobre dos líneas alineadas al inicio" width="720" height="216">
    <figcaption>Vista previa ilustrativa · Alineación y altura por párrafo</figcaption>
</figure>

#### Estilo en un fragmento

`SpanStyle` cambia solo los caracteres del fragmento marcado. El resto de la frase conserva su estilo.

```kotlin
@Composable
fun TextoConTramos() {
    Text(buildAnnotatedString {
        append("Texto normal, ")
        withStyle(SpanStyle(color = Color.Blue, fontWeight = FontWeight.Bold)) {
            append("luego azul en negrita.")
        }
    })
}
```

<figure class="lesson-figure lesson-figure--compact">
    <img src="./imagenes/text-tramos.webp" alt="Frase cuyo segundo fragmento aparece azul y en negrita" width="720" height="116">
    <figcaption>Vista previa ilustrativa · Estilo en un fragmento</figcaption>
</figure>

Consulta la [guía de estilos de texto](https://developer.android.com/develop/ui/compose/text/style-text) y la [referencia de LinkAnnotation](https://developer.android.com/reference/kotlin/androidx/compose/ui/text/LinkAnnotation) para ampliar los ejemplos.


---

## Icon

* **Qué es:** Un componente diseñado específicamente para mostrar gráficos vectoriales (SVG o VectorDrawables) de un solo color, respetando las guías de Material Design.
* **Uso:** Ideal para iconografía de navegación, indicadores visuales dentro de botones o acciones de menús.

### Parámetros principales

* **`imageVector` o `painter` (Obligatorio):** Recibe el recurso gráfico a mostrar. Usamos `imageVector` si proviene de las librerías de código de Compose, o `painter` (mediante `painterResource`) si es un archivo XML en nuestra carpeta de recursos.
* **`contentDescription` (Obligatorio):** Texto descriptivo para lectores de pantalla. Si el icono es puramente estético y no aporta información (por ejemplo, un icono de estrella decorativo), se le debe pasar el valor `null`.
* **`tint`:** Aplica un color sólido a todo el vector (tinte). Por defecto usa el color del contenido que lo rodea (`LocalContentColor`): por ejemplo, dentro de un botón toma el color del texto del botón. Puedes sobrescribirlo.

### Modificadores comunes

* `Modifier.size()`: Define las dimensiones exactas del icono (por defecto suele ser 24.dp).


**Ejemplo de código:**

```kotlin
Icon(
    imageVector = Icons.Filled.Favorite,
    contentDescription = "Añadir a favoritos",
    tint = Color.Red,
    modifier = Modifier.size(32.dp)
)
```

`Icons.Filled.*` pertenece a la biblioteca Material Icons. Según la versión de Material 3 de tu plantilla, puede que no venga incluida. Si Android Studio no reconoce `Icons`, añade a `dependencies` de `app/build.gradle.kts` la línea `implementation("androidx.compose.material:material-icons-core")` y sincroniza. Esta guía usa algunos de estos iconos básicos en los ejemplos de FAB, TopAppBar y Badge.

### ⚠️ Buenas prácticas: Material Symbols vs Material Icons

Al buscar ejemplos en internet, es muy común encontrar código que utiliza iconos integrados mediante `imageVector` (ej. `Icons.Filled.Home`). Los pocos iconos básicos de `material-icons-core` sirven para practicar, pero el catálogo completo (`material-icons-extended`) ralentiza notablemente la compilación y ya no recibe iconos nuevos.

Para un proyecto real, la opción recomendada es usar **Material Symbols**, el catálogo actual de Google, y descargar solo los iconos que necesites.

**Flujo de trabajo moderno:**
1. Accede al catálogo oficial en [Google Fonts: Icons](https://fonts.google.com/icons).
<p style="text-align: center"><img src="./imagenes/googleFonts.webp" alt="vista de la web GoogleFonts" width="1902" height="1012"></p>

2. Selecciona el icono y ajusta sus propiedades (relleno, grosor, grado).
3. Descarga la versión en **XML (Android)**.
4. Arrastra el archivo descargado a la carpeta `res/drawable` de tu proyecto.
5. Invócalo en Jetpack Compose utilizando `painterResource`, tratándolo como un recurso local.

**Ejemplo de código actualizado:**
```kotlin
Icon(
    // En lugar de usar imageVector, cargamos el XML descargado
    painter = painterResource(R.drawable.home_icono2),
    contentDescription = "Inicio",
    tint = Color.Red,
    modifier = Modifier.size(32.dp)
)

Icon(
    painter = painterResource(R.drawable.home_icono),
    contentDescription = "Inicio",
    tint = Color.Red,
    modifier = Modifier.size(32.dp)
)
```

`R` es una clase que Android genera a partir de la carpeta `res/`. Cada archivo de `res/drawable` aparece como `R.drawable.<nombre_del_archivo>`, sin extensión. Sustituye `home_icono` por el nombre del archivo que hayas descargado.

<p style="text-align: center"><img src="./imagenes/iconView.webp" alt="Vista de los iconos home" width="196" height="112"></p>


> 💡 **Debate de Rendimiento: Código vs Archivos XML**
> 
> Podrías pensar que leer un archivo XML desde la carpeta `drawable` con `painterResource` es más lento que usar un `imageVector` que ya está escrito directamente en código Kotlin. **Y técnicamente, tienes razón.**
>
> Sin embargo, para tener todos los iconos en código Kotlin, hay que importar una librería enorme (`material-icons-extended`) que añade miles de Composables al proyecto. Esto penaliza severamente el **tiempo de compilación** (tardarás mucho más en ver los cambios en el emulador) y aumenta el peso final del APK. 
>
> Por ello, el estándar de la industria prioriza **importar solo los XML estrictamente necesarios**. Android optimiza estos XML al compilar (convirtiéndolos a binario), haciendo que el coste de carga en tiempo de ejecución sea totalmente imperceptible.



---

## Image

* **Qué es:** El componente homólogo a `ImageView`, encargado de renderizar imágenes en mapa de bits (PNG, JPG, WEBP) o vectores complejos.
* **Uso:** Mostrar fotografías, avatares de perfil de usuario, banners publicitarios o ilustraciones detalladas.

### Parámetros principales

A diferencia de los modificadores que alteran el contenedor exterior, estos parámetros controlan el contenido interno de la propia imagen:

* **`contentDescription` (Obligatorio):** Texto descriptivo para los lectores de pantalla (como TalkBack). Es fundamental para la accesibilidad. Si la imagen es puramente decorativa y no aporta información, se debe pasar `null`.
* **`contentScale`:** Define cómo se ajusta la imagen si sus dimensiones originales no coinciden con el tamaño de su contenedor (es el equivalente directo al antiguo `scaleType` de XML). Los valores más importantes para los alumnos son:
  * `ContentScale.Crop`: Escala la imagen manteniendo su proporción original hasta que **rellena por completo** el contenedor. Si la imagen es más ancha o alta que el hueco, el excedente se recorta. Es el valor estándar para fotos de perfil o miniaturas.
  * `ContentScale.Fit`: Escala la imagen manteniendo la proporción para que **se vea entera** dentro del contenedor. Si las proporciones no coinciden, aparecerán bandas vacías (transparentes) a los lados o arriba y abajo.
  * `ContentScale.FillBounds`: Estira la imagen para ocupar el 100% del contenedor en ancho y alto, **ignorando la proporción original**. Esto provoca que la imagen se vea deformada o aplastada.
  * `ContentScale.FillWidth`: Escala la imagen para que su ancho coincida exactamente con el del contenedor, ajustando el alto proporcionalmente.

### Modificadores comunes
* `Modifier.clip()`: Recorta la imagen con una forma geométrica específica (por ejemplo, `CircleShape` para fotos de perfil redondas o `RoundedCornerShape(8.dp)` para tarjetas).
* `Modifier.border()`: Añade un contorno alrededor de la imagen.

**Ejemplo de código:** copia una foto llamada `profile_picture.jpg` (o `.png`) en `res/drawable/`. Los nombres de recursos solo admiten minúsculas, números y guiones bajos.

```kotlin
Image(
    painter = painterResource(id = R.drawable.profile_picture),
    contentDescription = "Fotografía del alumno",
    contentScale = ContentScale.Crop,
    modifier = Modifier
        .size(100.dp)
        .clip(CircleShape)
)
```

<p style="text-align: center"><img src="./imagenes/image.webp" alt="imagen recortada con forma de círculo" width="361" height="162"></p>


---
## Buttons

* **Qué es:** Elementos interactivos que responden a las pulsaciones del usuario. Compose ofrece varias variantes según la importancia de la acción:

  | Componente | Cuándo usarlo |
  | --- | --- |
  | `Button` | Acción principal, con relleno del color primario. |
  | `FilledTonalButton` | Acción importante con menos énfasis. |
  | `OutlinedButton` | Acción secundaria, solo con contorno. |
  | `TextButton` | Acción discreta, como «Cancelar» en un diálogo. |
  | `ElevatedButton` | Botón con sombra, para separarlo de un fondo con imagen o color. |

  Todos reciben los mismos parámetros básicos.
* **Uso:** Confirmar formularios, navegar entre pantallas, o disparar eventos lógicos como guardar en la base de datos.

### Parámetros principales

* **`onClick` (Obligatorio):** Recibe una función lambda `{}` con el código que se ejecutará cuando el usuario pulse el botón.
* **`enabled`:** Un booleano (`true` o `false`). Si se pone a `false`, el botón se vuelve de color grisáceo y deja de responder a los clics. Es muy útil para bloquear el botón de "Guardar" hasta que el usuario haya rellenado todos los campos del formulario.
* **`colors`:** Permite cambiar el color de fondo y del texto usando `ButtonDefaults.buttonColors()`. 
* **`shape`:** Define la forma de los bordes. Por defecto tiene bordes redondeados, pero se puede modificar pasando, por ejemplo, `RoundedCornerShape(0.dp)` para hacerlo rectangular.

### Modificadores comunes
* `Modifier.fillMaxWidth()`: Muy usado en formularios para que el botón sea ancho y fácil de pulsar.
* `Modifier.height()`: Para definir una altura mínima si se requiere más área táctil.

**Ejemplo de código:**
```kotlin
Button(
    onClick = { /* Lógica al pulsar */ },
    enabled = true,
    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
) {
    Text(text = "Guardar Datos")
}
```

<p style="text-align: center"><img src="./imagenes/boton.webp" alt="Botón azul con el texto `Guardar Datos`" width="347" height="110"></p>


---

## Floating Action button

* **Qué es:** Un botón flotante destacado, con forma circular o redondeada, que se superpone al contenido principal (conocido como FAB).
* **Uso:** Representar la acción primaria y más importante de una pantalla (ej. redactar un nuevo correo, añadir un nuevo registro).

### Parámetros principales

* **`onClick` (Obligatorio):** La acción a ejecutar al pulsar.
* **`containerColor` y `contentColor`:** Definen el color de fondo del botón y el color del icono/texto de su interior, respectivamente.
* **`elevation`:** Controla la sombra proyectada por el botón para darle el efecto de "flotar" sobre el resto de la interfaz. Se configura con `FloatingActionButtonDefaults.elevation()`.

### Modificadores comunes

* Normalmente no requiere modificadores de tamaño interno. Se suele posicionar delegando su ubicación al parámetro `floatingActionButton` del componente `Scaffold`, o usando `Modifier.align(Alignment.BottomEnd)` si está dentro de un contenedor `Box`.

**Ejemplo de código:**

```kotlin
@Composable
fun Example(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        elevation = FloatingActionButtonDefaults.elevation(8.dp)
    ) {
        Icon(Icons.Filled.Add, "Añadir elemento.")
    }
}
```

`onClick = onClick` pasa la función recibida tal cual. Es equivalente a `onClick = { onClick() }`, que crea una lambda nueva que la llama.

<p style="text-align: center"><img src="./imagenes/flotatingActionButton.webp" alt="Ejemplo de Floating Action Button" width="122" height="112"></p>


---

## TopAppBar

* **Qué es:** La barra superior de navegación de la aplicación (el antiguo ActionBar o Toolbar).
* **Uso:** Mostrar el título de la pantalla actual, el botón de menú lateral/retroceso y las acciones principales de la pantalla.

### Parámetros principales

* **`title` (Obligatorio):** El bloque donde se define el texto principal (suele alojar un componente `Text`).
* **`navigationIcon`:** El espacio reservado a la izquierda del título. Se utiliza casi exclusivamente para alojar un `IconButton` con el icono de retroceso (flecha) o de menú lateral (hamburguesa).
* **`actions`:** Un bloque reservado a la derecha del título. Se utiliza para agrupar otros `IconButton` secundarios (por ejemplo, una lupa para buscar o unos puntos suspensivos para más opciones).
* **`colors`:** Permite definir los colores de la barra y sus iconos usando `TopAppBarDefaults.topAppBarColors()`.

### Modificadores comunes

* Sus modificadores suelen limitarse a aplicar `Modifier.shadow()` si se desea un efecto de elevación personalizado, ya que su ancho y alto están gestionados automáticamente por el sistema de Material Design.

**Ejemplo de código:**

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { AppBarExample() }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(36.dp)
                    ) {
                        Text("Contenido de la pantalla")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarExample() {
    TopAppBar(
        title = { Text("Listado de Alumnos") },
        navigationIcon = {
            IconButton(onClick = { /* Abrir menú */ }) {
                Icon(Icons.Filled.Menu, contentDescription = "Menú principal")
            }
        },
        actions = {
            IconButton(onClick = { /* Buscar alumno */ }) {
                Icon(Icons.Filled.Search, contentDescription = "Buscar")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.LightGray
        )
    )
}
```
<p style="text-align: center"><img src="./imagenes/appBar.webp" alt="Ejemplo de Appbar" width="337" height="318"></p>

* **`Scaffold`** organiza una pantalla Material en zonas: barra superior (`topBar`), contenido, barra inferior (`bottomBar`) y botón flotante (`floatingActionButton`).
* **`innerPadding`** es el espacio que ocupan esas barras. Aplícalo al contenido con `Modifier.padding(innerPadding)`; si no, la barra lo tapará.
* **`enableEdgeToEdge()`** hace que la app dibuje también detrás de la barra de estado del sistema. `Scaffold` incluye ese espacio en `innerPadding`.
* **`MiAppTheme`** es el tema de tu plantilla; usa el nombre que aparezca en tu `MainActivity`.
* **`@OptIn(ExperimentalMaterial3Api::class)`** es necesario porque `TopAppBar` está marcado como experimental (ver Fundamentos).


---

## Badge

* **Qué es:** Pequeñas notificaciones visuales (generalmente círculos rojos) que pueden o no contener números. Se dividen en dos componentes que trabajan juntos: `BadgedBox` (el contenedor) y `Badge` (el punto rojo).
* **Uso:** Informar al usuario de alertas pendientes, como el número de mensajes sin leer o los artículos en un carrito de la compra.

### Parámetros principales

* **`badge` (en BadgedBox):** Es el espacio donde se instancia el componente `Badge`.
* **`containerColor` (en Badge):** Permite cambiar el color de fondo de la notificación (por defecto suele ser rojo o el color de error del tema).
* **`contentColor` (en Badge):** El color del texto interior (normalmente blanco para que contraste).

### Modificadores comunes

* Se aplican directamente dentro de `BadgedBox` mediante `Modifier.offset()` si se necesita afinar su posición exacta o corregir la alineación sobre el icono que estamos decorando.

**Ejemplo de código:**

Este ejemplo es la barra de la sección anterior con un badge en las acciones. Tiene otro nombre para que puedas tener las dos funciones en el mismo archivo; llámala desde `topBar` en lugar de `AppBarExample()`.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarConBadge() {
    TopAppBar(
        title = { Text("Listado de Alumnos") },
        navigationIcon = {
            IconButton(onClick = { /* Abrir menú */ }) {
                Icon(Icons.Filled.Menu, contentDescription = "Menú principal")
            }
        },
        actions = {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text("3")
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Notificaciones"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.LightGray
        )
    )
}
```

<p style="text-align: center"><img src="./imagenes/badge.webp" alt="Ejemplo de Badge" width="330" height="107"></p>

---

## Switch
<!-- [Insertar imagen de ejemplo visual de Switch aquí] -->

* **Qué es:** Un componente de selección binaria (interruptor) que alterna entre dos estados: encendido o apagado.
* **Uso:** Activar o desactivar configuraciones, preferencias de usuario (ej. modo oscuro, notificaciones) o filtros.

### Parámetros principales

* **`checked` (Obligatorio):** Un valor booleano (`true` o `false`) que indica el estado actual del interruptor.
* **`onCheckedChange` (Obligatorio):** Una función lambda que se ejecuta cuando el usuario pulsa el interruptor. Recibe el nuevo estado (`true` o `false`) y debes usarlo para actualizar tu variable de estado; si no lo haces, el interruptor no cambia.
* **`colors`:** Permite personalizar los colores del "pulgar" (el círculo) y la "pista" (el fondo ovalado) en ambos estados mediante `SwitchDefaults.colors()`.

**Ejemplo de código:**
```kotlin
@Composable
fun ExampleSwitch() {
    var isChecked by remember { mutableStateOf(false) }

    Switch(
        checked = isChecked,
        onCheckedChange = { nuevoEstado -> isChecked = nuevoEstado }
    )
}
```

<p style="text-align: center"><img src="./imagenes/switch.webp" alt="Ejemplo de Switch" width="323" height="132"></p>

---

## TextField



* **Qué es:** El campo de entrada de texto principal de Compose, equivalente al clásico `EditText` de vistas XML. Existen dos variantes principales: `TextField` (fondo sólido, base Material clásica) y `OutlinedTextField` (con borde exterior, muy popular actualmente).
* **Uso:** Formularios de registro, pantallas de inicio de sesión, barras de búsqueda o áreas de comentarios.

### Parámetros principales

* **`value` (Obligatorio):** El texto (`String`) que muestra actualmente el campo.
* **`onValueChange` (Obligatorio):** Lambda que recibe el texto completo tal como queda después de cada cambio (no solo el carácter nuevo). Debes guardarlo en tu estado; si no, el campo no muestra lo que se escribe.
* **`label`:** Recibe un componente (generalmente un `Text`) que actúa como etiqueta flotante.
* **`keyboardOptions`:** Permite definir qué tipo de teclado se muestra (ej. `KeyboardType.Email`, `KeyboardType.Number`, `KeyboardType.Password`).

**Ejemplo de código:**

```kotlin
@Composable
fun ExampleTextField(){
    var nombre by remember { mutableStateOf("") }

    OutlinedTextField(
        value = nombre,
        onValueChange = { nombre = it },
        label = { Text("Nombre completo") },
        modifier = Modifier.fillMaxWidth().padding(5.dp)
    )
}
```

<p style="text-align: center"><img src="./imagenes/textField.webp" alt="Ejemplo de TextField" width="333" height="162"></p>


---

## Card



* **Qué es:** Un contenedor visual (tarjeta) con bordes redondeados y una ligera sombra para dar sensación de elevación y jerarquía.
* **Uso:** Agrupar información relacionada en un bloque coherente (ej. el perfil de un usuario, un producto en una tienda, una noticia).

### Parámetros principales

* **`elevation`:** Define la altura proyectada de la tarjeta, lo que altera su sombra usando `CardDefaults.cardElevation()`.
* **`shape`:** La forma de las esquinas. Por defecto es redondeada, pero se puede personalizar.
* **`colors`:** Permite cambiar el color de fondo del contenedor.

### Modificadores comunes

* `Modifier.padding()`: Esencial para separar la tarjeta del resto de elementos de la lista.
* `Modifier.clickable()`: Convierte toda la tarjeta en un elemento interactivo que responde al toque.

**Ejemplo de código:**

```kotlin
Card(
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Título de la Tarjeta", fontWeight = FontWeight.Bold)
        Text("Contenido descriptivo dentro del contenedor.")
    }
}
```

<p style="text-align: center"><img src="./imagenes/card.webp" alt="Ejemplo de Card" width="356" height="246"></p>

---

## ProgressIndicator



* **Qué es:** Un indicador visual de carga o procesamiento. Compose ofrece dos formas geométricas: `CircularProgressIndicator` (el clásico "spinner" que da vueltas) y `LinearProgressIndicator` (una barra recta).
* **Uso:** Informar al usuario de que hay una operación en curso mientras se descargan datos de una base de datos, se carga una imagen o se espera una respuesta de red.

### Parámetros principales

Existen dos modalidades que cambian cómo se configuran los parámetros:

1. **Indeterminado:** No sabemos cuánto va a tardar (ej. conectando a un servidor). No se le pasa parámetro `progress`.
2. **Determinado:** Sabemos exactamente el progreso (ej. 50% de un archivo descargado). Se usa el parámetro `progress`, una lambda que devuelve un `Float` entre 0.0 y 1.0: `progress = { 0.5f }`.

El indicador solo se dibuja; no impide que el usuario siga pulsando otros elementos. Si necesitas evitarlo, desactiva los botones mientras dura la operación.

**Ejemplo de código (Indeterminado):**

```kotlin
CircularProgressIndicator(
    color = MaterialTheme.colorScheme.secondary,
    strokeWidth = 4.dp
)
```

**Ejemplo de código (Determinado):**

```kotlin
LinearProgressIndicator(
    progress = { 0.65f },
    modifier = Modifier.fillMaxWidth()
)
```

<p style="text-align: center"><img src="./imagenes/progressbar.webp" alt="Ejemplo de progress Bar Indicator" width="342" height="151"></p>

---

## CheckBox

* **Qué es:** Una casilla de verificación clásica (cuadro con un "tic").
* **Uso:** Permitir selección múltiple en una lista, o acciones binarias de confirmación aisladas (ej. "Acepto los términos y condiciones").

### Parámetros principales

* **`checked` (Obligatorio):** Booleano que define si está marcado o vacío.
* **`onCheckedChange` (Obligatorio):** Lambda para capturar el cambio de estado.

### 💡 Nota para estructuración

A diferencia del antiguo XML donde el CheckBox podía tener texto propio, en Compose el `Checkbox` es **solo el cuadradito**. Para ponerle texto al lado, debes envolverlo junto con un `Text` dentro de una fila (`Row`).

**Ejemplo de código:**

```kotlin
@Composable
fun ExampleCheckbox() {
    var aceptado by remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = aceptado,
            onCheckedChange = { aceptado = it }
        )
        Text("Acepto los términos")
    }
}
```

<p style="text-align: center"><img src="./imagenes/checkBox.webp" alt="Ejemplo de CheckBox" width="340" height="146"></p>

---

## RadioButton



* **Qué es:** Un botón de opción con forma circular.
* **Uso:** Permitir una **única elección** dentro de un grupo de opciones mutuamente excluyentes (ej. seleccionar el género, o un método de pago).

### Parámetros principales

* **`selected` (Obligatorio):** Booleano que indica si este botón en concreto es la opción activa.
* **`onClick` (Obligatorio):** Acción a ejecutar cuando se selecciona (normalmente actualizar una variable de estado que guarda la "opción seleccionada").

**Ejemplo de código:**

```kotlin
@Composable
fun ExampleRadioButton() {
    val opciones = listOf("Tarjeta", "Efectivo", "Bizum")
    var seleccionada by remember { mutableStateOf(opciones[0]) }

    Column {
        for (opcion in opciones) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = (seleccionada == opcion),
                    onClick = { seleccionada = opcion }
                )
                Text(opcion)
            }
        }
    }
}
```

Una sola variable guarda la opción elegida. Cada `RadioButton` está marcado solo si su opción coincide con ella, así que al elegir una se desmarcan las demás.
<p style="text-align: center"><img src="./imagenes/radioButton.webp" alt="Ejemplo de RadioButton" width="322" height="151"></p>


---

## DatePicker



* **Qué es:** Un calendario visual complejo e interactivo para seleccionar fechas. En Material 3 para Compose, este componente viene nativo y muy estilizado.
* **Uso:** Formularios de nacimiento, selección de fechas para reservas de hotel o vuelos, filtrado de históricos.

### Parámetros principales

* **`state` (Obligatorio):** Requiere un estado complejo generado mediante la función `rememberDatePickerState()`. Este estado guarda el día elegido en `selectedDateMillis`: los milisegundos desde el 1 de enero de 1970 a medianoche en UTC, o `null` si no se ha elegido nada.

**Ejemplo de código:**

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExampleDatePicker() {
    val datePickerState = rememberDatePickerState()

    // Convierte los milisegundos en un texto legible. La zona UTC evita que
    // la fecha se desplace un día según la zona horaria del dispositivo.
    val formato = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    val fechaTexto = datePickerState.selectedDateMillis
        ?.let { formato.format(Date(it)) }
        ?: "Sin fecha"

    Column {
        DatePicker(
            state = datePickerState,
            modifier = Modifier.padding(16.dp)
        )
        Text("Fecha elegida: $fechaTexto")
    }
}
```

`SimpleDateFormat`, `Locale`, `TimeZone` y `Date` se importan desde `java.text` y `java.util`. Para mostrarlo como diálogo, envuélvelo en `DatePickerDialog`, igual que el `TimePicker` de la sección siguiente se envuelve en un `AlertDialog`.
<p style="text-align: center"><img src="./imagenes/datePicker.webp" alt="Ejemplo de Date Picker" width="362" height="640"></p>


---

## TimePicker

* **Qué es:** Un selector con forma de reloj para elegir horas y minutos. Normalmente se muestra dentro de una ventana emergente (diálogo) que se superpone a la pantalla actual.
* **Uso:** Seleccionar horas para alarmas, configurar recordatorios, introducir la hora de un evento.

### Estructura en Compose Material 3

En la API moderna de Material 3 para Compose, la selección de tiempo se maneja combinando dos elementos: un `TimePicker` (o `TimeInput` para teclear) y un contenedor de diálogo. Para mantener la consistencia visual y de estado, se requiere inicializar su propio gestor de estado.

**Ejemplo de código:**

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExampleTimePicker() {
    val timePickerState = rememberTimePickerState(
        initialHour = 12,
        initialMinute = 30,
        is24Hour = true
    )

    TimePicker(state = timePickerState)
}

// Para leer la hora seleccionada: timePickerState.hour y timePickerState.minute
```

**Como diálogo:** un botón abre el selector y la hora se guarda solo al pulsar «Aceptar».

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDeHora() {
    var mostrar by remember { mutableStateOf(false) }
    var horaElegida by remember { mutableStateOf<String?>(null) }
    val estado = rememberTimePickerState(initialHour = 12, initialMinute = 30, is24Hour = true)

    Column {
        Button(onClick = { mostrar = true }) { Text("Elegir hora") }
        Text(horaElegida ?: "Sin hora seleccionada")
    }

    if (mostrar) {
        AlertDialog(
            onDismissRequest = { mostrar = false },
            confirmButton = {
                TextButton(onClick = {
                    horaElegida = "%02d:%02d".format(estado.hour, estado.minute)
                    mostrar = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrar = false }) { Text("Cancelar") }
            },
            text = { TimePicker(state = estado) }
        )
    }
}
```

El diálogo aparece mientras `mostrar` vale `true`. `onDismissRequest` se ejecuta si el usuario toca fuera o pulsa Atrás.

<p style="text-align: center"><img src="./imagenes/timePicker.webp" alt="Ejemplo de TimePicker" width="351" height="357"></p>

---

## TooltipBox

* **Qué es:** Un contenedor de Material 3 que muestra una ayuda contextual junto a un elemento de la interfaz, llamado **ancla**.
* **Uso:** Sirve para explicar un icono sin etiqueta, como «Guardar borrador», o aclarar qué hace una opción sin ocupar espacio permanente. Por defecto, se puede mostrar al mantener pulsado el ancla en una pantalla táctil o al pasar el puntero por encima. La pulsación normal del botón puede seguir ejecutando su acción habitual.

### Parámetros principales

* **`positionProvider`:** Calcula dónde aparece la ayuda respecto al ancla. Por ejemplo, `TooltipAnchorPosition.Above` pide situarla encima.
* **`tooltip`:** Define la ayuda. Usa `PlainTooltip` para una etiqueta corta y `RichTooltip` para una explicación con título, varias líneas o una acción.
* **`state`:** Controla la visibilidad. Crea un estado por tooltip con `rememberTooltipState()`.
* **`content`:** Es el elemento que actúa como ancla. Se escribe en el bloque final de `TooltipBox`.

### Ejemplo: mostrar el tooltip con un toque

```kotlin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipExample() {
    val estado = rememberTooltipState()
    val scope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            TooltipAnchorPosition.Above
        ),
        tooltip = { PlainTooltip { Text("Guarda sin publicar") } },
        state = estado
    ) {
        TextButton(onClick = { scope.launch { estado.show() } }) {
            Text("¿Qué es un borrador?")
        }
    }
}
```

Llama a `TooltipExample()` desde tu pantalla. Al tocar «¿Qué es un borrador?», el `onClick` llama a `estado.show()` y aparece «Guarda sin publicar» encima del botón. `show()` es una función suspendida, por eso se ejecuta dentro de `scope.launch`.

### Cuándo usar RichTooltip

Para explicar con más detalle qué ocurre al guardar, sustituye el bloque `tooltip` por este y añade el import `androidx.compose.material3.RichTooltip`:

```kotlin
tooltip = {
    RichTooltip(title = { Text("Borrador privado") }) {
        Text("Puedes volver a editarlo antes de publicarlo.")
    }
},
```

Si añades un botón dentro de la ayuda, considera `rememberTooltipState(isPersistent = true)` para que no se cierre por tiempo mientras se lee. Puedes cerrarla desde la acción con `estado.dismiss()`.

**Accesibilidad:** si el ancla es un `IconButton` sin texto visible, dale un nombre accesible mediante `contentDescription` en su icono. La ayuda complementa esa descripción; las instrucciones imprescindibles deben estar visibles en la interfaz.

**Compatibilidad:** el ejemplo usa `TooltipAnchorPosition`, disponible en la versión estable de Material 3 a partir de la `1.5.0`. Si tu proyecto usa una versión anterior y el import no se encuentra, sustituye el `positionProvider` por `TooltipDefaults.rememberPlainTooltipPositionProvider()`, que coloca la ayuda encima del ancla.

Consulta la [guía de tooltips de Android Developers](https://developer.android.com/develop/ui/compose/components/tooltip) y las [notas de versiones de Material 3](https://developer.android.com/jetpack/androidx/releases/compose-material3).

<p style="text-align: center"><img src="./imagenes/toolTipBox.webp" alt="Ejemplo de TooltipBox" width="227" height="93"></p>
