# BreakU

App de Kotlin Multiplatform (Android + iOS, Compose Multiplatform) que ayuda a los estudiantes a aprovechar sus
"brechas" (tiempo libre entre clases) con sugerencias de descanso según su estado de ánimo, actividades sociales y
eventos de la universidad.

> **Estado actual:** aplicación móvil en desarrollo. Incluye inicio de sesión con persistencia, Design System con modos claro, oscuro y alto contraste, notificaciones push mediante Firebase Cloud Messaging y sincronización offline-first entre Room y Firestore. La sección Social incorpora Realtime Database para actualizar participantes en tiempo real. Inicio y Mood todavía utilizan datos mock en algunas funcionalidades. La aplicación no incluye un mapa integrado.
## Pantallas

Barra inferior con 5 tabs: **Inicio, Sugerencias, Descubre, Social, Perfil**.

| Pantalla | Descripción | Estado |
|---|---|---|
| Login | Inicio de sesión simulado con validación de correo y contraseña. La sesión se conserva al reiniciar la aplicación. | Implementada (T2) |
| Inicio | Muestra la brecha actual, categorías de estado de ánimo y sugerencias. | Implementada; calendario completo pendiente |
| Mood | Permite seleccionar el estado de ánimo entre cuatro opciones. | Implementada; utiliza datos mock |
| Sugerencias | Muestra actividades filtrables por duración y categoría, con datos locales y sincronización con Firestore. | Implementada (T5); botón Start pendiente |
| Lugares | Permite explorar lugares del campus con filtros y búsqueda. Utiliza Room y Firestore. | Implementada (T5) |
| Social | Muestra actividades y permite unirse o salir. Los participantes se actualizan en tiempo real mediante Realtime Database. | Implementada (T6); creación de actividades pendiente |
| Descubre | Presenta eventos y actividades de la universidad mediante Room y Firestore. | Implementada (T5); detalles completos pendientes |
| Perfil | Permite consultar la sesión, cambiar el tema visual y cerrar sesión. | Implementada (T2 y T3); otras opciones de perfil pendientes |

## Stack

Kotlin 2.4, AGP 9.1, Compose Multiplatform 1.12, Material3, Koin 4.2 (core, compose, compose-viewmodel),
Navigation Compose 2.9 (rutas tipadas con kotlinx-serialization). Ktor y Coil quedan configurados pero aún no se usan.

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
  <feature>/        home, mood, suggestions, places, social, discover, profile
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
- **Datos**: Sugerencias, Lugares, Descubre y Social leen de Room y se sincronizan con Firestore; Inicio y Mood siguen
  con datasource mock.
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
| DesignSystemTest | 13 | 0 |
| FirestoreDocumentsTest | 7 | 0 |
| SyncEngineTest | 10 | 0 |
| PushTokenRepositoryTest | 9 | 0 |
| SessionRepositoryTest | 4 | 0 |
| ParticipationTest | 9 | 0 |
| SocialRepositoryTest | 3 | 0 |
| SharedCommonTest | 1 | 0 |
| SharedLogicAndroidHostTest | 1 | 0 |
| **Total** | **57** | **0** |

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

## Revisión de seguridad de Firebase

Se revisaron las reglas configuradas en el proyecto Firebase `breaku-ucb`.

| Servicio | Configuración observada | Evaluación |
|---|---|---|
| Cloud Firestore | `allow read, write: if true;` | Acceso público de lectura y escritura |
| Realtime Database | `".read": true`, `".write": true` | Acceso público de lectura y escritura |

Ninguna de las configuraciones revisadas contiene una fecha de vencimiento explícita.

**Riesgo identificado:** las reglas actuales permiten operaciones sin autenticación y no son adecuadas para producción.

**Acción pendiente:** definir e implementar reglas de seguridad restrictivas compatibles con la autenticación de la aplicación, previa coordinación con el equipo.

Durante esta revisión no se modificaron ni publicaron reglas.

### Seguridad de Firebase

Durante la revisión de T10 se verificó que Firestore y Realtime Database permiten actualmente lectura y escritura públicas para facilitar las pruebas del proyecto.

Esta configuración no es adecuada para producción. Queda pendiente implementar reglas de acceso más restrictivas, en coordinación con el equipo, antes de publicar la aplicación.