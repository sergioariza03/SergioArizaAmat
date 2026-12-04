# Práctica 1: Estado y preferencias (Training)

Aplicación `Training` (paquete `es.ua.eps.training`), un cuaderno de entrenamiento para apuntar las series del gimnasio. Está hecha con vistas (no Compose), en Kotlin, con view binding (variable `bindings`) y API mínima 24.

## Qué he hecho

**Ejercicio 1. Proyecto.** He creado el proyecto con la plantilla Empty Views Activity, he renombrado la actividad a `WorkoutActivity` (layout `activity_workout.xml`), he activado `viewBinding` y he declarado `lifecycle-viewmodel` 2.11.0.

**Ejercicio 2. Sesión en curso.** `SessionViewModel` guarda en su `SavedStateHandle` el número de series y la última serie (ejercicio, repeticiones y peso). El formulario valida el ejercicio y las repeticiones, y el peso es opcional y acepta coma o punto (`android:digits` y `replace(',', '.')`). El texto de la última serie usa un `plurals` para "1 repetición" / "8 repeticiones" y `NumberFormat` para el peso. Si se pasa del objetivo se ve "5/4" y la barra se queda llena.

**Ejercicio 3. Perfil.** `ProfileActivity` se abre desde el icono de la barra superior. Guarda nombre, objetivo (1 a 50) y peso corporal en `SharedPreferences` (`training_prefs`). El peso se cifra con una clave del Android Keystore usando `SecretCipher` (AES/GCM). El nombre del fichero y las claves están en un solo sitio, el objeto `TrainingPrefs`. Los campos solo se cargan si `savedInstanceState == null`, para no perder lo escrito al girar.

**Ejercicio 4. Terminar sesión.** El botón guarda la fecha (`Long`) y el número de series, pone la sesión a 0 y muestra un `Snackbar`. Sin series no guarda nada y avisa. La pantalla principal se actualiza sola con un `OnSharedPreferenceChangeListener`, tanto al terminar la sesión como al volver del perfil.

**Mejora opcional.** He añadido `res/layout-land/activity_workout.xml` con dos columnas (saludo y sesión a la izquierda, formulario a la derecha). Tiene los mismos ids que el layout vertical.

**Diseño.** He cambiado el tema a uno oscuro con naranja como color de acento, con esquinas redondeadas en tarjetas, botones y campos. Está en `themes.xml` y `colors.xml`.

## Decisiones

- Los datos de la sesión en curso van en el `SavedStateHandle` y no en las vistas, así sobreviven al giro y a la muerte del proceso. Los `EditText` tienen `android:id`, por eso conservan su texto solos.
- El peso se guarda como `Double?` y vale `null` si la serie no tiene peso.
- El listener va en una propiedad de la actividad, se registra en `onCreate()` y se da de baja en `onDestroy()`. Repinta con cualquier clave, así también cubre `clear()` (clave `null`).
- Uso `java.text.DateFormat`, no el de `android.text.format`, porque este último no tiene `getDateTimeInstance()`.
- No uso `EncryptedSharedPreferences` porque está deprecada.

## Problemas y cómo los resolví

1. **La pantalla no cambiaba al pulsar "Serie hecha" hasta que giraba el móvil.** Faltaba llamar a `render()` al final de `onAddset()`. El ViewModel guardaba el dato, pero nadie repintaba las vistas. Al girar se recreaba la actividad y `render()` se llamaba desde `onCreate()`.
2. **El peso con coma daba error.** Había escrito `replace(',', ',')` en vez de `replace(',', '.')`, y `toDoubleOrNull()` solo entiende el punto.
3. **La barra de progreso no se veía llena.** La cambié a `setProgressCompat(valor, false)` para que se pinte al momento, y en el XML puse grosor y color del indicador.
4. **`Unresolved reference 'sets_progress'`.** Faltaba el texto en `strings.xml`.
5. **El Manifest daba error.** Seguía declarada `MainActivity` (ya renombrada) y el `intent-filter` estaba fuera de la etiqueta de `WorkoutActivity`, porque la había cerrado con `/>`.
6. **`adb` no se reconocía en la terminal de Android Studio (PowerShell).** Usé la ruta completa a `platform-tools\adb.exe` y un `Set-Alias adb ...`.
7. **No se generaba `ActivityProfileBinding`** y fallaba todo lo que dependía de ella (también el raro error de `File.root`). El layout no estaba bien creado. Borré `ProfileActivity` y el layout y los volví a crear con el asistente New > Activity, que crea clase, layout y entrada del Manifest a la vez.
8. **La barra superior se tapaba con la barra de estado del móvil.** Añadí un `setOnApplyWindowInsetsListener` en la vista raíz de las dos actividades para dejar el padding de las barras del sistema.
9. **El contenedor del perfil perdía lo escrito al girar** si se volvía a cargar lo guardado. Se soluciona cargando solo cuando `savedInstanceState == null`.

## Pruebas

- **Formulario:** sin ejercicio o con 0 repeticiones no suma y marca error. Peso `42,5,1` da error en el peso. Sin peso se ve "Dominadas, 8 repeticiones". Con 1 repetición sale en singular. Con 5 series sale "5/4".
- **Giro:** con series hechas y texto escrito, todo se mantiene.
- **Muerte del proceso:** Inicio, `adb shell pidof es.ua.eps.training`, `adb shell am kill --user current es.ua.eps.training` (después `pidof` no devuelve nada) y vuelta desde Recientes. El resumen sigue igual y `pidof` da un número distinto.
- **Propiedad normal en lugar de `SavedStateHandle`:** tras `am kill` el contador vuelve a 0. Los campos de texto sí se conservan, porque eso lo guardan las vistas.
- **Atrás y Recientes:** con Atrás (API 31 o superior) la app pasa a segundo plano y la sesión sigue. Al cerrarla desde Recientes la sesión se pierde, pero el perfil y la última sesión siguen guardados.
- **Perfil:** objetivo vacío, 0 o 51 da error. Al volver del perfil el saludo y el objetivo cambian sin reabrir la app.
- **Fichero de preferencias:** en el Device Explorer, `training_prefs.xml` muestra `name`, `goal_sets`, `last_session_date` y `last_session_sets` a la vista, y `body_weight` cifrado.

## Lo que he aprendido

Cada dato tiene que ir en el sitio que aguanta lo que le va a pasar: las vistas guardan los campos con id, el `SavedStateHandle` guarda el estado de la pantalla aunque muera el proceso, y las `SharedPreferences` guardan lo que debe seguir al cerrar la app desde Recientes. También que un dato sensible no se guarda en texto plano, y que Base64 no es cifrado.
