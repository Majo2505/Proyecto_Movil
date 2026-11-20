# Manual de integración de Appium en una app Kotlin Multiplatform (Compose)

Este manual deja pruebas automáticas funcionando sobre tu app Android hecha con Kotlin Multiplatform y Compose. Está pensado para quien sabe usar Android Studio y ya tiene su app, pero no conoce Appium ni Python.

Cada paso dice qué archivo crear o modificar (con su ruta), muestra el código para copiar y termina con una forma de comprobar que funcionó. El código sale de la carpeta `appium-tests/` de BreakU. Las partes propias de BreakU se reemplazaron por marcadores.

## Marcadores que debes reemplazar

| Marcador | Qué poner | Dónde aparece |
|---|---|---|
| `[yourpackageid]` | El `applicationId` de tu app tal como está instalada (en BreakU: `ucb.edu.bo.dev`). Si tu build tiene sufijos, usa el que ves en `adb shell pm list packages`. | `config.py`, `MainActivity.kt`, comandos `adb` |
| `[yourMainActivity]` | Nombre completo de tu actividad principal, con el paquete (en BreakU: `ucb.edu.bo.MainActivity`). | `config.py` |
| `[yourTestTag]` | El `testTag` de un elemento que solo existe cuando la pantalla que esperas ya cargó (por ejemplo, un botón de la pantalla de inicio). | `conftest.py`, pruebas |
| `[yourEmailError]` | Texto exacto que tu app muestra cuando el correo es inválido. | prueba de login |
| `[yourPasswordError]` | Texto exacto que tu app muestra cuando la contraseña es corta. | prueba de login |
| `[yourUDID_B]` | El UDID de tu segundo dispositivo, el que muestra `adb devices` (paso 1.6). | receta 8.14 |
| `[yourLoginButtonText]` | El texto del botón de la pantalla de login, un texto que crece con la letra grande (en BreakU: `Iniciar sesión`). | receta 8.16 |

Los `testTag` `login_email`, `login_password`, `login_submit`, `login_error` y `login_toggle_password` son los de BreakU. Úsalos tal cual si pones esos mismos nombres en tu pantalla de login, o cámbialos por los tuyos en `pages/login_page.py` (paso 5). Las pantallas de BreakU (Social, Horario, Perfil, Sugerencias) aparecen solo como ejemplo.

## Estructura final

```text
appium-tests/
├── .gitignore
├── pytest.ini
├── requirements.txt
├── config.py
├── conftest.py
├── smoke_test.py
├── pages/
│   ├── base_page.py
│   ├── login_page.py
│   ├── bottom_bar.py            (receta 8.14, ejemplo de BreakU)
│   ├── profile_page.py          (receta 8.14, ejemplo de BreakU)
│   └── social_page.py           (receta 8.14, ejemplo de BreakU)
├── utils/
│   ├── adb.py
│   ├── media.py
│   └── pixels.py                (receta 8.10)
└── tests/
    ├── test_01_login_usuario.py
    ├── test_15_demo_fallo.py        (receta 8.15)
    ├── test_16_dos_dispositivos.py  (receta 8.14)
    └── test_18_accesibilidad.py     (receta 8.16)
```

## Entorno con el que se probó

Todo lo de este manual se ejecutó con estas versiones. Si usas otras, lo más probable es que funcione igual, pero ante un error comienza comparando versiones.

| Componente | Versión |
|---|---|
| Sistema operativo | Windows 11 Pro 25H2 |
| Android Studio | Quail 3 |
| Emulador | Pixel 9, Android 17 (`emulator-5554`) |
| Node.js | 24.13.0 |
| JDK | 21 |
| Python | 3.14.3 |
| `adb` | 1.0.41 |
| Appium (servidor) | 3.9.0 |
| Driver UiAutomator2 | 8.7.3 |
| Appium-Python-Client | 6.1.5 |
| pytest | 9.2.0 |
| pytest-html | 4.2.0 |
| Pillow | 12.3.0 |

Las pruebas se corrieron en el emulador, con un teléfono físico conectado al mismo tiempo. Por eso `config.py` fija el UDID del dispositivo: si hay más de uno conectado, Appium no sabe cuál usar.

## Qué se puede hacer con Appium y cómo se aplicó en BreakU

Appium controla la app desde fuera, como lo haría una persona: toca, escribe, desliza y mira qué aparece. Estas son las capacidades que se usaron y dónde está la receta de cada una.

| Capacidad | Para qué sirve | Cómo se aplicó en BreakU | Receta |
|---|---|---|---|
| Pruebas a nivel de usuario (login) | Recorrer un flujo completo como lo haría una persona | Login con casos válidos e inválidos: correo vacío, contraseña corta, contraseña con espacios | Paso 7 |
| Pruebas a nivel de interfaz | Comprobar que un botón cambia o que aparece una lista o tabla | Botón de mostrar/ocultar contraseña, mensajes de error, listas de cada pantalla | Pasos 5.6 y 7 |
| Scroll | Recorrer listas largas hasta encontrar un elemento | Búsqueda de elementos fuera de pantalla en las listas | 8.1 |
| Swipe | Deslizar horizontal o verticalmente | Gestos sobre pantallas y tarjetas | 8.2 |
| Mantener presionado | Pulsación larga | Elementos con acción de pulsación larga | 8.3 |
| Fling | Deslizamiento rápido con inercia | Listas con desplazamiento rápido | 8.4 |
| W3C Actions | Gestos a medida (arrastre con pausas) | Arrastre con puntero táctil | 8.5 |
| Girar la pantalla | Verificar que la app sobrevive al cambio de orientación | Vertical a horizontal y de vuelta | 8.6 |
| Segundo plano | Enviar la app al fondo y volver | Home, esperar y reactivar la app | 8.7 |
| Sin internet | Simular pérdida de conexión | Apagar wifi y datos y esperar el aviso de "Sin conexión" | 8.8 |
| Permisos | Consultar y cambiar permisos del sistema | Permiso de notificaciones (`POST_NOTIFICATIONS`) | 8.9 |
| Capturas de pantalla | Evidencia de cada prueba, y automática si algo falla | Capturas en `reports/` y comparación de colores con Pillow | 8.10 |
| Video | Grabar la sesión | Demo completa grabada en `.mp4` | 8.11 |
| Reporte HTML | Resultado legible de toda la corrida | `reports/report.html` con pytest-html | 8.12 |
| Marcadores de pytest | Correr solo un grupo de pruebas | `usuario`, `interfaz`, `dispositivo`, `demo` y otros | 8.13 |
| Dos dispositivos a la vez | Comprobar que lo que hace una persona en un dispositivo se ve en vivo en otro | Un emulador y un celular físico: uno se une a una actividad de Social y el contador del otro sube y baja | 8.14 |
| Prueba que falla a propósito, con captura en el reporte | Confirmar que la suite sabe detectar errores y que el reporte los muestra | Una prueba de login que espera un texto que no existe | 8.15 |
| Accesibilidad del sistema: modo oscuro, tamaño de letra y alto contraste | Comprobar que la app responde a los ajustes de accesibilidad de Android | Modo noche del sistema con el tema "Sistema", altura del texto con letra 1.0 y 1.5, y captura con alto contraste | 8.16 |
| Appium Inspector | Ver el árbol de elementos y sus `testTag` | Explorar la app y comprobar los `testTag` | Paso 9 |

Cada receta del paso 8 es independiente: copia solo las que necesites.

---

## Paso 1. Requisitos previos

Abre PowerShell y verifica cada uno. Si un comando no se reconoce, instala la herramienta y vuelve a abrir PowerShell.

### 1.1 Node.js

Appium corre sobre Node.js. Descarga la versión LTS desde https://nodejs.org y verifica:

```powershell
node --version
npm --version
```

Debe imprimir una versión (BreakU se probó con Node 24).

### 1.2 JDK

Android Studio trae uno. Verifica:

```powershell
java -version
```

Si no se reconoce, instala un JDK (BreakU se probó con JDK 21) y asegúrate de que `JAVA_HOME` apunte a él.

### 1.3 Python

```powershell
python --version
pip --version
```

Debe imprimir Python 3 (BreakU se probó con 3.14).

### 1.4 Android Studio, SDK y un emulador

En Android Studio abre **Device Manager** y crea un emulador (BreakU usa un Pixel 9). Arráncalo y espera a ver la pantalla de inicio de Android.

### 1.5 `ANDROID_HOME` y `adb` en el PATH

`adb` es la herramienta de línea de comandos para hablar con el emulador. Vive en `platform-tools` dentro del SDK. Por defecto en Windows el SDK está en `%LOCALAPPDATA%\Android\Sdk`.

Configura las variables para tu usuario (solo una vez):

```powershell
[Environment]::SetEnvironmentVariable("ANDROID_HOME", "$env:LOCALAPPDATA\Android\Sdk", "User")
$ruta = [Environment]::GetEnvironmentVariable("Path", "User")
[Environment]::SetEnvironmentVariable("Path", "$ruta;$env:LOCALAPPDATA\Android\Sdk\platform-tools", "User")
```

Cierra y vuelve a abrir PowerShell. Verifica:

```powershell
$env:ANDROID_HOME
adb version
adb devices
```

**Cómo saber que funcionó:** `adb devices` lista tu emulador con el estado `device`, por ejemplo:

```text
List of devices attached
emulator-5554   device
```

Anota ese nombre (`emulator-5554`): es el `UDID` de tu emulador. Si aparecen dos dispositivos (por ejemplo un teléfono físico), siempre tendrás que indicar cuál usar (ver paso 5.1).

Instala también tu app en el emulador (desde Android Studio con **Run** o con Gradle) y verifica que el paquete aparece:

```powershell
adb -s emulator-5554 shell pm list packages | Select-String "[yourpackageid]"
```

### 1.6 Preparar un celular físico (opcional)

Solo hace falta si quieres probar en un teléfono real, por ejemplo para la prueba con dos dispositivos (receta 8.14). Los nombres de los ajustes cambian según la marca; los de abajo son los de un Xiaomi/Redmi con MIUI, que es el más estricto.

1. Activa las **Opciones de desarrollador**: en Ajustes, abre "Acerca del teléfono" y toca 7 veces el número de compilación (o la versión de MIUI).
2. En **Opciones de desarrollador** activa **Depuración USB**.
3. En la misma pantalla activa **"Depuración USB (ajustes de seguridad)"** y **"Instalar vía USB"**. Sin ellos Appium falla con `SecurityException ... WRITE_SECURE_SETTINGS` o con `INSTALL_FAILED_USER_RESTRICTED`. Xiaomi puede pedir iniciar sesión con una cuenta Mi y tener una SIM.
4. Conecta el teléfono por USB y acepta el cuadro "¿Permitir depuración USB?" en su pantalla.
5. Saca su UDID con `adb devices`: es el texto de la primera columna de la fila del teléfono.

   ```powershell
   adb devices
   ```

   ```text
   List of devices attached
   emulator-5554     device
   [yourUDID_B]      device
   ```

   Si el estado dice `unauthorized`, acepta el cuadro del paso 4. Si dice `offline`, desconecta y vuelve a conectar el cable.
6. Activa **"Permanecer activo"** en Opciones de desarrollador (mantiene la pantalla encendida mientras carga), **desbloquea el teléfono** y déjalo en el inicio. Con la pantalla bloqueada la app no se ve y las pruebas no encuentran nada.
7. Instala tu app con los `testTag` (paso 4.3). Compila con Gradle desde la línea de comandos: el APK que deja Android Studio al pulsar Run solo trae las librerías del dispositivo que estaba usando (por ejemplo `x86_64` del emulador) y en el teléfono falla con `INSTALL_FAILED_NO_MATCHING_ABIS`. Con Gradle el APK incluye también ARM:

   ```powershell
   .\gradlew :androidApp:assembleDevDebug
   adb -s [yourUDID_B] install -r androidApp\build\outputs\apk\dev\debug\androidApp-dev-debug.apk
   ```

