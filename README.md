# BreakU

App de Kotlin Multiplatform (Android + iOS, Compose Multiplatform) que ayuda a los estudiantes a aprovechar sus
"brechas" (tiempo libre entre clases) con sugerencias de descanso según su estado de ánimo, actividades sociales y
eventos de la universidad.

> Estado actual: proyecto de clase. Los datos viven en Room y se sincronizan con Firebase; **no incluye mapa**.

## Pantallas

Barra inferior con 5 tabs: **Inicio, Sugerencias, Descubre, Social, Perfil**.

| Pantalla | Descripción |
|---|---|
| Login | Inicio de sesión simulado (correo válido y clave de 6+ caracteres) |
| Inicio | Brecha real calculada con el horario del usuario y la hora actual, sugerencias que entran en la brecha |
| Mi horario | Calendario semanal: clases por día, brechas libres entre clases, agregar/eliminar clases y horario de ejemplo |
| Mood | Cuadrícula 2x2 para elegir cómo te sientes |
| Sugerencias | Lista filtrable por duración y categoría; "Start" abre el temporizador |
| Temporizador | Cuenta regresiva de la actividad con pausa, reanudar, terminar y repetir |
| Lugares | Buscador del campus con chips de categoría (se abre desde la lupa de Sugerencias) |
| Social | Actividades con "Unirse" en vivo (Realtime Database); "+" crea una actividad nueva |
| Descubre | Eventos con tabs Hoy / Esta semana / Clubs e imágenes con Coil |
| Detalle de evento | Imagen, fecha, lugar y descripción del evento |
| Perfil | Datos del usuario, acceso a Mi horario, notificaciones on/off, tema y cerrar sesión |

Todas las listas muestran estado de carga, vacío, error con "Reintentar" y un aviso cuando no hay conexión (los
datos guardados en Room se siguen mostrando y al volver la red se sincroniza solo).

## Stack

Kotlin 2.4, AGP 9.1, Compose Multiplatform 1.12, Material3, Koin 4.2 (core, compose, compose-viewmodel),
Navigation Compose 2.9 (rutas tipadas con kotlinx-serialization), Room3, GitLive Firebase y Coil 3 para las imágenes.

Targets iOS: `iosArm64` e `iosSimulatorArm64` (framework estático `Shared`).

## Arquitectura

```
shared/src/commonMain/kotlin/ucb/edu/bo/
  core/
    designsystem/   Color, Theme, Type, Category + componentes reutilizables
    navigation/     NavRoute (sealed, @Serializable), AppNavHost, barra inferior
    database/       AppDatabase (Room3, expect/actual por plataforma)
    sync/           SyncEngine y almacenes local/remoto (Room, Firestore)
  di/               DataModule, DomainModule, PresentationModule, SharedModules, KoinInit
    network/        ConnectivityObserver (Android: ConnectivityManager, iOS: stub)
    time/           LocalTimeProvider (día y minuto local por plataforma)
  <feature>/        home, schedule, mood, suggestions, places, social, discover, profile
    data/           entity, dao, datasource (Room y Firestore), mapper, seed y repository impl
    domain/         model, repository (interfaz), usecase (operator fun invoke)
    presentation/   State, Event, Effect, ViewModel, Screen
```

- **MVI**: `State` inmutable expuesto como `StateFlow`; `Event` y `Effect` son `sealed interface`; el ViewModel recibe
  `emitEvent()`.
- **Navegación por Effect**: el ViewModel nunca conoce el `NavController`; la pantalla recibe callbacks desde
  `AppNavHost`.
- **Koin**: `single<Interfaz> { Impl }` en data, `singleOf` en domain, `viewModelOf` en presentation. Cada ViewModel se
  obtiene con `koinViewModel()`.
- **Datos**: Sugerencias, Lugares, Descubre y Social leen de Room y se sincronizan con Firestore. El horario del
  usuario vive solo en Room (tabla `class_sessions`, filtrada por `userId`). Mood sigue con datasource mock.
- **Base de datos**: `AppDatabase` versión 2 con `AutoMigration(1 → 2)`: agrega la tabla `class_sessions` y las
  columnas `description` e `imageUrl` en `events`. El esquema exportado está en `shared/schemas/`.
- **Inicialización de Koin**: `initKoinAndroid()` en `MainApplication.onCreate()` e `initKoinIos()` dentro de
  `MainViewController()` antes de crear la UI.

### Sincronización Room ↔ Firestore

Estrategia offline-first. Cada registro tiene un `id` único y un `updatedAt` (epoch en milisegundos).

```
   UI / ViewModel
        |  lee siempre de Room
        v
   Repository ──── SyncEngine
        |              |
        v              v
     Room  <──────>  Firestore
   (fuente local)   (nube, una colección por feature)
```

- **Lectura**: siempre desde Room. Si Room está vacío se siembra con los datos iniciales de cada feature.
- **Escritura**: primero Room y después Firestore con un timeout de 5 s, sin bloquear. Si falla la red, el dato queda en Room.
- **`sync()`**: baja de Firestore lo que falta en Room o es más nuevo, y sube a Firestore lo que falta o es más nuevo en
  Room. En conflicto gana el `updatedAt` más reciente; con el mismo `updatedAt` no se escribe nada. Nunca lanza
  excepciones hacia la UI y sin internet termina sin tocar los datos locales.
- **Cuándo corre**: al iniciar la app y al abrir cada pantalla (`SyncAllUseCase`).
- **Social en tiempo real**: los datos de la actividad (título, lugar, etc.) siguen el flujo Room ↔ Firestore. Los
  participantes viven en Realtime Database, en el nodo `activities_live/{activityId}/participants/{userKey} = true`
  (`userKey` es el id del usuario con los caracteres no permitidos escapados). "Unirse" y "Salir" escriben solo ese
  nodo, y el contador y el botón "Unido" se actualizan en vivo en todos los dispositivos: personas = contador base de
  la actividad + participantes del nodo. Sin red o con error, la pantalla muestra los datos de Room.
- **Datos iniciales en Firestore**: `push-backend/seed.js` crea los documentos que falten (ver `push-backend/README.md`).

### Paleta (colores UCB)

| Categoría | Claro | Principal | Tinte |
|---|---|---|---|
| Estudio | #E6EBF5 | #1B3A78 | #C5D2EC |
| Relax | #E3F1FB | #3F8FD2 | #BFDDF4 |
| Social | #FFF6D9 | #F2B705 | #FDE6A0 |
| Energía | #E4F5EA | #1E9E6A | #BFE8D2 |

El azul marino `#1B3A78` es el color de marca.

## Cómo correr el proyecto

Requisitos: JDK 17+ (el que trae Android Studio sirve), Android SDK y, para iOS, Xcode en macOS.

- **Android**: abre el proyecto en Android Studio y ejecuta `androidApp`, o compila con:

  ```bash
  ./gradlew :androidApp:assembleDevDebug
  ```

- **iOS**: abre la carpeta [iosApp](./iosApp) en Xcode y ejecútala desde ahí.

- **Tests**:

  ```bash
  ./gradlew :shared:testAndroidHostTest
  ```
