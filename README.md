# BreakU

App de Kotlin Multiplatform (Android + iOS, Compose Multiplatform) que ayuda a los estudiantes a aprovechar sus
"brechas" (tiempo libre entre clases) con sugerencias de descanso según su estado de ánimo, actividades sociales y
eventos de la universidad.


> **Estado actual:** aplicación móvil en desarrollo (proyecto de clase). Incluye inicio de sesión con persistencia, Design System con modos claro, oscuro y alto contraste, textos en español e inglés con Loco (el idioma se cambia desde Perfil), notificaciones push mediante Firebase Cloud Messaging y sincronización offline-first entre Room y Firestore. La sección Social incorpora Realtime Database para actualizar participantes en tiempo real. La aplicación no incluye un mapa integrado.

## Documentación

| Tema | Archivo | Responsable |
|---|---|---|
| Idiomas con Loco | [docs/LOCO.md](./docs/LOCO.md) | Naza |
| Auditoría de diseño | [docs/DESIGN_AUDIT.md](./docs/DESIGN_AUDIT.md) | Naza |
| Firebase Analytics | [docs/ANALYTICS.md](./docs/ANALYTICS.md) | Celeste |
| Pruebas automatizadas | [docs/TESTS.md](./docs/TESTS.md) | Ariana |
| Etiquetas de prueba (testTag) | [docs/TESTTAGS.md](./docs/TESTTAGS.md) | Ariana |
| Animaciones | [docs/ANIMACIONES.md](./docs/ANIMACIONES.md) | Vale |
| Reglas de Firebase | [docs/FIREBASE_RULES.md](./docs/FIREBASE_RULES.md) | Majo |
| Ktor y errores tipados | [docs/KTOR.md](./docs/KTOR.md) | Majo |
| Revisión T10 | [docs/PRUEBAS_T10.md](./docs/PRUEBAS_T10.md) | Equipo |

Cada archivo lo completa su responsable al terminar su tarea.

## Pantallas

Barra inferior con 5 tabs: **Inicio, Sugerencias, Descubre, Social, Perfil**.

Figma (mockups): https://www.figma.com/design/dgSL4OC635xDxfrLcaIsSr/BreakU---Ariana-Pita?node-id=0-1

| Pantalla | Descripción |
|---|---|
| Login | Inicio de sesión y registro con Firebase Authentication |
| Inicio | Brecha real calculada con el horario del usuario y la hora actual, sugerencias que entran en la brecha |
| Mi horario | Calendario semanal: clases por día, brechas libres entre clases, agregar/eliminar clases y horario de ejemplo |
| Mood | Cuadrícula 2x2 para elegir cómo te sientes |
| Sugerencias | Lista filtrable por duración y categoría; "Start" abre el temporizador |
| Temporizador | Cuenta regresiva de la actividad con pausa, reanudar, terminar y repetir |
| Lugares | Buscador del campus con chips de categoría (se abre desde la lupa de Sugerencias) |
| Social | Actividades con "Unirse" en vivo (Realtime Database); "+" crea una actividad nueva |
| Descubre | Eventos con tabs Hoy / Esta semana / Clubs e imágenes con Coil |
| Detalle de evento | Imagen, fecha, lugar y descripción del evento |
| Perfil | Datos del usuario, acceso a Mi horario, notificaciones on/off, tema, idioma (Sistema, Español o English) y cerrar sesión |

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
    network/        ConnectivityObserver, cliente Ktor (`RemoteApi`) y errores de red
    time/           LocalTimeProvider (día y minuto local por plataforma)
  di/               DataModule, DomainModule, PresentationModule, SharedModules, KoinInit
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
  usuario vive solo en Room (tabla `class_sessions`, filtrada por `userId`). El historial de Mood se guarda en Room y se sincroniza con Firestore.
- **Base de datos**: `AppDatabase` versión 3 con `AutoMigration` (1 → 2 y 2 → 3). La versión 2 agrega la tabla `class_sessions` y las
  columnas `description` e `imageUrl` en `events`. La versión 3 agrega la tabla `mood_entries` (historial de Mood). El esquema exportado está en `shared/schemas/`.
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
| Relax | #E3F1FB | #1F6FB0 | #BFDDF4 |
| Social | #FFF6D9 | #F2B705 | #FDE6A0 |
| Energía | #E4F5EA | #147A52 | #BFE8D2 |