8. Las tres apps auxiliares de Appium (`io.appium.settings`, `io.appium.uiautomator2.server` y `io.appium.uiautomator2.server.test`) las instala Appium solo la primera vez que abre una sesión en el teléfono. Mira la pantalla del teléfono y acepta los cuadros de instalación que aparezcan. Para comprobarlo:

   ```powershell
   adb -s [yourUDID_B] shell pm list packages | Select-String appium
   ```

**Cómo saber que funcionó:** el comando anterior lista los tres paquetes y `adb -s [yourUDID_B] shell pm list packages | Select-String "[yourpackageid]"` muestra tu app. Si algo falla, mira el paso 10.

---

## Paso 2. Instalar Appium y el driver UiAutomator2

Appium es un servidor que recibe órdenes de las pruebas y las ejecuta en el dispositivo. El driver `uiautomator2` es el que sabe controlar Android.

```powershell
npm install -g appium
appium --version
appium driver install uiautomator2
appium driver list --installed
```

Verifica el entorno completo con el doctor del driver:

```powershell
appium driver doctor uiautomator2
```

**Cómo saber que funcionó:** `appium driver list --installed` muestra `uiautomator2` como instalado, y `appium driver doctor uiautomator2` marca con ✔ lo necesario (`ANDROID_HOME`, `JAVA_HOME`, `adb`). Los avisos opcionales (`bundletool`, `gstreamer`, `ffmpeg`) no hacen falta para este manual. Si aparece un ✖ en algo necesario, corrígelo antes de seguir.

BreakU se probó con Appium 3.9 y uiautomator2 8.7.

---

## Paso 3. Instalar las librerías de Python

Crea la carpeta `appium-tests/` en la raíz de tu proyecto (al lado de `build.gradle.kts`):

```powershell
mkdir appium-tests
cd appium-tests
```

### 3.1 Archivo `appium-tests/requirements.txt`

```text
Appium-Python-Client==6.1.5
pytest==9.2.0
pytest-html==4.2.0
Pillow==12.3.0
```

Qué hace cada una:

- `Appium-Python-Client`: la librería para hablar con el servidor Appium desde Python.
- `pytest`: el programa que descubre y corre las pruebas.
- `pytest-html`: genera el reporte HTML.
- `Pillow`: lee los píxeles de las capturas (se usa en las recetas de capturas).

### 3.2 Instalar

```powershell
pip install -r requirements.txt
```

**Cómo saber que funcionó:**

```powershell
python -m pytest --version
pip show Appium-Python-Client
```

Debe mostrar `pytest 9.2.0` y la versión `6.1.5` de la librería de Appium.

---

## Paso 4. Preparar la app: `testTag` y `testTagsAsResourceId`

### Por qué hace falta

Compose dibuja la interfaz sin vistas Android tradicionales. Appium no ve los elementos con un `id` como en las apps con XML. La solución es etiquetar los elementos con `Modifier.testTag("nombre")` y activar `testTagsAsResourceId`, que hace que cada `testTag` se publique como `resource-id`. Con eso Appium puede buscar `"nombre"`. Sin este paso, las pruebas tendrían que buscar por texto o por posición, y se rompen con cualquier cambio de idioma o de diseño.

No cambia la lógica de la app: solo agrega etiquetas y una propiedad de accesibilidad.

### 4.1 Modificar `androidApp/src/main/kotlin/[yourpackageid]/MainActivity.kt`

Estas son las únicas piezas que debes añadir a tu `MainActivity`:

1. Los imports `Modifier`, `ExperimentalComposeUiApi`, `Layout`, `semantics` y `testTagsAsResourceId`.
2. `@OptIn(ExperimentalComposeUiApi::class)` sobre `onCreate`.
3. Envolver tu contenido raíz (`App()`) en el `Layout` con `Modifier.semantics { testTagsAsResourceId = true }`.

Este es el archivo completo de BreakU. `ThemeController`, `NotificationHelper`, `resolveThemeMode` y `App()` son de BreakU: conserva lo tuyo y copia solo las piezas de arriba.

```kotlin
package [yourpackageid]

import android.Manifest
import android.graphics.Color
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import org.koin.android.ext.android.inject
import [yourpackageid].core.designsystem.DsThemeMode
import [yourpackageid].core.designsystem.ThemeController
import [yourpackageid].core.designsystem.resolveThemeMode
import [yourpackageid].push.NotificationHelper

class MainActivity : ComponentActivity() {

    private val themeController: ThemeController by inject()

    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        NotificationHelper.crearCanal(this)
        pedirPermisoNotificaciones()

        setContent {
            val mode by themeController.mode.collectAsState()
            val dark = resolveThemeMode(mode, systemInDarkTheme()) != DsThemeMode.LIGHT
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            Layout(
                content = { App() },
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) { measurables, constraints ->
                val placeables = measurables.map { it.measure(constraints) }
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeables.forEach { it.place(0, 0) }
                }
            }
        }
    }

    private fun systemInDarkTheme(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
```

> Se usa `Layout` y no `Box` porque en BreakU el módulo `androidApp` no tiene la dependencia `foundation`. Si en tu módulo sí la tienes, puedes escribir `Box(Modifier.semantics { testTagsAsResourceId = true }) { App() }`.

### 4.2 Poner un `testTag` en un Composable

Archivo de ejemplo en BreakU: `shared/src/commonMain/kotlin/ucb/edu/bo/signin/presentation/LoginScreen.kt`. En tu proyecto, el de tu pantalla de login.

Agrega el import:

```kotlin
import androidx.compose.ui.platform.testTag
```

Y añade `.testTag("...")` al `modifier` de cada elemento que las pruebas necesiten. Así quedaron en BreakU:

```kotlin
modifier = Modifier.fillMaxWidth().testTag("login_email"),
```

```kotlin
IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.testTag("login_toggle_password")) {
```

```kotlin
modifier = Modifier.fillMaxWidth().testTag("login_password"),
```

```kotlin
modifier = Modifier.fillMaxWidth().testTag("login_error"),
```

```kotlin
modifier = Modifier.padding(top = 8.dp).testTag("login_submit"),
```

Ponle una etiqueta también a un elemento de tu pantalla de inicio que solo exista después de iniciar sesión: esa es tu `[yourTestTag]` (en BreakU se usan las pestañas de la barra inferior: `tab_inicio`, `tab_perfil`, etc.).

Reglas prácticas:

- Un nombre por elemento, en minúsculas con guion bajo, y único en la pantalla. Para listas, agrega el id: `item_title_{id}`.
- Los diálogos (`AlertDialog`) abren otra ventana y **no heredan** el `resourceId`: ahí los campos se buscan por clase `android.widget.EditText` y los botones por su texto.
- Un botón de Compose expone su texto en un nodo hijo, no en el propio botón.

### 4.3 Compilar e instalar

Desde la raíz del proyecto (ajusta `assembleDevDebug` y la ruta del APK a tu variante):

```powershell
.\gradlew :androidApp:assembleDevDebug
adb -s emulator-5554 install -r androidApp\build\outputs\apk\dev\debug\androidApp-dev-debug.apk
```

**Cómo saber que funcionó:** el build termina con `BUILD SUCCESSFUL` y `adb` imprime `Success`. La verificación de que los `testTag` llegan a Appium se hace en el paso 7 (la prueba de login los usa) o con el Inspector (paso 9).

---

## Paso 5. Crear los archivos base de `appium-tests/`

Todos los archivos viven dentro de `appium-tests/`. Las carpetas `pages`, `utils` y `tests` se crean así:

```powershell
mkdir pages, utils, tests
```

No hacen falta archivos `__init__.py`: `pytest.ini` indica `pythonpath = .`.

### 5.1 `appium-tests/config.py`

Aquí vive toda la configuración. Cada valor se puede cambiar con una variable de entorno sin tocar el código.

```python
import os
import shutil
from pathlib import Path

UDID = os.getenv("UDID", "emulator-5554")
APP_PACKAGE = os.getenv("APP_PACKAGE", "[yourpackageid]")
APP_ACTIVITY = os.getenv("APP_ACTIVITY", "[yourMainActivity]")
APPIUM_URL = os.getenv("APPIUM_URL", "http://127.0.0.1:4723")

EXPLICIT_WAIT = float(os.getenv("EXPLICIT_WAIT", "15"))
COMMAND_TIMEOUT = int(os.getenv("COMMAND_TIMEOUT", "120"))
ADB_TIMEOUT = int(os.getenv("ADB_TIMEOUT", "30"))

TEST_EMAIL = os.getenv("TEST_EMAIL", "estudiante@ucb.edu.bo")
TEST_PASSWORD = os.getenv("TEST_PASSWORD", "prueba123")

REPORTS_DIR = Path(os.getenv("REPORTS_DIR", str(Path(__file__).parent / "reports")))
SCREENSHOTS_DIR = REPORTS_DIR / "screenshots"
VIDEOS_DIR = REPORTS_DIR / "videos"
NETWORK_WAIT = float(os.getenv("NETWORK_WAIT", "45"))


def adb_path():
    found = shutil.which("adb")
    if found:
        return found
    roots = [os.getenv("ANDROID_HOME"), os.getenv("ANDROID_SDK_ROOT")]
    local = os.getenv("LOCALAPPDATA")
    if local:
        roots.append(str(Path(local) / "Android" / "Sdk"))
    exe = "adb.exe" if os.name == "nt" else "adb"
    for root in roots:
        if root and (Path(root) / "platform-tools" / exe).exists():
            return str(Path(root) / "platform-tools" / exe)
    return "adb"
```

Qué cambiar:

- `[yourpackageid]` y `[yourMainActivity]` (ver la tabla del inicio).
- `UDID`: el nombre que mostró `adb devices` (déjalo en `emulator-5554` si coincide).
- `TEST_EMAIL` y `TEST_PASSWORD`: una cuenta de prueba que exista en tu app. No uses la cuenta real de nadie.

**Cómo saber que funcionó:**

```powershell
python -c "import config; print(config.APP_PACKAGE, config.adb_path())"
```

Imprime tu paquete y la ruta de `adb`.

### 5.2 `appium-tests/pytest.ini`

```ini
[pytest]
testpaths = tests
pythonpath = .
addopts = -v --html=reports/report.html --self-contained-html
markers =
    usuario: pruebas a nivel usuario
    interfaz: pruebas a nivel interfaz
    dispositivo: pruebas de acciones del dispositivo
    datos_remotos: escribe datos en Firestore que no se pueden borrar desde la app
    demo: recorrido corto con capturas por paso y video
    push: prueba opcional del panel de notificaciones, fuera de la corrida por defecto
    images: prueba opcional que compara capturas con el plugin images, fuera de la corrida por defecto
    demo_fallo: prueba que falla a proposito para mostrar la captura en el reporte, fuera de la corrida por defecto
    dos_dispositivos: prueba opcional con dos dispositivos a la vez, fuera de la corrida por defecto
    accesibilidad: ajustes de accesibilidad del sistema en el emulador (modo oscuro, letra, contraste), fuera de la corrida por defecto
```

### 5.3 `appium-tests/.gitignore`

```text
reports/
__pycache__/
.pytest_cache/
```

### 5.4 `appium-tests/utils/adb.py`

Funciones para hablar con el emulador por `adb` (red, rotación, notificaciones).

```python
import subprocess
import time

import config


def shell(*args, timeout=None):
    return subprocess.run(
        [config.adb_path(), "-s", config.UDID, "shell", *args],
        capture_output=True,
        text=True,
        check=False,
        timeout=timeout or config.ADB_TIMEOUT,
    )


def set_network(enabled):
    state = "enable" if enabled else "disable"
    shell("svc", "wifi", state)
    shell("svc", "data", state)


def network_is_up():
    try:
        return shell("ping", "-c", "1", "-W", "2", "8.8.8.8", timeout=10).returncode == 0
    except subprocess.TimeoutExpired:
        return False


def wait_network(up, seconds=None):
    limit = time.monotonic() + (seconds or config.NETWORK_WAIT)
    while time.monotonic() < limit:
        if network_is_up() == up:
            return True
        time.sleep(2)
    return False


def reset_rotation():
    shell("settings", "put", "system", "user_rotation", "0")


def post_notification(tag, title, text):
    shell(f"cmd notification post -S bigtext -t '{title}' {tag} '{text}'")


def collapse_panel():
    shell("cmd", "statusbar", "collapse")
```

