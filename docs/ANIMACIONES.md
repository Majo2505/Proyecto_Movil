# Animaciones de BreakU

## 1. Introducción

BreakU incorpora animaciones reutilizables desarrolladas con Jetpack Compose Multiplatform para mejorar la experiencia de usuario y mantener la consistencia visual de la aplicación.

Los componentes se encuentran en:

`shared/src/commonMain/kotlin/ucb/edu/bo/core/designsystem/animation/`

Las animaciones utilizan los colores y dimensiones del sistema de diseño BreakUTheme.

## 2. Biblioteca de componentes animados

### 2.1. Shimmer

Archivo: `Shimmer.kt`

Genera un efecto de brillo mediante rememberInfiniteTransition y Brush.linearGradient. Utiliza los colores surface y surfaceVariant del tema.

Ejemplo:

```kotlin
Box(
    modifier = Modifier
        .fillMaxWidth()
        .height(16.dp)
        .shimmer()
)
```

También se puede obtener el pincel animado mediante:

```kotlin
val brush = rememberShimmerBrush()
```

Uso recomendado: elementos que se encuentran esperando datos.

### 2.2. SkeletonList

Archivo: `SkeletonList.kt`

Representa temporalmente el contenido de una lista mientras se recuperan los datos. Utiliza BreakUCard para mantener la forma y el espaciado del sistema de diseño.

Ejemplo:

```kotlin
SkeletonList(count = 4)
```

Para mostrar una sola tarjeta:

```kotlin
SkeletonCard()
```

Integración: LoadingView.

### 2.3. PressableScale

Archivo: `PressableScale.kt`

Reduce ligeramente el tamaño de un componente mientras el usuario lo presiona y recupera su tamaño mediante una animación spring.

Ejemplo:

```kotlin
val interactionSource = remember {
    MutableInteractionSource()
}

Button(
    onClick = { },
    interactionSource = interactionSource,
    modifier = Modifier.pressScale(interactionSource)
) {
    Text("Continuar")
}
```

El valor predeterminado de pressedScale es 0.95f.

Integración: PrimaryButton y SmallButton.

### 2.4. StaggeredItem

Archivo: `StaggeredItem.kt`

Permite mostrar elementos progresivamente mediante AnimatedVisibility, fadeIn y slideInVertically.

Ejemplo:

```kotlin
Column {
    items.forEachIndexed { index, item ->
        StaggeredItem(index = index) {
            Text(item)
        }
    }
}
```

El retraso es de 60 ms por índice para los primeros diez elementos. Los elementos posteriores aparecen sin retraso escalonado.

Uso recomendado: listas de sugerencias, actividades y eventos.

### 2.5. ExpandableCard

Archivo: `ExpandableCard.kt`

Permite expandir y contraer el contenido de una tarjeta utilizando animateContentSize. La flecha gira 180 grados cuando la tarjeta se encuentra expandida.

Ejemplo:

```kotlin
var expanded by remember {
    mutableStateOf(false)
}

ExpandableCard(
    title = "Detalles",
    expanded = expanded,
    onToggle = { expanded = !expanded }
) {
    Text("Información adicional")
}
```

Uso recomendado: detalles de actividades, horarios e información complementaria.

### 2.6. AnimatedCounter

Archivo: `AnimatedCounter.kt`

Anima los cambios de un valor numérico mediante AnimatedContent. La dirección del desplazamiento depende de si el número aumenta o disminuye.

Ejemplo:

```kotlin
AnimatedCounter(count = 25)
```

Uso recomendado: estadísticas, minutos disponibles y cantidades de actividades.

### 2.7. AnimatedProgressRing

Archivo: `AnimatedProgressRing.kt`

Representa el progreso mediante un anillo dibujado con Canvas y drawArc. La transición del progreso tiene una duración de 800 ms.

Ejemplo:

```kotlin
AnimatedProgressRing(progress = 0.75f)
```

El progreso se encuentra entre 0f y 1f.

Los parámetros size y strokeWidth permiten modificar las dimensiones del componente.

Uso recomendado: progreso de actividades, estadísticas y temporizadores.

### 2.8. AnimatedHeart

Archivo: `AnimatedHeart.kt`

Representa el estado de selección de un favorito mediante una transición de color y una animación de escala con rebote.

Ejemplo:

```kotlin
var selected by remember {
    mutableStateOf(false)
}

AnimatedHeart(
    selected = selected,
    onClick = { selected = !selected },
    contentDescription = "Favorito"
)
```

Uso recomendado: actividades y eventos favoritos.

### 2.9. OfflineWifiIcon

Archivo: `OfflineWifiIcon.kt`

Representa la ausencia de conexión mediante arcos dibujados con Canvas y una animación periódica de opacidad.

Ejemplo:

```kotlin
OfflineWifiIcon(
    modifier = Modifier.size(20.dp)
)
```

Integración: OfflineBanner.

### 2.10. EmptyView

Archivo: `components/StateViews.kt`

Representa un estado vacío mediante un icono, un mensaje centrado y un botón opcional.

Ejemplo:

```kotlin
EmptyView(
    message = "No hay actividades disponibles",
    actionText = "Actualizar",
    onAction = { }
)
```

Se conserva la firma original para mantener la compatibilidad con las pantallas existentes.

EmptyView es un componente visual de estado vacío y no ejecuta una animación propia.

## 3. Transiciones de navegación

Archivo: `core/navigation/AppNavHost.kt`

Las transiciones se configuran mediante los parámetros enterTransition, exitTransition, popEnterTransition y popExitTransition del NavHost.