El azul marino `#1B3A78` es el color de marca.

## Cómo correr el proyecto

Requisitos: JDK 17+ (el que trae Android Studio sirve), Android SDK y, para iOS, Xcode en macOS.

- **Android**: abre el proyecto en Android Studio y ejecuta `androidApp`, o compila con:

  ```bash
  ./gradlew :androidApp:assembleDevDebug
  ```

- **Variantes (flavors)**: `dev` usa el id `ucb.edu.bo.dev` y `prod` usa `ucb.edu.bo`. Para desarrollar usa siempre `devDebug` (en Android Studio: Build Variants → `devDebug`).

- **Firebase y claves**: `google-services.json` está en `androidApp/`. Las claves privadas (`serviceAccountKey.json`, `*-adminsdk-*.json`) y `LOCO_API_KEY` nunca se suben al repositorio. La clave de Loco va en `C:\Users\<usuario>\.gradle\gradle.properties` (ver [docs/LOCO.md](./docs/LOCO.md)).
- **iOS**: abre la carpeta [iosApp](./iosApp) en Xcode y ejecútala desde ahí.

- **Tests**:

  ```bash
  ./gradlew :shared:testAndroidHostTest
  ```
## Notificaciones push (Firebase Cloud Messaging)

BreakU utiliza Firebase Cloud Messaging (FCM) para gestionar notificaciones dirigidas a los dispositivos de los usuarios.

El flujo implementado contempla el registro del token del dispositivo al iniciar sesión, su asociación con el usuario en Realtime Database y su eliminación al cerrar sesión.

Los tokens se almacenan en:

`device_tokens/{token}`

Cada registro contiene `userId`, `email` y `platform`.

### Backend de notificaciones

El backend está desarrollado con Node.js, Express y Firebase Admin SDK. Se encuentra en la carpeta `push-backend/`.

**Requisitos:**
- Node.js 18 o superior.
- Acceso al proyecto Firebase `breaku-ucb`.
- Credenciales de cuenta de servicio configuradas de forma local.

**Ejecución desde PowerShell:**

```powershell
cd push-backend
npm install
npm start
```

El servidor utiliza el puerto `3000` de forma predeterminada.