### 5.5 `appium-tests/utils/media.py`

Capturas de pantalla y video.

```python
import base64

import config


def save_screenshot(driver, name):
    config.SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
    path = config.SCREENSHOTS_DIR / f"{name}.png"
    driver.get_screenshot_as_file(str(path))
    return path


def start_video(driver):
    driver.start_recording_screen(timeLimit=180)


def save_video(driver, name):
    config.VIDEOS_DIR.mkdir(parents=True, exist_ok=True)
    path = config.VIDEOS_DIR / f"{name}.mp4"
    path.write_bytes(base64.b64decode(driver.stop_recording_screen()))
    return path
```

### 5.6 `appium-tests/pages/base_page.py`

Clase base de todas las páginas ("page object"): agrupa cómo buscar elementos, esperar y hacer gestos. Las pruebas no llaman a Appium directamente; usan estos métodos.

```python
import time

from appium.webdriver.common.appiumby import AppiumBy
from selenium.common.exceptions import NoSuchElementException, StaleElementReferenceException
from selenium.webdriver import ActionChains
from selenium.webdriver.common.actions import interaction
from selenium.webdriver.common.actions.action_builder import ActionBuilder
from selenium.webdriver.common.actions.pointer_input import PointerInput
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

import config


def selector(expression):
    return (AppiumBy.ANDROID_UIAUTOMATOR, f"new UiSelector(){expression}")


def by_tag(tag):
    return selector(f'.resourceId("{tag}")')


def by_tag_pattern(pattern):
    return selector(f'.resourceIdMatches("{pattern}")')


def by_text(text):
    return selector(f'.text("{text}")')


def by_description(description):
    return selector(f'.description("{description}")')


class BasePage:
    def __init__(self, driver):
        self.driver = driver
        self.wait = WebDriverWait(driver, config.EXPLICIT_WAIT)

    def visible(self, tag):
        return self.wait.until(EC.visibility_of_element_located(by_tag(tag)))

    def visible_text(self, text):
        return self.wait.until(EC.visibility_of_element_located(by_text(text)))

    def present(self, tag):
        return len(self.driver.find_elements(*by_tag(tag))) > 0

    def present_text(self, text):
        return len(self.driver.find_elements(*by_text(text))) > 0

    def gone(self, tag):
        return self.wait.until(EC.invisibility_of_element_located(by_tag(tag)))

    def gone_text(self, text):
        return self.wait.until(EC.invisibility_of_element_located(by_text(text)))

    def present_description(self, description):
        return len(self.driver.find_elements(*by_description(description))) > 0

    def tap_description(self, description):
        self.wait.until(EC.visibility_of_element_located(by_description(description))).click()

    def until(self, condition, message, timeout=None):
        WebDriverWait(self.driver, timeout or config.EXPLICIT_WAIT).until(lambda d: condition(), message=message)

    def tap(self, tag):
        self.visible(tag).click()

    def tap_text(self, text):
        self.visible_text(text).click()

    def type_into(self, tag, text):
        field = self.visible(tag)
        field.click()
        field.send_keys(text)

    def elements_matching(self, pattern):
        return self.driver.find_elements(*by_tag_pattern(pattern))

    def first_matching(self, pattern):
        return self.wait.until(EC.presence_of_element_located(by_tag_pattern(pattern)))

    def swipe(self, direction, percent=0.5):
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: swipeGesture",
            {
                "left": 0,
                "top": int(size["height"] * 0.25),
                "width": size["width"],
                "height": int(size["height"] * 0.5),
                "direction": direction,
                "percent": percent,
            },
        )

    def scroll(self, direction, percent=0.8):
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: scrollGesture",
            {
                "left": 0,
                "top": int(size["height"] * 0.45),
                "width": size["width"],
                "height": int(size["height"] * 0.4),
                "direction": direction,
                "percent": percent,
            },
        )

    def fling(self, direction, speed=5000):
        size = self.driver.get_window_size()
        self.driver.execute_script(
            "mobile: flingGesture",
            {
                "left": 0,
                "top": int(size["height"] * 0.45),
                "width": size["width"],
                "height": int(size["height"] * 0.4),
                "direction": direction,
                "speed": speed,
            },
        )

    def drag(self, direction, steps=10):
        size = self.driver.get_window_size()
        x = int(size["width"] * 0.5)
        top = int(size["height"] * 0.45)
        bottom = int(size["height"] * 0.80)
        start, end = (bottom, top) if direction == "up" else (top, bottom)
        finger = PointerInput(interaction.POINTER_TOUCH, "finger")
        actions = ActionChains(self.driver)
        actions.w3c_actions = ActionBuilder(self.driver, mouse=finger)
        pointer = actions.w3c_actions.pointer_action
        pointer.move_to_location(x, start)
        pointer.pointer_down()
        pointer.pause(0.1)
        for paso in range(1, steps + 1):
            pointer.move_to_location(x, start + (end - start) * paso // steps)
            pointer.pause(0.02)
        pointer.release()
        actions.perform()

    def long_click(self, element, duration=1500):
        self.driver.execute_script("mobile: longClickGesture", {"elementId": element.id, "duration": duration})

    def scroll_into_view(self, expression, down_swipes=15, up_swipes=30):
        locator = selector(expression)
        for direction, swipes in (("up", down_swipes), ("down", up_swipes)):
            for _ in range(swipes):
                found = self.driver.find_elements(*locator)
                if found:
                    return found[0]
                self.swipe(direction)
        found = self.driver.find_elements(*locator)
        if found:
            return found[0]
        raise NoSuchElementException(f"no se encontró {expression}")

    def with_retries(self, action, attempts=3):
        for attempt in range(attempts):
            try:
                return action()
            except (NoSuchElementException, StaleElementReferenceException):
                if attempt == attempts - 1:
                    raise
                time.sleep(2)

    def reveal(self, tag):
        def find():
            found = self.driver.find_elements(*by_tag(tag))
            if found:
                return found[0]
            return self.scroll_into_view(f'.resourceId("{tag}")')

        return self.with_retries(find)

    def reveal_text(self, text):
        def find():
            found = self.driver.find_elements(*by_text(text))
            if found:
                return found[0]
            return self.scroll_into_view(f'.text("{text}")')

        return self.with_retries(find)

    def inner_text(self, element):
        return element.find_element(AppiumBy.CLASS_NAME, "android.widget.TextView").text

    def inner_description(self, element):
        return element.find_element(AppiumBy.XPATH, ".//*[@content-desc!='']").get_attribute("content-desc")

    def dialog_fields(self, count):
        locator = (AppiumBy.CLASS_NAME, "android.widget.EditText")
        self.wait.until(lambda d: len(d.find_elements(*locator)) >= count)
        return self.driver.find_elements(*locator)[:count]

    def fill(self, field, text):
        field.click()
        field.clear()
        field.send_keys(text)

    def hide_keyboard(self):
        try:
            if self.driver.is_keyboard_shown():
                self.driver.hide_keyboard()
        except Exception:
            pass
```

Cómo se lee: `visible("login_email")` espera hasta 15 segundos a que exista el elemento con ese `testTag` y esté en pantalla. `present(...)` pregunta sin esperar. `until(...)` espera a que se cumpla cualquier condición.

### 5.7 `appium-tests/pages/login_page.py`

Cambia los `testTag` si los tuyos se llaman distinto.

```python
from pages.base_page import BasePage


class LoginPage(BasePage):
    def wait_loaded(self):
        self.visible("login_email")
        self.visible("login_password")
        self.visible("login_submit")
        return self

    def enter_email(self, email):
        if email:
            self.type_into("login_email", email)

    def enter_password(self, password):
        if password:
            self.type_into("login_password", password)

    def submit(self):
        self.hide_keyboard()
        self.tap("login_submit")

    def login(self, email, password):
        self.enter_email(email)
        self.enter_password(password)
        self.submit()

    def error_text(self):
        return self.visible("login_error").text

    def toggle_password(self):
        self.hide_keyboard()
        self.tap("login_toggle_password")

    def toggle_description(self):
        return self.inner_description(self.visible("login_toggle_password"))

    def password_text(self):
        return self.visible("login_password").text

    def wait_password_masked(self, password):
        self.wait.until(lambda d: self.password_text() != password, message="la clave sigue visible")

    def wait_password_shown(self, password):
        self.wait.until(lambda d: self.password_text() == password, message="la clave sigue oculta")
```

### 5.8 `appium-tests/conftest.py`

`conftest.py` es el archivo que pytest carga solo. Aquí está la conexión con Appium (`driver`), la limpieza de datos antes de cada prueba, el reporte HTML con captura cuando algo falla y el salto de las pruebas opcionales.

Es el `conftest.py` de BreakU sin lo que depende de sus pantallas (cierre de sesión con la barra inferior y la página de Perfil, y el fixture `social`). La fixture `sesion_iniciada` usa tu `[yourTestTag]`: un elemento que solo existe después de iniciar sesión.

```python
import base64
import os
import subprocess

import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from pytest_html import extras

import config
from pages.base_page import BasePage
from pages.login_page import LoginPage
from utils import adb


def adb_shell(*args):
    try:
        adb.shell(*args)
    except subprocess.TimeoutExpired:
        pytest.fail(
            f"adb shell {' '.join(args)} no respondio en {config.ADB_TIMEOUT}s: reinicia el emulador {config.UDID}",
            pytrace=False,
        )


def clear_app_data(package):
    adb_shell("cmd", "statusbar", "collapse")
    adb_shell("pm", "clear", package)
    adb_shell("pm", "grant", package, "android.permission.POST_NOTIFICATIONS")


def build_options(package, activity):
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.udid = config.UDID
    options.app_package = package
    options.app_activity = activity
    options.auto_grant_permissions = True
    options.no_reset = True
    options.force_app_launch = True
    options.app_wait_activity = "*"
    options.new_command_timeout = config.COMMAND_TIMEOUT
    return options


OPCIONALES = {
    "push": "RUN_PUSH",
    "images": "RUN_IMAGES",
    "demo_fallo": "RUN_DEMO_FALLO",
    "dos_dispositivos": "RUN_DOS_DISPOSITIVOS",
    "accesibilidad": "RUN_ACCESIBILIDAD",
}


def pytest_collection_modifyitems(config, items):
    selected = config.getoption("markexpr") or ""
    for marcador, variable in OPCIONALES.items():
        if marcador in selected or os.getenv(variable) == "1":
            continue
        skip = pytest.mark.skip(reason=f"prueba opcional: se corre con -m {marcador} o {variable}=1")
        for item in items:
            if marcador in item.keywords:
                item.add_marker(skip)


def pytest_html_report_title(report):
    report.title = "Pruebas Appium"


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    if report.when != "call" or not report.failed:
        return
    session = item.funcargs.get("driver")
    if session is None:
        return
    png = session.get_screenshot_as_png()
    config.SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
    (config.SCREENSHOTS_DIR / f"{item.name}.png").write_bytes(png)
    report.extras = getattr(report, "extras", []) + [extras.png(base64.b64encode(png).decode())]


@pytest.fixture
def driver():
    clear_app_data(config.APP_PACKAGE)
    session = webdriver.Remote(
        config.APPIUM_URL,
        options=build_options(config.APP_PACKAGE, config.APP_ACTIVITY),
    )
    yield session
    session.quit()


@pytest.fixture
def sesion_iniciada(driver):
    LoginPage(driver).wait_loaded().login(config.TEST_EMAIL, config.TEST_PASSWORD)
    BasePage(driver).visible("[yourTestTag]")
    return driver
```

Qué hace cada pieza importante:

- `clear_app_data`: borra los datos de la app antes de cada prueba, así cada una empieza en la pantalla de login, y concede el permiso de notificaciones para que su diálogo no tape la app.
- `build_options`: las "capabilities", es decir, a qué dispositivo y app se conecta Appium. `no_reset` y `force_app_launch` evitan que Appium reinstale la app y la obligan a abrirse.
- `driver`: abre la sesión con Appium, entrega el `driver` a la prueba y la cierra al terminar.
- `pytest_runtest_makereport`: si una prueba falla, guarda una captura y la incrusta en el reporte.