| Navegación | Transición | Duración |
|---|---|---|
| Avanzar | Desplazamiento desde la derecha y fade | 400 ms |
| Regresar | Desplazamiento inverso y fade | 400 ms |
| Pestañas principales | Crossfade | 200 ms |
| Login a Home | Fade y escala | 400 ms |

Estas transiciones conservan las rutas y callbacks existentes.

## 4. Splash animado

El splash utiliza la biblioteca AndroidX Core SplashScreen.

Dependencia:

```kotlin
implementation("androidx.core:core-splashscreen:1.0.1")
```

Configuración:

- Fondo institucional: #1B3A78.
- Icono: breaku_splash_logo.
- Logo vectorial con fondo amarillo #F2B705 y símbolo azul #1B3A78.
- Instalación mediante installSplashScreen antes de super.onCreate.
- Recuperación de la sesión persistida.
- Animación de salida mediante fade y escala de 1.05f.
- Duración de salida: 350 ms.

El splash mantiene la misma identidad visual independientemente del tema seleccionado en la aplicación.

No se introduce un retraso artificial durante el inicio.

El splash corresponde específicamente a Android. Su visualización fue comprobada en un dispositivo físico Samsung.

## 5. Integración en componentes base

| Componente | Mejora |
|---|---|
| PrimaryButton | Escala al presionar y altura mínima adaptable |
| SmallButton | Escala al presionar |
| LoadingView | SkeletonList con shimmer |
| ErrorView | Icono de error y botón de reintento |
| EmptyView | Icono, mensaje y acción opcional |
| OfflineBanner | Icono Wifi animado |
| BottomBar | Etiquetas de una línea con ellipsis |

Se mantienen las firmas públicas existentes y los testTags.

## 6. Uso recomendado por pantalla

| Pantalla | Componentes recomendados |
|---|---|
| Home | SkeletonList, StaggeredItem, AnimatedCounter |
| Suggestions | SkeletonList, StaggeredItem, AnimatedHeart |
| Discover | StaggeredItem, ExpandableCard, AnimatedHeart |
| Timer | AnimatedCounter, AnimatedProgressRing |
| Schedule | ExpandableCard, EmptyView |
| Profile | AnimatedCounter, AnimatedProgressRing |
| Login | PrimaryButton y transición hacia Home |
| Pantallas sin conexión | OfflineBanner y OfflineWifiIcon |

Esta tabla representa recomendaciones de integración. No implica que todos los componentes ya estén incorporados individualmente en estas pantallas.

## 7. Accesibilidad

Las animaciones deben complementar la información visual y no ser la única manera de comunicar un estado.

Consideraciones:

- Mantener los colores del sistema de diseño.
- Comprobar los temas claro, oscuro y de alto contraste.
- Conservar los testTags existentes.
- Utilizar descripciones accesibles en iconos interactivos.
- Evitar retrasos innecesarios.
- Comprobar el comportamiento con tamaños grandes de texto.
- Respetar las preferencias de reducción de movimiento cuando sea posible.
- Verificar los insets con navegación por gestos y tres botones.

Las animaciones infinitas requieren una comprobación específica cuando el usuario desactiva o reduce las animaciones del sistema. No se ha incorporado un controlador global de reducción de movimiento.

## 8. Verificación

Comandos de compilación:

```powershell
.\gradlew :shared:generateResourceAccessorsForCommonMain :shared:compileCommonMainKotlinMetadata
.\gradlew :androidApp:assembleDevDebug
.\gradlew :androidApp:assembleProdDebug
```

### Pruebas visuales realizadas

Las pruebas se realizaron en un dispositivo físico Android Samsung.

| Componente | Resultado |
|---|---|
| PressableScale | Reducción y recuperación del tamaño del botón verificadas. |
| SkeletonList | Visualización de tarjetas durante la carga verificada. |
| Shimmer | Componente presente durante el estado de carga. |
| StaggeredItem | Aparición progresiva de elementos verificada. |
| ExpandableCard | Expansión, contracción y rotación de flecha verificadas. |
| AnimatedCounter | Cambios animados del valor numérico verificados. |
| AnimatedProgressRing | Incremento y reinicio del progreso verificados. |
| AnimatedHeart | Cambio de estado y color verificados. |
| OfflineWifiIcon | Visualización del aviso de desconexión verificada. |
| Splash | Visualización del nuevo logo institucional verificada. |
| Transiciones de navegación | Funcionamiento comprobado; fluidez pendiente de validación adicional. |
| Navegación por gestos | Sin superposición con las barras del sistema. |
| Navegación por tres botones | Contenido visible; contraste de iconos del sistema pendiente en tema claro. |

### Evidencias

Se realizaron grabaciones de pantalla para comprobar los componentes animados.

Para StaggeredItem, ExpandableCard, AnimatedCounter, AnimatedProgressRing y AnimatedHeart se utilizó una pantalla temporal de pruebas, posteriormente retirada del proyecto.

También se obtuvieron capturas del estado sin conexión y del funcionamiento de la aplicación en un dispositivo físico.

### Verificaciones pendientes

- Validar la fluidez de las transiciones en otro dispositivo.
- Comprobar el contraste de las barras del sistema en tema claro en otro dispositivo.
- Verificar tamaños grandes de texto.
- Comprobar las preferencias de reducción de movimiento.
- Completar las grabaciones individuales de 10 a 15 segundos por animación.
- Verificar el splash con y sin sesión persistida en la versión definitiva.

La compilación correcta no sustituye las pruebas visuales y funcionales.