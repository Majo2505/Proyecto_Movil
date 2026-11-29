# Auditoría de diseño

Revisión del código de `shared/src/commonMain` (28 nov 2026). Solo se informa, no se tocó ninguna pantalla. Cada persona corrige lo suyo en su tarea de pulido.

Dueñas por carpeta: Vale (`core/designsystem/components`, `core/navigation`), Celeste (`home`, `suggestions`, `profile`, `mood/presentation`), Ariana (`signin`, `social`, `schedule`), Majo (`discover`, `places`, `push`, `mood/data`).

## Resultado general

| Revisión | Resultado |
|----------|-----------|
| `Color(0x…)`, `Color.White`, `Color.Black` fuera de los tokens | Ninguno |
| `fontSize` suelto en pantallas | Ninguno |
| Ícono deprecado `Icons.Filled.MenuBook` | 2 archivos |
| Espaciado que no es múltiplo de 4 dp | 7 líneas |
| Íconos con `contentDescription = null` por revisar | 8 líneas |
| Insets de barra superior | Solo en `AppNavHost` |
| `imePadding` (teclado) | Ninguno en el proyecto |
| Textos escritos en el código (para Loco) | 11 archivos |

## 1. Ícono deprecado

Cambiar a `Icons.AutoMirrored.Filled.MenuBook` (y su import).

| Archivo | Líneas | Dueña |
|---------|--------|-------|
| `core/designsystem/components/CategoryIcon.kt` | 13, 27 | Vale |
| `mood/presentation/MoodScreen.kt` | 22, 155 | Celeste |

## 2. Espaciado que no es múltiplo de 4

Regla: 4, 8, 12, 16, 24. Los íconos de 14 dp junto a un texto pasan a 16 dp.

| Archivo | Línea | Valor | Dueña |
|---------|-------|-------|-------|
| `core/designsystem/components/Cards.kt` | 51 | ícono `14.dp` | Vale |
| `core/designsystem/components/Cards.kt` | 59 | `spacedBy(2.dp)` | Vale |
| `core/designsystem/components/Chips.kt` | 42 | `horizontal = 14.dp, vertical = 6.dp` | Vale |
| `discover/presentation/EventDetailScreen.kt` | 88 | ícono `14.dp` | Majo |
| `social/presentation/SocialScreen.kt` | 128 | `padding(top = 6.dp)` | Ariana |
| `social/presentation/SocialScreen.kt` | 140 | ícono `14.dp` | Ariana |
| `suggestions/presentation/SuggestionsScreen.kt` | 126 | `spacedBy(6.dp)` | Celeste |

## 3. Íconos sin descripción

Si el ícono es un botón o comunica algo, necesita `contentDescription`. Si es decorativo, `null` está bien. Cada dueña revisa cuáles son cuáles. También hay íconos con el `null` escrito sin nombre (`Icon(Icons.Filled.Timer, null, …)`), que esta búsqueda no lista.

| Archivo | Líneas | Dueña |
|---------|--------|-------|
| `core/designsystem/components/StateViews.kt` | 90 | Vale |
| `discover/presentation/EventImage.kt` | 28 | Majo |
| `mood/presentation/MoodScreen.kt` | 144 | Celeste |
| `profile/presentation/ProfileScreen.kt` | 73, 93, 102, 112 | Celeste |
| `schedule/presentation/ScheduleScreen.kt` | 185 | Ariana |

## 4. Insets y teclado

- La barra de estado se maneja en `core/navigation/AppNavHost.kt:81` con `statusBarsPadding()`.
- No hay `navigationBarsPadding` ni `imePadding` en el proyecto.
- **Vale:** comprobar en el emulador, con navegación por gestos y por 3 botones, que nada queda debajo de la barra inferior del sistema.
- **Ariana:** los formularios de login, de agregar clase y de crear actividad deben subir cuando aparece el teclado. Probar y agregar `imePadding()` si el campo queda tapado.

## 5. Textos escritos en el código (para Loco)

Conteo mínimo de líneas con texto fijo. Hay más en otras formas de escribirlos.

| Archivo | Líneas | Dueña |
|---------|--------|-------|
| `schedule/presentation/ScheduleScreen.kt` | 11 | Ariana |
| `social/presentation/SocialScreen.kt` | 9 | Ariana |
| `suggestions/presentation/TimerScreen.kt` | 4 | Celeste |
| `profile/presentation/ProfileScreen.kt` | 4 | Celeste |
| `discover/presentation/EventDetailScreen.kt` | 3 | Majo |
| `signin/presentation/LoginScreen.kt` | 3 | Ariana |
| `suggestions/presentation/SuggestionsScreen.kt` | 2 | Celeste |
| `home/presentation/HomeScreen.kt` | 2 | Celeste |
| `mood/presentation/MoodScreen.kt` | 2 | Celeste |
| `core/designsystem/components/Cards.kt` | 1 | Vale |
| `core/designsystem/components/StateViews.kt` | 1 | Vale |

## 6. Observaciones vistas en el emulador

**Home (Celeste)**
- El saludo tiene errores de escritura y mayúsculas.
- "See All" aparece en inglés con el teléfono en español.
- "Elige tu mood" se ve como un enlace suelto.
- Las tarjetas de abajo quedan pegadas a la barra de navegación.

**Social (Ariana)**
- La lista se corta antes de llegar a la barra inferior.
- Dice "1 personas" (falta singular).
- La hora en amarillo es difícil de leer en modo claro. Si el color viene de un componente compartido, usar `onContainer` para el texto (Vale).

## 7. Avisos del compilador

| Archivo | Aviso | Dueña |
|---------|-------|-------|
| `social/data/repository/ParticipationRepositoryImpl.kt` (líneas 18 y 23) | `Expression is unused` | Ariana |
| `push/data/provider/PushTokenProvider.android.kt` (líneas 10 y 16) | API deprecada de Firebase | Majo |