> Si tu app registra algo en un servidor al iniciar sesión (BreakU guarda un token de notificaciones push), conviene cerrar sesión antes de `session.quit()` para no dejar registros sueltos. En BreakU eso lo hace `cerrar_sesion_si_hace_falta`, que usa sus pantallas de Perfil y la barra inferior.

### 5.9 `appium-tests/smoke_test.py`

Prueba de humo: no toca tu app. Solo comprueba que Appium, `adb` y el emulador se hablan, abriendo la app de Ajustes de Android y sacando una captura.

```python
from appium import webdriver

from selenium.webdriver.support.ui import WebDriverWait

import config
from conftest import build_options


def main():
    options = build_options("com.android.settings", ".Settings")
    driver = webdriver.Remote(config.APPIUM_URL, options=options)
    try:
        print("Sesion iniciada en", config.UDID)
        WebDriverWait(driver, config.EXPLICIT_WAIT).until(
            lambda d: d.current_package == "com.android.settings"
        )
        print("Paquete actual:", driver.current_package)
        config.REPORTS_DIR.mkdir(parents=True, exist_ok=True)
        destino = config.REPORTS_DIR / "smoke_ajustes.png"
        driver.get_screenshot_as_file(str(destino))
        print("Captura guardada en", destino)
    finally:
        driver.quit()


if __name__ == "__main__":
    main()
```

### 5.10 `appium-tests/tests/test_01_login_usuario.py`

Prueba de login a nivel usuario: un caso válido y siete inválidos (con `parametrize`, que repite la misma prueba con distintos datos). Ajusta los datos y los mensajes a los de tu app.

```python
import pytest

import config
from pages.base_page import BasePage
from pages.login_page import LoginPage

ERROR_CORREO = "[yourEmailError]"
ERROR_CLAVE = "[yourPasswordError]"


@pytest.mark.usuario
def test_login_valido_llega_a_inicio(driver):
    login = LoginPage(driver).wait_loaded()

    login.login(config.TEST_EMAIL, config.TEST_PASSWORD)

    home = BasePage(driver)
    home.visible("[yourTestTag]")
    assert not home.present("login_submit")


@pytest.mark.usuario
@pytest.mark.parametrize(
    "correo, clave, error",
    [
        ("correo-mal-escrito", config.TEST_PASSWORD, ERROR_CORREO),
        ("", config.TEST_PASSWORD, ERROR_CORREO),
        ("estudiante@", config.TEST_PASSWORD, ERROR_CORREO),
        ("   ", config.TEST_PASSWORD, ERROR_CORREO),
        (config.TEST_EMAIL, "123", ERROR_CLAVE),
        (config.TEST_EMAIL, "", ERROR_CLAVE),
        (config.TEST_EMAIL, "     ", ERROR_CLAVE),
    ],
    ids=[
        "correo_mal_escrito",
        "correo_vacio",
        "correo_sin_dominio",
        "correo_solo_espacios",
        "clave_corta",
        "clave_vacia",
        "clave_de_cinco_espacios",
    ],
)
def test_login_invalido_muestra_error_y_no_llega_a_inicio(driver, correo, clave, error):
    login = LoginPage(driver).wait_loaded()

    login.login(correo, clave)

    assert login.error_text() == error
    assert login.present("login_submit")
    assert not login.present("[yourTestTag]")
```

Cada prueba recibe `driver` como parámetro: pytest lo toma de `conftest.py`, abre la sesión y la cierra solo.

Los casos con solo espacios (`correo_solo_espacios` y `clave_de_cinco_espacios`) dependen de las reglas de tu app: si tu app los acepta, quítalos o cambia el resultado esperado.

**Cómo saber que funcionó:** la carpeta queda como la del esquema del inicio.

```powershell
Get-ChildItem -Recurse -File -Exclude *.pyc | Select-Object -ExpandProperty FullName
```

---

## Paso 6. Arrancar el servidor y correr el smoke test

Necesitas **dos terminales** de PowerShell. El servidor Appium debe quedar abierto mientras corres las pruebas.

### Terminal 1: servidor Appium

```powershell
appium --port 4723
```

Espera unos 20 segundos. Debe imprimir algo como `Appium REST http interface listener started on http://0.0.0.0:4723` y listar `uiautomator2` entre los drivers.

### Terminal 2: smoke test

```powershell
cd appium-tests
$env:UDID = "emulator-5554"
python smoke_test.py
```

**Qué debe verse si funcionó:**

```text
Sesion iniciada en emulator-5554
Paquete actual: com.android.settings
Captura guardada en ...\appium-tests\reports\smoke_ajustes.png
```

El emulador abre la app de Ajustes y existe `reports/smoke_ajustes.png`. En el servidor aparecen líneas de la sesión que se crea y se cierra.

Si falla, ve al paso 10.

---

## Paso 7. Correr la primera prueba (login)

Con el servidor aún abierto en la terminal 1 y tu app instalada (paso 4.3), en la terminal 2:

```powershell
python -m pytest tests/test_01_login_usuario.py -v
```

Para correr todo menos las pruebas que escriben datos remotos:

```powershell
python -m pytest tests/ -v -m "not datos_remotos"
```

**Qué debe verse si funcionó:**

```text
tests/test_01_login_usuario.py::test_login_valido_llega_a_inicio PASSED
tests/test_01_login_usuario.py::test_login_invalido_muestra_error_y_no_llega_a_inicio[correo_mal_escrito] PASSED
...
======== 8 passed in ... ========
```

En el emulador se ve cómo la app se abre sola, escribe en los campos y pulsa el botón. Al terminar queda el reporte en `reports/report.html` (paso 8.12).

Si una prueba falla, abre el reporte: trae una captura de cómo estaba la pantalla en ese momento.

---

## Paso 8. Recetas por capacidad

Cada receta es código mínimo para copiar a un archivo nuevo dentro de `tests/` (por ejemplo `tests/test_02_recetas.py`). Los métodos de gestos (`scroll`, `swipe`, `fling`, `drag`, `long_click`) ya están en `pages/base_page.py` del paso 5.6.

Las recetas son las pruebas de BreakU con sus páginas (Sugerencias, Social, Barra inferior) reemplazadas por `BasePage` y `[yourTestTag]`. Pon en `[yourTestTag]` un elemento que veas en la pantalla de tu app y que desaparezca al hacer scroll.

Usa estas importaciones en cada archivo de prueba:

```python
import pytest

import config
from pages.base_page import BasePage
from utils import adb, media
```

### 8.1 Scroll (`mobile: scrollGesture`)

Desplaza el contenido de una lista una distancia dada. Es el gesto normal para recorrer pantallas largas.

```python
@pytest.mark.interfaz
def test_scroll_oculta_un_elemento_y_lo_vuelve_a_mostrar(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)

    pagina.scroll("down")
    pagina.scroll("down")
    pagina.until(
        lambda: not pagina.present("[yourTestTag]"),
        "el elemento sigue visible despues del scroll",
    )

    for _ in range(3):
        pagina.scroll("up")
    pagina.visible("[yourTestTag]")
```

### 8.2 Swipe (`mobile: swipeGesture`)

Un deslizamiento rápido de un dedo. Se usa para pasar de pantalla o recorrer una lista corta.

```python
@pytest.mark.interfaz
def test_swipe_muestra_un_elemento_que_estaba_abajo(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)
    assert not pagina.present("[yourTestTag]")

    for _ in range(3):
        pagina.swipe("up")

    pagina.visible("[yourTestTag]")
```

Aquí `[yourTestTag]` es un elemento que está al final de una lista larga.

### 8.3 Mantener presionado (`mobile: longClickGesture`)

```python
@pytest.mark.interfaz
def test_mantener_presionado_un_elemento_no_cambia_de_pantalla(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)

    pagina.long_click(pagina.visible("[yourTestTag]"))

    pagina.visible("[yourTestTag]")
```

### 8.4 Fling (`mobile: flingGesture`)

Un empujón rápido que deja la lista deslizándose por inercia. Es un comando propio de UiAutomator2: una sola orden y el dispositivo calcula el movimiento. Solo funciona en Android.

```python
@pytest.mark.interfaz
def test_fling_lleva_la_lista_al_final_y_de_vuelta(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)

    pagina.fling("down")
    pagina.until(
        lambda: not pagina.present("[yourTestTag]"),
        "el fling hacia abajo no llevo la lista al final",
    )

    pagina.fling("up")
    pagina.until(
        lambda: pagina.present("[yourTestTag]"),
        "el fling hacia arriba no devolvio la lista al inicio",
    )
```

### 8.5 W3C Actions (arrastre con pausas)

Es el estándar de WebDriver: describes el dedo paso a paso (apoyar, mover por tramos con pausas, soltar). Sirve en Android e iOS y da control total de la trayectoria y el tiempo, pero hay que armarlo a mano. El método `drag` de `BasePage` ya lo hace.

```python
@pytest.mark.interfaz
def test_arrastre_w3c_con_pausas_mueve_la_lista(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)

    for _ in range(2):
        pagina.drag("up")
    pagina.until(
        lambda: not pagina.present("[yourTestTag]"),
        "el arrastre hacia arriba no desplazo la lista",
    )

    for _ in range(3):
        pagina.drag("down")
    pagina.visible("[yourTestTag]")
```

### 8.6 Girar la pantalla

La fixture devuelve la pantalla a vertical al terminar, aunque la prueba falle, para no afectar a las demás.

```python
@pytest.fixture
def orientacion(sesion_iniciada):
    yield sesion_iniciada
    try:
        sesion_iniciada.orientation = "PORTRAIT"
    except Exception:
        pass
    adb.reset_rotation()


@pytest.mark.dispositivo
def test_girar_la_pantalla_conserva_la_pantalla_actual(orientacion):
    pagina = BasePage(orientacion)
    pagina.visible("[yourTestTag]")

    orientacion.orientation = "LANDSCAPE"
    pagina.until(lambda: orientacion.orientation == "LANDSCAPE", "la pantalla no giro a horizontal")
    pagina.visible("[yourTestTag]")

    orientacion.orientation = "PORTRAIT"
    pagina.until(lambda: orientacion.orientation == "PORTRAIT", "la pantalla no volvio a vertical")
    pagina.visible("[yourTestTag]")
```

### 8.7 Enviar la app a segundo plano y volver

`press_keycode(3)` es el botón Inicio de Android; `activate_app` trae la app de vuelta al frente.

```python
@pytest.mark.dispositivo
def test_enviar_la_app_a_segundo_plano_y_volver_conserva_la_pantalla(sesion_iniciada):
    pagina = BasePage(sesion_iniciada)
    pagina.visible("[yourTestTag]")

    sesion_iniciada.press_keycode(3)
    pagina.until(lambda: sesion_iniciada.current_package != config.APP_PACKAGE, "la app no paso a segundo plano")

    sesion_iniciada.activate_app(config.APP_PACKAGE)
    pagina.until(lambda: sesion_iniciada.current_package == config.APP_PACKAGE, "la app no volvio al frente")
    pagina.visible("[yourTestTag]")
```

### 8.8 Sin internet

Apaga wifi y datos con `adb svc` (funciones de `utils/adb.py`), comprueba lo que muestra tu app sin conexión y restaura la red al terminar, incluso si la prueba falla. Cambia `BANNER_OFFLINE` por el texto que tu app muestra sin conexión, y `[yourTestTag]` por la pantalla donde se muestra.

Aviso real de BreakU: apagar la red a veces no dispara el aviso en la app (en 1 de cada 4 cortes). Por eso esta versión repite el corte hasta 4 veces e imprime cuántas hicieron falta (se ve con `-s`). Si tu app reacciona siempre, el primer corte basta.

