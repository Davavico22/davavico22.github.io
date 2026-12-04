# Navegación y pantallas de Firebase Authentication con Compose

1. Crea un proyecto **Empty Activity** con Compose y configura Firebase Authentication y Navigation Compose según [la guía](../contenido.md).
2. Copia [NavigationWrapper.kt](NavigationWrapper.kt) y [PantallasAuth.kt](PantallasAuth.kt) junto a `MainActivity.kt` y ajusta el paquete de ambos. Ejecuta la aplicación con `NavigationWrapper` para probar las tres pantallas.
3. En `MainActivity.kt`, declara `private lateinit var auth: FirebaseAuth`, inicialízala en `onCreate()` y consulta la sesión desde `onStart()`.
4. Sigue la guía para crear `CursoFirebaseApp.kt`, conectar primero el inicio de sesión y después el registro. Añade el listener de Firebase para mostrar la sesión y permitir cerrarla.

Para ver las pantallas antes de ejecutar la app, abre `PantallasAuth.kt` y selecciona **Split** o **Design** en Android Studio.

La versión terminada está en [MainActivity.kt](MainActivity.kt) y [CursoFirebaseApp.kt](CursoFirebaseApp.kt). Ajusta el paquete de ambos al de tu app y conserva el tema de tu plantilla.

La interfaz es una adaptación del capítulo de Authentication de Mobile Dev by AristiDevs. [Código original del capítulo](https://github.com/ArisGuimera/Curso-Firebase-Lite/tree/027da4b4aaaec2fc080f0f28543f9be4180f5a87).