**Endpoints disponibles:**

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/health` | Comprueba el estado del servidor |
| POST | `/send` | Envía notificaciones a todos los dispositivos registrados |
| POST | `/send-to-user` | Envía notificaciones a un usuario específico |

Para consultar las instrucciones completas de configuración, credenciales, ejemplos de envío y demostraciones, revisar [push-backend/README.md](./push-backend/README.md).

**Seguridad:** las claves privadas de Firebase nunca deben incorporarse al repositorio. El backend admite `serviceAccountKey.json` excluido mediante `.gitignore` o la variable de entorno `GOOGLE_APPLICATION_CREDENTIALS`.

## Pruebas automatizadas

Se ejecutaron las pruebas del módulo compartido desde Windows mediante:

```powershell
.\gradlew :shared:testAndroidHostTest
```

**Resultados verificados:**

| Conjunto de pruebas | Ejecutadas | Fallidas |
|---|---:|---:|
| AnalyticsTrackerTest | 3 | 0 |
| AppConfigTest | 14 | 0 |
| AppErrorTest | 4 | 0 |
| CreateActivityTest | 3 | 0 |
| DesignSystemTest | 14 | 0 |
| EventDetailViewModelTest | 2 | 0 |
| EventLocalizationTest | 2 | 0 |
| FirestoreDocumentsTest | 7 | 0 |
| HomeMoodIntegrationTest | 11 | 0 |
| HomeSuggestionsTest | 2 | 0 |
| LanguageControllerTest | 6 | 0 |
| MoodAnalyticsTest | 2 | 0 |
| MoodEntryMapperTest | 3 | 0 |
| ParticipationTest | 9 | 0 |
| PlaceLocalizationTest | 2 | 0 |
| PlacesDuplicatesTest | 2 | 0 |
| PrioritizeSuggestionsUseCaseTest | 18 | 0 |
| PushTokenRepositoryTest | 11 | 0 |
| RegisterUseCaseTest | 7 | 0 |
| RemoteApiTest | 4 | 0 |
| SaveMoodUseCaseTest | 4 | 0 |
| ScheduleCalculatorTest | 8 | 0 |
| ScheduleUseCasesTest | 5 | 0 |
| SessionRepositoryTest | 4 | 0 |
| SharedCommonTest | 1 | 0 |
| SharedLogicAndroidHostTest | 1 | 0 |
| SignInAnalyticsTest | 1 | 0 |
| SocialAnalyticsTest | 3 | 0 |
| SocialRepositoryTest | 3 | 0 |
| SuggestionLocalizationTest | 5 | 0 |
| SuggestionsMoodIntegrationTest | 6 | 0 |
| SuggestionsStateTest | 6 | 0 |
| SyncEngineTest | 10 | 0 |
| TimerStateTest | 2 | 0 |
| WelcomeMessageTest | 2 | 0 |
| **Total** | **187** | **0** |

La ejecución finalizó con `BUILD SUCCESSFUL`, sin fallos reportados en los archivos XML de resultados.

**Limitación:** la prueba específica de iOS no se ejecutó porque el entorno utilizado es Windows. Las pruebas del simulador iOS requieren macOS.

## Estado de verificación

Se verificó que el proyecto Android compila y que la variante `devDebug` puede instalarse y abrirse en un emulador Pixel 8.

Las pruebas automatizadas Android finalizaron correctamente. Las pruebas funcionales completas de Firebase, notificaciones en ambos estados de la aplicación y sincronización entre dos dispositivos requieren verificación adicional.

La configuración específica y los procedimientos detallados del backend se encuentran en su documentación independiente.

## Compatibilidad con iOS

BreakU está desarrollado con Kotlin Multiplatform y contempla compatibilidad con Android e iOS.

El proyecto incluye implementaciones específicas de iOS para:

- Inicialización de dependencias mediante Koin.
- Persistencia de sesión mediante UserDefaults.
- Almacenamiento de preferencias del tema visual.
- Configuración de la base de datos Room.
- Proveedor de tokens de notificaciones.
- Funciones específicas de plataforma.

Las declaraciones `expect` de `getPlatform()` y `platformModule()` cuentan con sus implementaciones `actual` correspondientes para Android e iOS. El constructor de Room utiliza generación de código.

**Limitaciones conocidas:**

- No se ejecutaron pruebas del simulador iOS porque el entorno de desarrollo utilizado es Windows.
- La compilación de iOS no ha sido verificada.
- La guía del equipo documenta un problema pendiente relacionado con `GlobalContext` en la inicialización de Koin.
- La resolución de este problema fue pospuesta por indicación del docente.

La versión Android fue compilada y ejecutada correctamente en un emulador Pixel 8.

## Seguridad de Firebase

Las reglas de Firestore y Realtime Database viven en la carpeta `firebase/` y se publican a mano en Firebase Console. Limitan el acceso por ruta, forma y tamaño de los datos. El detalle de cada regla, y por qué se exige o no `request.auth`, está en [docs/FIREBASE_RULES.md](./docs/FIREBASE_RULES.md).

El aviso de reglas públicas que muestra Firebase Console es esperado mientras el inicio de sesión no use Firebase Authentication. Ese archivo es el que se actualiza cuando cambien las reglas.

## Equipo y responsabilidades

| Persona | Responsabilidad |
|---|---|
| Naza | Tokens del Design System, Loco (idiomas), auditoría de diseño, README |
| Ariana | Login, Social, Mi horario, pruebas Appium y documentación de pruebas |
| Majo | Red y errores tipados (Ktor), datos de Mood, Descubre, Lugares, Push, reglas de Firebase |
| Celeste | Analytics, Inicio, Sugerencias, Perfil, pantalla de Mood, sincronización en segundo plano |
| Vale | Animaciones, componentes del Design System, navegación, splash |

Los cambios van por Pull Request a `main` y los revisa otra persona del grupo.