```python
from selenium.common.exceptions import TimeoutException

BANNER_OFFLINE = "Sin conexión: mostrando datos guardados"
INTENTOS_DE_CORTE = 4
ESPERA_DEL_BANNER = 12


@pytest.fixture
def sin_internet():
    yield adb
    try:
        adb.set_network(True)
        adb.wait_network(True)
    except Exception:
        adb.set_network(True)


def cortar_hasta_ver_el_banner(pagina):
    for intento in range(1, INTENTOS_DE_CORTE + 1):
        adb.set_network(False)
        assert adb.wait_network(False), "el emulador sigue con red despues de apagarla"
        try:
            pagina.until(
                lambda: pagina.present_text(BANNER_OFFLINE),
                "no aparecio el banner sin conexion",
                timeout=ESPERA_DEL_BANNER,
            )
            return intento
        except TimeoutException:
            adb.set_network(True)
            assert adb.wait_network(True), "el emulador no recupero la red"
            pagina.until(
                lambda: not pagina.present_text(BANNER_OFFLINE),
                "el banner no desaparecio al reintentar",
                timeout=45,
            )
    pytest.fail(f"sin red en el emulador, pero la app no mostro el banner en {INTENTOS_DE_CORTE} cortes", pytrace=False)


@pytest.mark.dispositivo
def test_sin_internet_aparece_el_banner_offline_y_desaparece_al_volver(sesion_iniciada, sin_internet):
    pagina = BasePage(sesion_iniciada)
    pagina.visible("[yourTestTag]")
    assert not pagina.present_text(BANNER_OFFLINE)

    intentos = cortar_hasta_ver_el_banner(pagina)
    print(f"cortes necesarios para que la app mostrara el banner: {intentos}")

    sin_internet.set_network(True)
    assert sin_internet.wait_network(True), "el emulador no recupero la red"
    pagina.until(lambda: not pagina.present_text(BANNER_OFFLINE), "el banner sin conexion no desaparecio", timeout=45)
```

### 8.9 Permisos con `changePermissions`

Concede o revoca un permiso en tiempo de ejecución y lo consulta con `getPermissions`. `query_app_state` devuelve `4` si la app está en primer plano y `1` si está cerrada. Android cierra la app al revocarle el permiso de notificaciones, y la fixture lo vuelve a conceder al final.

```python
PERMISO = "android.permission.POST_NOTIFICATIONS"
APP_EN_PRIMER_PLANO = 4
APP_CERRADA = 1


def cambiar_permiso(driver, accion):
    driver.execute_script(
        "mobile: changePermissions",
        {"permissions": PERMISO, "appPackage": config.APP_PACKAGE, "action": accion},
    )


def permisos(driver, tipo):
    return driver.execute_script("mobile: getPermissions", {"type": tipo, "appPackage": config.APP_PACKAGE})


@pytest.fixture
def permiso_de_notificaciones(driver):
    yield driver
    cambiar_permiso(driver, "grant")


@pytest.mark.dispositivo
def test_revocar_y_conceder_el_permiso_de_notificaciones_se_refleja_en_el_sistema_y_en_la_app(
    permiso_de_notificaciones,
):
    driver = permiso_de_notificaciones
    pagina = BasePage(driver)
    assert PERMISO in permisos(driver, "granted")
    assert driver.query_app_state(config.APP_PACKAGE) == APP_EN_PRIMER_PLANO

    cambiar_permiso(driver, "revoke")
    assert PERMISO not in permisos(driver, "granted")
    assert PERMISO in permisos(driver, "denied")
    pagina.until(
        lambda: driver.query_app_state(config.APP_PACKAGE) == APP_CERRADA,
        "Android no cerro la app al revocar el permiso",
    )

    cambiar_permiso(driver, "grant")
    assert PERMISO in permisos(driver, "granted")
    assert PERMISO not in permisos(driver, "denied")
```

### 8.10 Capturas de pantalla

Con `utils/media.py` (paso 5.5). Quedan en `reports/screenshots/`.

```python
@pytest.mark.interfaz
def test_captura_de_la_pantalla_de_login(driver):
    media.save_screenshot(driver, "login")
```

Las pruebas que fallan ya guardan una captura solas (hook de `conftest.py`). Si necesitas leer el color de un píxel de la captura (por ejemplo, para comprobar un tema oscuro), usa Pillow:

```python
from io import BytesIO

from PIL import Image


def background_color(driver, x_fraction=0.02, y_fraction=0.5):
    image = Image.open(BytesIO(driver.get_screenshot_as_png())).convert("RGB")
    width, height = image.size
    return image.getpixel((int(width * x_fraction), int(height * y_fraction)))


def brightness(color):
    red, green, blue = color
    return (red * 299 + green * 587 + blue * 114) // 1000
```

Guárdalo como `appium-tests/utils/pixels.py` para usarlo.

### 8.11 Video

Graba la pantalla del emulador durante la prueba y guarda un `.mp4` en `reports/videos/`. No necesita `ffmpeg`.

```python
@pytest.fixture
def grabacion(driver):
    media.start_video(driver)
    yield
    media.save_video(driver, "demo_completa")


@pytest.mark.demo
def test_demo_con_video_y_capturas(driver, grabacion):
    media.save_screenshot(driver, "demo_01_login")
```

### 8.12 Reporte HTML

Ya está activo por el `addopts` de `pytest.ini` (paso 5.2): cada corrida genera un único archivo, `reports/report.html`, que se abre en cualquier navegador. Incluye la captura de cada prueba que falla.

```powershell
python -m pytest tests/ -v -m "not datos_remotos"
start reports\report.html
```

### 8.13 Marcadores de pytest

Un marcador es una etiqueta que se pone sobre una prueba para correr solo un grupo. Se declaran en `pytest.ini` (paso 5.2) y se usan con `@pytest.mark.<nombre>`:

```python
@pytest.mark.usuario
def test_algo_a_nivel_usuario(driver):
    ...
```

```powershell
python -m pytest tests/ -m usuario
python -m pytest tests/ -m "interfaz and not dispositivo"
python -m pytest tests/ -m "not datos_remotos"
```

Los marcadores `push`, `images`, `demo_fallo`, `dos_dispositivos` y `accesibilidad` son opcionales: el hook `OPCIONALES` de `conftest.py` (paso 5.8) los salta salvo que pidas `-m push`, `-m images`, `-m demo_fallo`, `-m dos_dispositivos` o `-m accesibilidad` (o pongas `RUN_PUSH=1`, `RUN_IMAGES=1`, `RUN_DEMO_FALLO=1`, `RUN_DOS_DISPOSITIVOS=1` o `RUN_ACCESIBILIDAD=1`). Para añadir uno propio basta con declararlo en `pytest.ini` y agregarlo al diccionario `OPCIONALES`.

Hay una receta más, la del panel de notificaciones (`@pytest.mark.push`), que publica una notificación con `adb` y la busca en el panel. Es un ejemplo de gesto del sistema; en BreakU está en `tests/test_11_notificaciones.py` y se corre con `-m push`.

### 8.14 Prueba con dos dispositivos

**Qué comprueba:** que una acción hecha en un dispositivo se ve en vivo en el otro, sin recargar. En BreakU, un usuario se une a una actividad de Social en el emulador (A) y el contador de personas sube en el celular (B); cuando A sale, el contador de B baja.

**Qué necesita tu app:** una función que se sincronice en tiempo real entre usuarios (por ejemplo, Firebase Realtime Database o Firestore con listeners, un servidor con WebSockets, etc.). Si tu app solo guarda datos locales, esta receta no aplica. Como cada dispositivo usa un usuario distinto, tu login debe permitir entrar con dos cuentas distintas (en BreakU el login es simulado y el id sale del correo).

Antes de empezar:

- Un emulador y un celular físico conectados a la vez (`adb devices` los lista a los dos). El celular se prepara en el paso 1.6.
- Dos sesiones de Appium contra el mismo servidor, cada una con su UDID y un `systemPort` distinto. El `systemPort` es el puerto local por el que Appium habla con cada dispositivo; si no son distintos, las dos sesiones chocan.
- Esta prueba escribe datos reales en el servicio de tiempo real de tu app. Se marca `datos_remotos` y limpia lo que haga (el usuario A sale de la actividad al terminar, pase o falle).

#### 8.14.1 Agregar a `appium-tests/config.py`

Después de la línea de `TEST_PASSWORD`, agrega el segundo correo de prueba:

```python
TEST_EMAIL_B = os.getenv("TEST_EMAIL_B", "estudiante.b@ucb.edu.bo")
```

Y estas líneas junto a las demás de configuración (por ejemplo, debajo de `NETWORK_WAIT`):

```python
UDID_B = os.getenv("UDID_B")
SYSTEM_PORT_A = int(os.getenv("SYSTEM_PORT_A", "8200"))
SYSTEM_PORT_B = int(os.getenv("SYSTEM_PORT_B", "8201"))
DEMO_PAUSA = float(os.getenv("DEMO_PAUSA", "0"))
```

- `UDID_B`: el UDID del segundo dispositivo. No tiene valor por defecto: si no lo defines, la prueba se salta con un mensaje claro.
- `TEST_EMAIL_B`: un correo distinto de `TEST_EMAIL`. Cámbialo por una cuenta de prueba de tu app.
- `DEMO_PAUSA`: segundos de pausa después de cada cambio, para que se vea en pantalla durante una demo. Con `0` (por defecto) la prueba no se alarga.

#### 8.14.2 Modificar `appium-tests/utils/adb.py`

La función `shell` ahora acepta un `udid` opcional, para hablarle a cualquiera de los dos dispositivos. Reemplaza la que tenías:

```python
def shell(*args, timeout=None, udid=None):
    return subprocess.run(
        [config.adb_path(), "-s", udid or config.UDID, "shell", *args],
        capture_output=True,
        text=True,
        check=False,
        timeout=timeout or config.ADB_TIMEOUT,
    )
```

El resto de las funciones de `adb.py` no cambia.

#### 8.14.3 Modificar `appium-tests/conftest.py`

`build_options` ahora acepta el UDID y el `systemPort`. Cuando recibe un `systemPort` (es decir, en las sesiones de dos dispositivos), sube a 90 segundos los tiempos de arranque del servidor de Appium: con dos dispositivos y un emulador cargado, 30 segundos no alcanzaban. Reemplaza la función:

```python
def build_options(package, activity, udid=None, system_port=None):
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.udid = udid or config.UDID
    options.app_package = package
    options.app_activity = activity
    options.auto_grant_permissions = True
    options.no_reset = True
    options.force_app_launch = True
    options.app_wait_activity = "*"
    options.new_command_timeout = config.COMMAND_TIMEOUT
    if system_port:
        options.system_port = system_port
        options.uiautomator2_server_launch_timeout = 90000
        options.uiautomator2_server_install_timeout = 90000
        options.adb_exec_timeout = 90000
    return options
```

La prueba también cierra la sesión de la app al terminar, para no dejar registros sueltos en el servidor (en BreakU, cada inicio de sesión registra un token de notificaciones). Agrega a `conftest.py` esta función, antes de las fixtures. Las páginas se importan dentro de la función, en el `try`, así no hace falta agregar nada arriba del archivo:

```python
def cerrar_sesion_si_hace_falta(session):
    try:
        from pages.bottom_bar import BottomBar
        from pages.profile_page import ProfilePage

        barra = BottomBar(session)
        if barra.present("tab_perfil"):
            barra.open("perfil")
            ProfilePage(session).wait_loaded().logout()
            LoginPage(session).wait_loaded()
    except Exception:
        pass
```

Es la que menciona la nota del paso 5.8. Usa las pantallas de BreakU (barra inferior y Perfil). Si tu proyecto no tiene esas páginas, el `import` falla dentro del `try` y la función simplemente no hace nada, sin romper la prueba. Si tu app sí necesita cerrar sesión, crea tus propias páginas con esos nombres (o cambia las llamadas por las tuyas).

#### 8.14.4 Páginas de ejemplo de BreakU

La prueba usa tres páginas de BreakU: la barra inferior, Perfil y Social. Son un ejemplo: reemplázalas por las de tu app, con métodos equivalentes. `profile_page.py` usa `utils/pixels.py` de la receta 8.10.

`appium-tests/pages/bottom_bar.py`:

```python
from pages.base_page import BasePage

TABS = ("inicio", "sugerencias", "descubre", "social", "perfil")


class BottomBar(BasePage):
    def wait_loaded(self):
        for tab in TABS:
            self.visible(f"tab_{tab}")
        return self

    def open(self, tab):
        self.tap(f"tab_{tab}")

    def is_selected(self, tab):
        return self.visible(f"tab_{tab}").get_attribute("selected") == "true"

    def wait_selected(self, tab):
        self.wait.until(lambda d: self.is_selected(tab), message=f"la pestaña {tab} no quedó seleccionada")
```

`appium-tests/pages/profile_page.py`:

```python
from pages.base_page import BasePage
from utils.pixels import background_color, brightness


class ProfilePage(BasePage):
    def wait_loaded(self):
        self.visible_text("Sesión iniciada")
        return self

    def open_schedule(self):
        self.tap("profile_schedule")

    def select_theme(self, mode):
        self.reveal(f"profile_theme_{mode}").click()

    def is_theme_selected(self, mode):
        radio = self.reveal(f"profile_theme_{mode}")
        return radio.get_attribute("checked") == "true" or radio.get_attribute("selected") == "true"

    def wait_theme_selected(self, mode):
        self.wait.until(lambda d: self.is_theme_selected(mode), message=f"el tema {mode} no quedó seleccionado")

    def background_brightness(self):
        return brightness(background_color(self.driver))

    def wait_background_lighter_than(self, level):
        self.wait.until(
            lambda d: self.background_brightness() > level,
            message=f"el fondo no superó el brillo {level}",
        )

    def wait_background_darker_than(self, level):
        self.wait.until(
            lambda d: self.background_brightness() < level,
            message=f"el fondo no bajó del brillo {level}",
        )

    def logout(self):
        self.reveal("profile_logout").click()
```

`appium-tests/pages/social_page.py`:

```python
import re
import time

from pages.base_page import BasePage

UNIRSE = "Unirse"
UNIDO = "Unido"


class SocialPage(BasePage):
    def wait_loaded(self):
        self.visible("social_fab")
        self.first_matching("social_join_.*")
        return self

    def first_activity_id(self):
        resource_id = self.first_matching("social_join_.*").get_attribute("resource-id")
        return resource_id.rsplit("_", 1)[-1]

    def button_text(self, activity_id):
        return self.with_retries(lambda: self.inner_text(self.reveal(f"social_join_{activity_id}")))

    def people(self, activity_id):
        text = self.with_retries(lambda: self.reveal(f"social_people_{activity_id}").text)
        return int(re.search(r"\d+", text).group())

    def stable_people(self, activity_id, quiet_seconds=2.0):
        last = self.people(activity_id)
        since = time.monotonic()
        while time.monotonic() - since < quiet_seconds:
            time.sleep(0.5)
            current = self.people(activity_id)
            if current != last:
                last = current
                since = time.monotonic()
        return last

    def toggle(self, activity_id):
        self.with_retries(lambda: self.reveal(f"social_join_{activity_id}").click())

    def wait_button(self, activity_id, expected):
        self.wait.until(
            lambda d: self.button_text(activity_id) == expected,
            message=f"el botón de la actividad {activity_id} no pasó a {expected}",
        )

    def wait_people(self, activity_id, expected):
        self.wait.until(
            lambda d: self.people(activity_id) == expected,
            message=f"el contador de la actividad {activity_id} no llegó a {expected}",
        )

    def ensure_not_joined(self, activity_id):
        self.stable_people(activity_id)
        if self.button_text(activity_id) == UNIDO:
            self.toggle(activity_id)
            self.wait_button(activity_id, UNIRSE)

    def leave_all(self):
        self.stable_people(self.first_activity_id())
        for button in self.elements_matching("social_join_.*"):
            if self.inner_text(button) == UNIDO:
                button.click()

    def open_create_dialog(self):
        self.tap("social_fab")
        return self.dialog_fields(4)

    def create_activity(self, title, place, minutes, description=""):
        fields = self.open_create_dialog()
        self.fill(fields[0], title)
        if description:
            self.fill(fields[1], description)
        self.fill(fields[2], place)
        self.fill(fields[3], minutes)
        self.tap_text("Crear")

    def activity_id_by_title(self, title):
        def read():
            element = self.reveal_text(title)
            return element.get_attribute("resource-id").rsplit("_", 1)[-1]

        return self.with_retries(read)
```

Lo importante para tu app: una página con métodos para leer el contador de una tarjeta (`people`), esperar a que llegue a un valor (`wait_people`), pulsar el botón de unirse (`toggle`) y leer su texto (`button_text`). Los `testTag` de BreakU son `social_join_{id}` y `social_people_{id}`, con el id de la actividad (paso 4.2).

#### 8.14.5 Crear `appium-tests/tests/test_16_dos_dispositivos.py`

```python
import time

import pytest
from appium import webdriver

import config
from conftest import build_options, cerrar_sesion_si_hace_falta
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.social_page import UNIDO, UNIRSE, SocialPage
from utils import adb, media


def preparar(udid, system_port, correo):
    adb.shell("cmd", "statusbar", "collapse", udid=udid)
    adb.shell("pm", "clear", config.APP_PACKAGE, udid=udid)
    adb.shell("pm", "grant", config.APP_PACKAGE, "android.permission.POST_NOTIFICATIONS", udid=udid)
    sesion = webdriver.Remote(
        config.APPIUM_URL,
        options=build_options(config.APP_PACKAGE, config.APP_ACTIVITY, udid=udid, system_port=system_port),
    )
    LoginPage(sesion).wait_loaded().login(correo, config.TEST_PASSWORD)
    BottomBar(sesion).wait_loaded().open("social")
    return SocialPage(sesion).wait_loaded()


@pytest.fixture
def dos_dispositivos():
    if not config.UDID_B:
        pytest.skip("falta UDID_B: define el UDID del segundo dispositivo, por ejemplo $env:UDID_B = '[yourUDID_B]'")
    paginas = []
    actividad = {}
    try:
        for udid, puerto, correo in (
            (config.UDID, config.SYSTEM_PORT_A, config.TEST_EMAIL),
            (config.UDID_B, config.SYSTEM_PORT_B, config.TEST_EMAIL_B),
        ):
            paginas.append(preparar(udid, puerto, correo))
        yield paginas[0], paginas[1], actividad
    finally:
        for nombre, pagina in zip(("A_emulador", "B_celular"), paginas):
            try:
                media.save_screenshot(pagina.driver, f"dos_dispositivos_{nombre}_final")
            except Exception:
                pass
        for pagina in paginas:
            id_actividad = actividad.get("id")
            if id_actividad:
                try:
                    if pagina.button_text(id_actividad) == UNIDO:
                        pagina.toggle(id_actividad)
                        pagina.wait_button(id_actividad, UNIRSE)
                except Exception:
                    pass
        for pagina in paginas:
            cerrar_sesion_si_hace_falta(pagina.driver)
            try:
                pagina.driver.quit()
            except Exception:
                pass


def mostrar(a, b, nombre_a, nombre_b):
    media.save_screenshot(a.driver, nombre_a)
    media.save_screenshot(b.driver, nombre_b)
    if config.DEMO_PAUSA > 0:
        time.sleep(config.DEMO_PAUSA)


@pytest.mark.dos_dispositivos
@pytest.mark.datos_remotos
@pytest.mark.interfaz
def test_unirse_en_un_dispositivo_se_ve_en_vivo_en_el_otro(dos_dispositivos):
    a, b, actividad = dos_dispositivos
    id_actividad = b.first_activity_id()
    actividad["id"] = id_actividad
    a.ensure_not_joined(id_actividad)
    inicial = b.stable_people(id_actividad)

    a.toggle(id_actividad)
    a.wait_button(id_actividad, UNIDO)

    b.wait_people(id_actividad, inicial + 1)
    assert b.people(id_actividad) == inicial + 1
    assert b.button_text(id_actividad) == UNIRSE
    mostrar(a, b, "dos_dispositivos_A_unido", "dos_dispositivos_B_contador_sube")

    a.toggle(id_actividad)
    a.wait_button(id_actividad, UNIRSE)

    b.wait_people(id_actividad, inicial)
    assert b.people(id_actividad) == inicial
    mostrar(a, b, "dos_dispositivos_A_salio", "dos_dispositivos_B_contador_baja")
```

Cómo funciona:

- `preparar` limpia la app de un dispositivo, abre su sesión de Appium (con su `systemPort`), inicia sesión con su correo y abre Social.
- La fixture `dos_dispositivos` prepara A y B, y al terminar (pase o falle) guarda una captura final de cada uno, hace que salgan de la actividad si se habían unido, cierra la sesión de la app y cierra los dos drivers.
- La prueba lee el contador de B antes de que A se una (`inicial`), hace que A se una, espera con polling (`wait_people`, máximo `EXPLICIT_WAIT` segundos, sin pausas fijas) a que el contador de B llegue a `inicial + 1` y lo comprueba con `assert`. Luego A sale y comprueba que el contador de B vuelve a `inicial`.
- `mostrar` saca dos capturas (una por dispositivo) y, si `DEMO_PAUSA` es mayor que 0, espera esos segundos para que el cambio se vea en pantalla.

#### 8.14.6 Correr la prueba

Con los dos dispositivos conectados, el celular desbloqueado y el servidor Appium corriendo (paso 6), en la terminal 2:

```powershell
$env:UDID = "emulator-5554"
$env:UDID_B = "[yourUDID_B]"
python -m pytest tests/ -v -m dos_dispositivos
```

Para una demo, con 4 segundos de pausa en cada cambio:

```powershell
$env:DEMO_PAUSA = "4"
python -m pytest tests/ -v -m dos_dispositivos
```

También se puede pedir con `RUN_DOS_DISPOSITIVOS=1` en lugar de `-m`. Sin `UDID_B`, la prueba se salta con el mensaje `falta UDID_B`.

**Qué debe verse si funcionó:**

```text
tests/test_16_dos_dispositivos.py::test_unirse_en_un_dispositivo_se_ve_en_vivo_en_el_otro PASSED
```

En `reports/screenshots/` quedan estas capturas:

- `dos_dispositivos_A_unido.png`: A con la actividad en estado "Unido".
- `dos_dispositivos_B_contador_sube.png`: B con el contador una persona más arriba.
- `dos_dispositivos_A_salio.png` y `dos_dispositivos_B_contador_baja.png`: lo mismo después de que A sale.
- `dos_dispositivos_A_emulador_final.png` y `dos_dispositivos_B_celular_final.png`: el estado final de cada dispositivo.

Notas:

- Si la prueba falla al abrir la sesión del celular, casi siempre es un ajuste del teléfono: mira el paso 1.6 y el paso 10.
- Como escribe en el servicio de tiempo real, lleva el marcador `datos_remotos`. Se excluye de la corrida normal con `-m "not datos_remotos"`.
- Conviene correrla con poca carga en el emulador: si el sistema responde lento, aumenta `ADB_TIMEOUT` o reinicia el emulador (paso 10).

### 8.15 Comprobar que una prueba detecta un error

Esta prueba falla a propósito: abre la pantalla de login y espera un texto que no existe. Por eso no entra en la corrida normal (el hook `OPCIONALES` de `conftest.py`, paso 5.8, la salta salvo que pidas `-m demo_fallo` o `RUN_DEMO_FALLO=1`), y sirve para confirmar que la suite sí puede detectar errores y que el reporte los muestra con su captura.

`demo_fallo` ya está declarado en `pytest.ini` (paso 5.2) y en el diccionario `OPCIONALES` de `conftest.py` (paso 5.8): no hay nada más que cambiar en esos archivos. La captura en el reporte la hace el hook `pytest_runtest_makereport` del mismo `conftest.py`.

Crea `appium-tests/tests/test_15_demo_fallo.py`:

```python
import pytest

from pages.login_page import LoginPage

TEXTO_INCORRECTO = "Bienvenido de vuelta"


@pytest.mark.demo_fallo
@pytest.mark.usuario
def test_demo_fallo_login_con_un_texto_que_no_existe(driver):
    login = LoginPage(driver).wait_loaded()

    assert login.present_text(TEXTO_INCORRECTO), (
        f"fallo a proposito: se esperaba ver '{TEXTO_INCORRECTO}' en la pantalla de login, "
        "pero esa pantalla no tiene ese texto"
    )
```

Cambia `TEXTO_INCORRECTO` por cualquier texto que tu pantalla de login no tenga.

Córrela sola:

```powershell
python -m pytest tests/ -v -m demo_fallo
```

**Qué debe verse:** la prueba termina en `FAILED` (es lo esperado: `1 failed`) y en `reports/report.html` aparece la fila de esa prueba en rojo. Al expandirla se ve:

- **El mensaje del assert:** `AssertionError: fallo a proposito: se esperaba ver 'Bienvenido de vuelta' en la pantalla de login, pero esa pantalla no tiene ese texto`, seguido de `assert False`.
- **La línea que falla:** `tests\test_15_demo_fallo.py:13: AssertionError`, la del `assert`.
- **La captura de pantalla:** una imagen incrustada con la pantalla de login tal como estaba cuando falló. También se guarda como archivo en `reports/screenshots/test_demo_fallo_login_con_un_texto_que_no_existe.png`.

Si la fila sale en rojo con su mensaje y su captura, el reporte funciona. Si en una corrida normal (`-m "not datos_remotos"`) esta prueba se ejecutara, el hook de `OPCIONALES` está mal configurado: debe aparecer como `SKIPPED`.

### 8.16 Accesibilidad: modo oscuro, tamaño de letra y alto contraste

**Qué comprueba:** tres ajustes de accesibilidad del sistema Android, cambiados con `adb` mientras la app está abierta.

- **Modo oscuro del sistema:** con el tema de la app en "Sistema", cambia el modo noche del emulador a `yes` y luego a `no`, y comprueba con el brillo de un píxel del fondo (`utils/pixels.py`, receta 8.10) que el fondo se oscurece y se aclara.
- **Tamaño de letra:** mide la altura de un texto con `font_scale` 1.0 y con 1.5, y comprueba con `assert` que crece.
- **Alto contraste de texto:** activa `high_text_contrast_enabled`, compara una captura antes y después y reporta cuántos píxeles cambiaron. Si no cambia ninguno, la prueba se salta explicando por qué.

**Qué necesita tu app:**

- Para el modo oscuro: que su selector de tema tenga la opción "Sistema" (seguir al sistema) y que la app la respete. En BreakU el tema se elige en Perfil con radios cuyo `testTag` es `profile_theme_system`, `profile_theme_light` y `profile_theme_dark`. Si tu app solo tiene claro y oscuro fijos, esa prueba no aplica.
- Para el tamaño de letra: que los textos usen `sp` (el valor por defecto de `MaterialTheme.typography`). Un texto con tamaño fijo en `dp` no crece. En BreakU el título de la pantalla de login ("BreakU") no cambia de tamaño con la letra grande: mide 105 px con `font_scale` 1.0 y 105 px con 1.5. Por eso la prueba mide otro elemento, el texto del botón de login, que pasa de 42 px a 65 px. Si el primer elemento que elijas tampoco crece, prueba con otro texto (un subtítulo o un botón) antes de pensar que la prueba falla.
- Para el alto contraste: nada. Ese ajuste lo dibuja el sistema Android, no la app (ver los avisos al final).

Antes de empezar: `bottom_bar.py` y `profile_page.py` salen de la receta 8.14 (paso 8.14.4) y `utils/pixels.py` de la receta 8.10. Son las páginas de BreakU: si tu app tiene otras, cambia `BottomBar(...).open("perfil")`, `ProfilePage` y `select_theme("system")` por las equivalentes de la tuya (en `profile_page.py`, `select_theme` busca el `testTag` `profile_theme_<modo>`). Agrega también el marcador `accesibilidad` a `pytest.ini` (paso 5.2) y a `OPCIONALES` (paso 5.8), como en 8.15, y reemplaza `[yourLoginButtonText]` por el texto del botón de tu pantalla de login.

#### 8.16.1 Agregar a `appium-tests/utils/adb.py`

Al final del archivo, sin tocar las funciones que ya tiene. Cada ajuste tiene su lectura y su escritura, para poder restaurar el valor original. `None` significa "el ajuste no estaba definido" (`settings get` responde `null`): en ese caso se borra en vez de poner un valor.

```python
def night_mode():
    """Modo noche del sistema: 'yes', 'no' o 'auto' (lee `cmd uimode night`)."""
    salida = shell("cmd", "uimode", "night").stdout.strip().lower()
    return salida.split(":")[-1].strip() if salida else "no"


def set_night_mode(valor):
    shell("cmd", "uimode", "night", valor)


def font_scale():
    valor = shell("settings", "get", "system", "font_scale").stdout.strip()
    return valor if valor and valor != "null" else None


def set_font_scale(valor):
    if valor is None:
        shell("settings", "delete", "system", "font_scale")
    else:
        shell("settings", "put", "system", "font_scale", str(valor))


def high_text_contrast():
    valor = shell("settings", "get", "secure", "high_text_contrast_enabled").stdout.strip()
    return valor if valor and valor != "null" else None


def set_high_text_contrast(valor):
    if valor is None:
        shell("settings", "delete", "secure", "high_text_contrast_enabled")
    else:
        shell("settings", "put", "secure", "high_text_contrast_enabled", str(valor))
```

- `night_mode()` lee `adb shell cmd uimode night`, que responde `Night mode: no`, `Night mode: yes` o `Night mode: auto`, y devuelve solo la última palabra.
- `font_scale()` y `high_text_contrast()` leen con `settings get`; el primero está en el espacio `system` y el segundo en `secure`.

#### 8.16.2 Crear `appium-tests/tests/test_18_accesibilidad.py`

```python
"""Ajustes de accesibilidad del sistema (solo emulador): modo oscuro, tamano de letra y alto contraste.

Son pruebas opcionales: se corren con -m accesibilidad o RUN_ACCESIBILIDAD=1.
Cada ajuste se restaura al terminar aunque la prueba falle.
"""
import time
from io import BytesIO

import pytest
from PIL import Image, ImageChops

from pages.base_page import by_text
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage
from utils import adb, media

BRILLO_FONDO_CLARO = 200
BRILLO_FONDO_OSCURO = 60
# Texto de un elemento que SI crezca con la letra. Se mide el boton de login y no el titulo de la app:
# el titulo de BreakU ("BreakU") mide lo mismo con font_scale 1.0 y 1.5.
TEXTO_ESTABLE = "[yourLoginButtonText]"


@pytest.fixture
def modo_noche():
    original = adb.night_mode()
    yield adb
    adb.set_night_mode(original)


@pytest.fixture
def letra():
    original = adb.font_scale()
    yield adb
    adb.set_font_scale(original)


@pytest.fixture
def alto_contraste():
    original = adb.high_text_contrast()
    yield adb
    adb.set_high_text_contrast(original)


def altura_estable(driver, texto, intentos=20):
    """Altura del texto, esperando a que dos lecturas seguidas coincidan tras el cambio de ajuste."""
    anterior = None
    for _ in range(intentos):
        time.sleep(1)
        try:
            actual = driver.find_element(*by_text(texto)).rect["height"]
        except Exception:
            actual = None
        if actual is not None and actual == anterior:
            return actual
        anterior = actual
    pytest.fail(f"la altura de '{texto}' no se estabilizo (ultima lectura: {anterior})", pytrace=False)


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_modo_oscuro_del_sistema_oscurece_y_aclara_el_fondo(sesion_iniciada, modo_noche):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()
    perfil.select_theme("system")
    perfil.wait_theme_selected("system")

    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    claro = perfil.background_brightness()
    media.save_screenshot(sesion_iniciada, "accesibilidad_modo_noche_no")

    modo_noche.set_night_mode("yes")
    perfil.wait_background_darker_than(BRILLO_FONDO_OSCURO)
    oscuro = perfil.background_brightness()
    media.save_screenshot(sesion_iniciada, "accesibilidad_modo_noche_si")

    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    print(f"brillo del fondo: claro={claro}, oscuro={oscuro}")
    assert oscuro < claro


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_letra_grande_aumenta_la_altura_del_texto(driver, letra):
    LoginPage(driver).wait_loaded()

    letra.set_font_scale(1.0)
    normal = altura_estable(driver, TEXTO_ESTABLE)
    media.save_screenshot(driver, "accesibilidad_letra_1_0")

    letra.set_font_scale(1.5)
    grande = altura_estable(driver, TEXTO_ESTABLE)
    media.save_screenshot(driver, "accesibilidad_letra_1_5")

    print(f"altura de '{TEXTO_ESTABLE}': font_scale 1.0 = {normal}px, font_scale 1.5 = {grande}px")
    assert grande > normal, f"con letra 1.5 el texto mide {grande}px y con 1.0 mide {normal}px: no crecio"


def diferencia_de_pixeles(png_a, png_b):
    a = Image.open(BytesIO(png_a)).convert("RGB")
    b = Image.open(BytesIO(png_b)).convert("RGB")
    caja = ImageChops.difference(a, b).getbbox()
    if caja is None:
        return 0
    diff = ImageChops.difference(a, b).convert("L").point(lambda v: 255 if v > 8 else 0)
    return sum(diff.histogram()[255:])


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_alto_contraste_de_texto_cambia_la_captura_o_se_documenta(driver, alto_contraste):
    LoginPage(driver).wait_loaded()
    alto_contraste.set_high_text_contrast(0)
    time.sleep(3)
    antes = driver.get_screenshot_as_png()
    media.save_screenshot(driver, "accesibilidad_contraste_0")

    alto_contraste.set_high_text_contrast(1)
    time.sleep(3)
    despues = driver.get_screenshot_as_png()
    media.save_screenshot(driver, "accesibilidad_contraste_1")

    cambiados = diferencia_de_pixeles(antes, despues)
    print(f"pixeles distintos entre contraste 0 y 1: {cambiados}")
    if cambiados == 0:
        pytest.skip(
            "high_text_contrast_enabled=1 no cambio ningun pixel de la captura: la app (Compose) "
            "no reacciona a este ajuste del sistema; el contraste solo cambia con el tema 'HIGH_CONTRAST' propio de la app"
        )
    assert cambiados > 0
```

Cómo funciona:

- Las tres fixtures (`modo_noche`, `letra`, `alto_contraste`) leen el valor original antes de la prueba y lo restauran después del `yield`. Esa parte se ejecuta siempre, pase o falle la prueba, así el emulador queda como estaba.
- `altura_estable` espera a que dos lecturas seguidas (una por segundo) den la misma altura: tras cambiar `font_scale` el sistema tarda en redibujar la app, y medir demasiado pronto daría el valor viejo.
- En la prueba de modo oscuro, `wait_background_darker_than` y `wait_background_lighter_than` (de `ProfilePage`, paso 8.14.4) esperan con polling hasta que el brillo del fondo cruza el umbral, sin pausas fijas.
- En la de alto contraste, `diferencia_de_pixeles` cuenta los píxeles cuya luminosidad cambió en más de 8 niveles entre las dos capturas. Si son 0, la prueba se salta con un mensaje que explica que la app no reacciona a ese ajuste. Así no asume que tiene efecto.
- Cada estado deja una captura con `media.save_screenshot` (paso 5.5).

#### 8.16.3 Correr la prueba

Solo en el emulador, con el servidor Appium corriendo (paso 6):

```powershell
python -m pytest tests/ -v -m accesibilidad -s
```

`-s` hace que se vean los valores medidos. También se puede pedir con `RUN_ACCESIBILIDAD=1` en lugar de `-m`.

**Qué debe verse si funcionó:**

```text
tests/test_18_accesibilidad.py::test_modo_oscuro_del_sistema_oscurece_y_aclara_el_fondo brillo del fondo: claro=255, oscuro=19
PASSED
tests/test_18_accesibilidad.py::test_letra_grande_aumenta_la_altura_del_texto altura de '[yourLoginButtonText]': font_scale 1.0 = 42px, font_scale 1.5 = 65px
PASSED
tests/test_18_accesibilidad.py::test_alto_contraste_de_texto_cambia_la_captura_o_se_documenta pixeles distintos entre contraste 0 y 1: 73893
PASSED
```

Los números exactos dependen de tu app y de la resolución del emulador. Lo que importa es que el brillo oscuro sea mucho menor que el claro, que la altura con 1.5 sea mayor que con 1.0, y que el alto contraste cambie algunos píxeles (o que la prueba aparezca como `SKIPPED` con su explicación).

En `reports/screenshots/` quedan estas capturas:

- `accesibilidad_modo_noche_no.png` y `accesibilidad_modo_noche_si.png`: la pantalla de Perfil con fondo claro y con fondo oscuro.
- `accesibilidad_letra_1_0.png` y `accesibilidad_letra_1_5.png`: el login con letra normal y con letra grande (los campos y el botón se ven más grandes y el subtítulo pasa a dos líneas).
- `accesibilidad_contraste_0.png` y `accesibilidad_contraste_1.png`: el login sin y con alto contraste. Con el ajuste activo, Android dibuja cada texto con un contorno y un fondo oscuro detrás.

Avisos:

- **Usa solo el emulador.** Estas pruebas cambian ajustes globales del sistema (modo noche, escala de letra, contraste). No las corras contra el teléfono de nadie.
- **Los ajustes se restauran siempre.** Las fixtures los devuelven a su valor original aunque la prueba falle. Aun así, si cortas la ejecución a la fuerza (cerrar la terminal, por ejemplo), el emulador puede quedar con la letra grande o en modo noche: mira el paso 10 para dejarlo como estaba.
- **El alto contraste lo dibuja el sistema Android, no la app.** La prueba demuestra que el ajuste se aplica y cambia lo que se ve en pantalla, no que la app implemente un modo de alto contraste propio. Ese tema propio (en BreakU, `HIGH_CONTRAST`) se prueba aparte, como el tema oscuro en el paso 8.14.4.
- **No asumas que un ajuste tiene efecto.** Por eso la prueba de contraste se salta con un mensaje claro en vez de fallar si no cambia nada, y la de letra mide un elemento que se sabe que crece.

---

## Paso 9. Appium Inspector (opcional)

El Inspector es una interfaz web para explorar la app: muestra la pantalla, el árbol de elementos y los atributos de cada uno. Sirve para ver qué `testTag` llegó a Appium antes de escribir una prueba. Se usa con un servidor distinto al normal, así que no lo arranques a la vez en el mismo puerto.

### 9.1 Instalar el plugin (una sola vez)

```powershell
appium plugin install inspector
appium plugin list --installed
```

Si al arrancar aparece `Could not load plugin 'inspector' ... Cannot find module '@appium/logger'`, falta esa dependencia dentro del plugin. Se repara instalando solo esa versión:

```powershell
cd $env:USERPROFILE\.appium\node_modules\appium-inspector-plugin
npm install --no-save --ignore-scripts "@appium/logger@2.0.12"
```

### 9.2 Arrancar el servidor con el plugin

```powershell
appium --port 4723 --use-plugins=inspector --allow-cors
```

En el arranque debe aparecer `AppiumInspectorPlugin has been successfully loaded` y `inspector@... (ACTIVE)`.

### 9.3 Abrir el Inspector

En el navegador: `http://localhost:4723/inspector`. Si da 404, el plugin no cargó: revisa el log del servidor.

### 9.4 Poner las capabilities

Con el emulador abierto, en "Capability Builder" usa "Edit Raw JSON", pega esto (son las de `config.py`, con el prefijo `appium:`), guarda y pulsa "Start Session":

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:udid": "emulator-5554",
  "appium:appPackage": "[yourpackageid]",
  "appium:appActivity": "[yourMainActivity]",
  "appium:noReset": true,
  "appium:forceAppLaunch": true,
  "appium:appWaitActivity": "*"
}
```

### 9.5 Ver los `testTag`

Se abre la pantalla de la app. En "App Source" selecciona un elemento (o haz clic sobre la captura): los `testTag` aparecen como `resource-id` (por ejemplo `login_email`). El panel "Selected Element" muestra sus atributos, límites y selectores sugeridos.

### 9.6 Cerrar la sesión

Pulsa "Quit Session" antes de correr las pruebas: un dispositivo solo admite una sesión a la vez. Después vuelve a arrancar el servidor normal (`appium --port 4723`).

**Cómo saber que funcionó:** el Inspector muestra la pantalla de tu app y, al seleccionar un elemento etiquetado, su `resource-id` es el nombre de tu `testTag`.

---

## Paso 10. Errores comunes y cómo resolverlos

**`adb` no se reconoce en PowerShell (fuera del PATH).** Agrega `platform-tools` al PATH (paso 1.5) y abre una PowerShell nueva. Mientras tanto, `config.adb_path()` también busca `adb` en `ANDROID_HOME`, `ANDROID_SDK_ROOT` y `%LOCALAPPDATA%\Android\Sdk`, pero Appium sí necesita `ANDROID_HOME`.

**Dispositivo no encontrado / hay dos dispositivos conectados.** Appium puede elegir el equivocado o no ver ninguno. Revisa y fija siempre el dispositivo:

```powershell
adb devices
$env:UDID = "emulator-5554"
```

Si aparece `offline` o `unauthorized`, reinicia el servidor de adb: `adb kill-server` y luego `adb start-server`.

**El diálogo "Allow [app] to send notifications" tapa la app.** En Android 13 o superior la app pide el permiso de notificaciones al abrir y el diálogo cubre la pantalla de login. `clear_app_data` en `conftest.py` ya lo evita concediéndolo después de limpiar los datos. Si lo ves a mano:

```powershell
adb -s emulator-5554 shell pm grant [yourpackageid] android.permission.POST_NOTIFICATIONS
```

**Connection refused en el puerto 4723.** El servidor Appium no está corriendo. Levántalo con `appium --port 4723` y espera unos 20 segundos.

**No se encuentra un `testTag` (`TimeoutException` en `visible(...)`).** Causas habituales: el APK instalado es viejo (vuelve a compilar e instalar, paso 4.3), falta `testTagsAsResourceId` en `MainActivity` (paso 4.1), o el elemento está dentro de un diálogo, que no hereda los tags (usa `android.widget.EditText` y el texto del botón). Confírmalo con el Inspector (paso 9).

**Las pruebas aterrizan en el launcher o no abren la app.** Revisa `APP_PACKAGE` y `APP_ACTIVITY` en `config.py`. El nombre de la actividad debe ser el completo (con el paquete) y el paquete debe ser el que aparece en `adb shell pm list packages`.

**Los plugins no cargan: `Cannot find module '@appium/logger'`.** Es un fallo de dependencias de los plugins `inspector` e `images`. Se instala esa versión dentro de la carpeta del plugin:

```powershell
cd $env:USERPROFILE\.appium\node_modules\appium-inspector-plugin
npm install --no-save --ignore-scripts "@appium/logger@2.0.12"
```

Para el plugin `images`, la carpeta es `$env:USERPROFILE\.appium\node_modules\@appium\images-plugin`.

**"System UI isn't responding".** El emulador está sobrecargado, sobre todo justo después de arrancar o reiniciar. Toca "Wait" y espera hasta que la carga baje:

```powershell
adb -s emulator-5554 shell uptime
```

Cuando el primer número de `load average` sea menor a 3, corre las pruebas. Si se repite, usa "Cold Boot Now" desde el Device Manager.

**Las pruebas se quedan pegadas o fallan con "reinicia el emulador".** Un comando `adb` de preparación no respondió en 30 segundos (`ADB_TIMEOUT`). Reinicia el emulador:

```powershell
adb -s emulator-5554 reboot
```

**Celular físico: `SecurityException ... WRITE_SECURE_SETTINGS` al abrir la sesión.** Falta activar "Depuración USB (ajustes de seguridad)" en Opciones de desarrollador (paso 1.6).

**Celular físico: `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`.** Falta activar "Instalar vía USB" (paso 1.6), o apareció un cuadro de instalación en el teléfono y no se aceptó. Mira la pantalla del teléfono durante la primera sesión: Appium instala tres apps auxiliares y cada una puede pedir confirmación.

**Celular físico: `INSTALL_FAILED_NO_MATCHING_ABIS`.** El APK solo trae las librerías del emulador (`x86_64`). Compílalo con `.\gradlew :androidApp:assembleDevDebug`, que incluye ARM, e instálalo de nuevo (paso 1.6).

**Celular físico: no se encuentra el login pero la app está abierta.** Puede ser que el teléfono esté bloqueado (la captura sale negra o con la pantalla de bloqueo): desbloquéalo y activa "Permanecer activo". O que la app instalada sea vieja y no tenga los `testTag`: reinstala el APK nuevo (paso 1.6).

**Dos dispositivos: `instrumentation process cannot be initialized within 30000ms`.** El emulador está lento. La prueba de dos dispositivos ya sube los tiempos de arranque a 90 segundos (receta 8.14); si sigue fallando, espera a que baje la carga del emulador o reinícialo.

**El panel de notificaciones quedó abierto.** Tapa la app y no se encuentra el login. Cada prueba lo cierra al empezar; para cerrarlo a mano:

```powershell
adb -s emulator-5554 shell cmd statusbar collapse
```

**El emulador se quedó sin internet.** Si una ejecución se corta a mitad de la prueba sin internet, restaura la red:

```powershell
adb -s emulator-5554 shell svc wifi enable
adb -s emulator-5554 shell svc data enable
```

**La letra o el modo oscuro del emulador quedó cambiado.** Si una ejecución de la receta 8.16 se corta a la fuerza, el emulador puede quedar con la letra grande, en modo noche o con alto contraste. Restáuralo (el valor original de `high_text_contrast_enabled` suele ser `null`, es decir, sin definir):

```powershell
adb -s emulator-5554 shell settings put system font_scale 1.0
adb -s emulator-5554 shell cmd uimode night no
adb -s emulator-5554 shell settings delete secure high_text_contrast_enabled
```

Compruébalo con `adb -s emulator-5554 shell settings get system font_scale` (debe dar `1.0`) y `adb -s emulator-5554 shell cmd uimode night` (debe dar `Night mode: no`).

**El permiso de notificaciones quedó revocado.** Si el emulador se corta a mitad de la prueba de permisos, restáuralo con el comando `pm grant` de arriba. Revocarlo hace que Android cierre la app.

**La pantalla quedó en horizontal.**

```powershell
adb -s emulator-5554 shell settings put system user_rotation 0
```

**`/inspector` da 404.** El servidor se arrancó sin `--use-plugins=inspector` o el plugin no pudo cargar. Revisa el log del servidor (paso 9).

**La prueba `images` se salta.** El servidor no tiene el plugin `images`. Instálalo con `appium plugin install images` y arráncalo con `appium --port 4723 --use-plugins=images`.

**El Inspector deja el emulador raro.** Si justo después de cerrar su sesión el smoke test falla, espera unos segundos y repite.

---

## Lista de comprobación final

- [ ] `adb devices` lista tu emulador con `device`.
- [ ] `appium driver doctor uiautomator2` sin ✖ en lo necesario.
- [ ] `python -m pytest --version` muestra `pytest 9.2.0`.
- [ ] La app compilada tiene `testTagsAsResourceId` y `testTag` en los elementos de login.
- [ ] `python smoke_test.py` imprime `Paquete actual: com.android.settings`.
- [ ] `python -m pytest tests/test_01_login_usuario.py -v` termina con `passed`.
- [ ] Existe `reports/report.html`.
- [ ] (Opcional) Con un celular preparado, `python -m pytest tests/ -v -m dos_dispositivos` termina con `passed` (receta 8.14).
- [ ] (Opcional) `python -m pytest tests/ -v -m demo_fallo` termina con `1 failed` y el reporte muestra el mensaje y la captura (receta 8.15).
- [ ] (Opcional) `python -m pytest tests/ -v -m accesibilidad` termina con `passed` y el emulador queda con letra 1.0 y modo noche `no` (receta 8.16).
