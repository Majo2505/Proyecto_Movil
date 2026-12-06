# Pruebas Appium de BreakU

Pruebas automáticas de la app Android de BreakU hechas con Appium, Python y pytest. Se ejecutan sobre un emulador y simulan lo que haría una persona: escribir, tocar, desplazarse, girar la pantalla o quedarse sin internet. Prueban la app como caja negra, sin mirar su código.

Hay dos niveles de prueba:

- **Nivel usuario:** un flujo completo, por ejemplo iniciar sesión o cerrar sesión.
- **Nivel interfaz:** un elemento cambia de estado, por ejemplo "Unirse" pasa a "Unido" o aparece una fila nueva.

## Cómo funciona

```
Script Python (pytest) -> Servidor Appium (puerto 4723) -> Driver UiAutomator2 -> Emulador con BreakU
```

La app expone sus elementos con `testTag` de Compose y `testTagsAsResourceId` (solo Android, en `MainActivity.kt`). Los diálogos son ventanas aparte, así que sus campos se ubican por tipo y sus botones por texto.

## Requisitos

- Windows con PowerShell.
- Node 24, JDK 21 y Python 3.14 (probado con estas versiones).
- Android SDK con `ANDROID_HOME` y `adb` en el PATH.
- Appium 3.9 con el driver `uiautomator2` 8.7 (`appium driver list --installed`).
- Un emulador Android (el proyecto usa el AVD `Pixel_9`) con la app de desarrollo instalada (`ucb.edu.bo.dev`).
- Internet en el emulador, con resolución de nombres (DNS): la app inicia sesión con Firebase Auth y lee Firestore y Realtime Database.
- Idioma del sistema del emulador en español (es-BO): las pruebas comparan textos en español.
- Las cuentas de prueba `estudiante@ucb.edu.bo` y `estudiante.b@ucb.edu.bo` deben existir en Firebase Auth, con la misma contraseña.
- La variable de entorno `TEST_PASSWORD` con esa contraseña. No tiene valor por defecto: sin ella, las pruebas fallan al arrancar con un mensaje claro. No la escribas en archivos del repositorio.

`ffmpeg`, `bundletool` y `gstreamer` no hacen falta.

## Instalación

Desde la raíz del repositorio:

```powershell
cd appium-tests
pip install -r requirements.txt
```

Compilar e instalar la app de desarrollo en el emulador:

```powershell
cd ..
.\gradlew :androidApp:assembleDevDebug
adb -s emulator-5554 install -r androidApp\build\outputs\apk\dev\debug\androidApp-dev-debug.apk
cd appium-tests
```

## Cómo correr las pruebas

**El emulador debe estar en español (es-BO) como idioma del sistema** antes de correr las pruebas, porque comparan textos en español. Elegir el idioma solo para la app no sirve: cada prueba hace `pm clear`, que borra el idioma por app.

Terminal 1, servidor Appium:

```powershell
appium --port 4723
```

Terminal 2, desde `appium-tests`:

```powershell
$env:UDID = "emulator-5554"
$env:TEST_PASSWORD = "<contraseña de las cuentas de prueba>"
python -m pytest tests/ -v -m "not datos_remotos"
```

Siempre hay que fijar el `UDID` si hay más de un dispositivo conectado (por defecto es `emulator-5554`).

### Marcadores

| Marcador | Qué agrupa |
|---|---|
| `usuario` | Flujos completos a nivel usuario |
| `interfaz` | Cambios de estado y elementos de la interfaz |
| `dispositivo` | Acciones del dispositivo: girar, segundo plano, red, notificaciones |
| `datos_remotos` | Escribe en Firestore y no se puede deshacer desde la app |
| `demo` | Recorrido con capturas por paso y video |
| `push` | Prueba opcional del panel de notificaciones (no corre por defecto) |
| `images` | Prueba opcional que compara capturas con el plugin `images` (no corre por defecto) |
| `dos_dispositivos` | Prueba opcional con dos dispositivos; necesita `UDID_B` (no corre por defecto) |
| `demo_visual` | Demo con pausas para el video: sin internet y girar la pantalla (no corre por defecto) |
| `accesibilidad` | Ajustes de accesibilidad del sistema: modo oscuro, letra grande y contraste (no corre por defecto) |

Ejemplos:

```powershell
python -m pytest tests/ -v -m usuario
python -m pytest tests/ -v -m "interfaz and not datos_remotos"
python -m pytest tests/ -v -m dispositivo
python -m pytest tests/ -v -m demo
python -m pytest tests/test_04_social.py -v
python -m pytest tests/ -v -m push
python -m pytest tests/ -v          # incluye crear actividad (escribe en Firestore)
```

Las pruebas opcionales también se activan con una variable de entorno: `$env:RUN_PUSH = "1"` para `push` y `$env:RUN_IMAGES = "1"` para `images`.

### Variables de entorno

Todas tienen valor por defecto.

| Variable | Por defecto | Para qué |
|---|---|---|
| `UDID` | `emulator-5554` | Dispositivo que se usa |
| `APP_PACKAGE` | `ucb.edu.bo.dev` | Paquete de la app |
| `APP_ACTIVITY` | `ucb.edu.bo.MainActivity` | Actividad principal |
| `APPIUM_URL` | `http://127.0.0.1:4723` | Servidor Appium |
| `EXPLICIT_WAIT` | `15` | Segundos de espera explícita |
| `ADB_TIMEOUT` | `30` | Límite de los comandos `adb` de preparación |
| `NETWORK_WAIT` | `45` | Espera al apagar o encender la red |
| `TEST_EMAIL` | `estudiante@ucb.edu.bo` | Cuenta de prueba (debe existir en Firebase Auth) |
| `TEST_EMAIL_B` | `estudiante.b@ucb.edu.bo` | Segunda cuenta, para la prueba con dos dispositivos |
| `TEST_PASSWORD` | ninguno (obligatoria) | Contraseña de las cuentas de prueba |
| `UDID_B` | ninguno | Segundo dispositivo, solo para `dos_dispositivos` |
| `REPORTS_DIR` | `reports` | Carpeta de salida |

### Prueba de humo

Comprueba que Appium controla el emulador (abre Ajustes y guarda una captura):

```powershell
python smoke_test.py
```

## Appium Inspector (opcional)

El Inspector es una interfaz web para explorar la app con Appium: muestra la pantalla, el árbol de elementos y los atributos de cada uno. Sirve para descubrir qué `testTag` tiene cada elemento antes de escribir una prueba. Es opcional: las pruebas se corren con el servidor normal (`appium --port 4723`).

**1. Instalar el plugin (una sola vez):**

```powershell
appium plugin install inspector
appium plugin list --installed
```

Si al arrancar el servidor aparece `Could not load plugin 'inspector' ... Cannot find module '@appium/logger'`, falta esa dependencia dentro del plugin. Se repara así, instalando solo esa versión:

```powershell
cd $env:USERPROFILE\.appium\node_modules\appium-inspector-plugin
npm install --no-save --ignore-scripts "@appium/logger@2.0.12"
```

**2. Arrancar el servidor con el plugin** (en lugar del servidor normal, no a la vez en el mismo puerto):

```powershell
appium --port 4723 --use-plugins=inspector --allow-cors
```

En el arranque debe aparecer `AppiumInspectorPlugin has been successfully loaded` y `inspector@... (ACTIVE)`.

**3. Abrir el Inspector** en el navegador: `http://localhost:4723/inspector`. Si da 404, el plugin no cargó: revisa el log del servidor.

**4. Poner las capabilities.** Con el emulador abierto, en "Capability Builder" usa el botón "Edit Raw JSON", pega esto (son las de `config.py`, con el prefijo `appium:`), guarda y pulsa "Start Session":

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:udid": "emulator-5554",
  "appium:appPackage": "ucb.edu.bo.dev",
  "appium:appActivity": "ucb.edu.bo.MainActivity",
  "appium:noReset": true,
  "appium:forceAppLaunch": true,
  "appium:appWaitActivity": "*"
}
```

**5. Ver los `testTag` de BreakU.** Se abre la pantalla de la app. En "App Source" busca o selecciona un elemento (también puedes hacer clic sobre la captura): los `testTag` aparecen como `resource-id` (por ejemplo `login_email`, `login_password`, `login_submit` o `tab_social`) y, al seleccionar un elemento, el panel "Selected Element" muestra sus atributos, límites y selectores sugeridos. Los diálogos y los gestos se pueden probar desde las pestañas "Gestures" y "Commands".

**6. Cerrar la sesión.** Pulsa "Quit Session" antes de correr las pruebas: un dispositivo solo admite una sesión a la vez. Si justo después el emulador se comporta raro (por ejemplo, el smoke test no encuentra Ajustes), espera unos segundos y repite.

Lo que se comprobó en este proyecto: el plugin instala, el servidor lo carga, `/inspector` responde con la interfaz y sus archivos estáticos, y desde esa interfaz se abre una sesión real con BreakU y se ve el árbol con los `resource-id`.

## Plugin images (opcional)

El plugin `images` compara capturas entre sí. La prueba `test_14_imagenes.py` saca capturas del tema claro y oscuro de Perfil y usa `getSimilarity`: dos capturas del mismo tema dan un puntaje de `1.0`, y claro contra oscuro da alrededor de `-0.92` (la correlación es negativa porque los colores son casi opuestos). Es opcional y no corre por defecto, porque necesita un servidor arrancado con el plugin.

**1. Instalar el plugin (una sola vez):**

```powershell
appium plugin install images
```

Igual que el Inspector, puede quedar sin la dependencia `@appium/logger` (el servidor dice `Could not load plugin 'images'`). Se repara instalando solo esa versión dentro del plugin:

```powershell
cd $env:USERPROFILE\.appium\node_modules\@appium\images-plugin
npm install --no-save --ignore-scripts "@appium/logger@2.0.12"
```

**2. Arrancar el servidor con el plugin** (en lugar del normal) y correr la prueba:

```powershell
appium --port 4723 --use-plugins=images
python -m pytest tests/ -v -m images
```

En el arranque debe aparecer `images@... (ACTIVE)`. Si el servidor no tiene el plugin, la prueba se salta con un mensaje claro en lugar de fallar. Se puede cargar junto con el Inspector (`--use-plugins=inspector,images`), aunque en este proyecto se comprobaron por separado.

El plugin trae sus propios binarios de OpenCV y `sharp`, así que no hace falta instalar nada más.

## Reporte, capturas y video

Todo queda en `appium-tests\reports\` (no se versiona).

- **Reporte HTML:** `reports\report.html`, con las capturas de los fallos incluidas.

  ```powershell
  start reports\report.html
  ```

- **Capturas:** `reports\screenshots\`. Los fallos se guardan con el nombre de la prueba, y la demo con un nombre por paso (`demo_01_login.png`, `demo_02_pestana_inicio.png`, ...).
- **Video:** `reports\videos\demo_completa.mp4`, grabado con `start_recording_screen`. No necesita `ffmpeg`.

  ```powershell
  start reports\videos\demo_completa.mp4
  ```

## Pruebas y capacidad de Appium que demuestran

| Archivo | Prueba | Capacidad |
|---|---|---|
| `test_01_login_usuario.py` | Login válido llega a Inicio | Encontrar elementos, escribir, tocar, esperas explícitas |
| | Login inválido, 7 casos con `parametrize` (correo mal escrito, vacío, sin dominio, solo espacios; clave corta, vacía, de cinco espacios) | Pruebas parametrizadas con `ids` legibles |
| | Credenciales incorrectas, 3 casos (clave incorrecta, clave de seis espacios, correo sin cuenta) muestran "Correo o contraseña incorrectos" | Verificar el mensaje real de Firebase Auth |
| | Correo con espacios alrededor llega a Inicio | Verificar el comportamiento real de la app |
| `test_02_login_interfaz.py` | El botón de ojo muestra y oculta la clave | Estado de un elemento |
| `test_03_navegacion.py` | Navegación por las cinco pestañas | Navegación y estado seleccionado |
| `test_04_social.py` | Unirse pasa a Unido y suma un participante | Cambio de texto y contador |
| | Desunirse vuelve a Unirse y restaura el contador | Cambio de texto y contador |
| | Crear actividad hace aparecer la tarjeta (`datos_remotos`) | Formularios en diálogos y scroll hasta un elemento |
| `test_05_horario.py` | Agregar una clase hace aparecer la fila | Aparece una fila nueva y luego se elimina |
| `test_06_perfil.py` | Tema oscuro: radio seleccionado y fondo más oscuro | Captura y color de un píxel (Pillow) |
| | Cerrar sesión vuelve al Login | Flujo completo |
| `test_07_gestos.py` | Scroll en Sugerencias oculta y vuelve a mostrar la primera tarjeta | `mobile: scrollGesture` |
| | Swipe en Sugerencias muestra la última tarjeta | `mobile: swipeGesture` |
| | Mantener presionada una sugerencia no abre el temporizador | `mobile: longClickGesture` |
| `test_08_dispositivo.py` | Girar la pantalla conserva la pestaña activa | Orientación del dispositivo |
| | Segundo plano y volver conserva la pantalla | Tecla Inicio y `activate_app` |
| `test_09_offline.py` | Sin internet aparece y desaparece el banner offline | Control de red del emulador con `adb` |
| `test_10_demo_completa.py` | Demo: login, pestañas, detalle de evento y cierre de sesión | Capturas por paso y grabación de pantalla |
| `test_11_notificaciones.py` | Panel de notificaciones muestra un aviso (`push`) | `open_notifications` |
| `test_12_permisos.py` | Revocar y conceder el permiso de notificaciones se refleja en el sistema y en la app | `mobile: changePermissions`, `mobile: getPermissions` y `queryAppState` |
| `test_13_gestos_avanzados.py` | Fling lleva la lista de Sugerencias al final y de vuelta | `mobile: flingGesture` |
| | Arrastre con pausas mueve la lista de Sugerencias | W3C Actions (`PointerInput` táctil: apoyar, mover, pausar, soltar) |
| `test_14_imagenes.py` | Las capturas del tema claro y oscuro se distinguen con `getSimilarity` (`images`) | Plugin `images`: comparación de imágenes |

En total hay 42 pruebas: 30 corren por defecto (29 si se excluye `datos_remotos`) y 12 son opcionales (`test_11`, `test_14`, `test_16`, `test_17`, `test_18`, `test_19` y `test_20`), que se saltan salvo que actives su marcador o su variable.

Los gestos `mobile:` y los W3C Actions hacen lo mismo con ideas distintas. Un `mobile: scrollGesture`, `swipeGesture` o `flingGesture` es una sola orden de alto nivel propia de UiAutomator2 (solo Android): el dispositivo calcula el movimiento. Un gesto W3C Actions es el estándar de WebDriver: se describe el dedo paso a paso (apoyar, mover por tramos, pausar, soltar), sirve también en iOS y da control total de la trayectoria y el tiempo, pero hay que armarlo a mano (ver `drag` en `pages/base_page.py`).

La prueba de notificaciones publica una notificación local con `adb shell cmd notification post`. No es un push real de FCM: para eso haría falta el backend corriendo y el token del dispositivo, y la prueba dependería de servicios externos.

## Estructura

```
appium-tests/
  config.py            configuración por variables de entorno
  conftest.py          sesión, limpieza de datos, fixtures y reporte con capturas
  pytest.ini           opciones, reporte HTML y marcadores
  smoke_test.py        prueba de humo con Ajustes
  pages/               page objects (login, barra inferior, social, perfil, horario, sugerencias)
  utils/               adb, capturas y video, lectura de color por píxel
  tests/               las pruebas
  reports/             salida (no se versiona)
```

Cada prueba empieza con la app limpia (`pm clear`), el permiso de notificaciones concedido y el panel de notificaciones cerrado, y termina cerrando sesión si quedó dentro.

## Problemas comunes

**Hay dos dispositivos conectados.** Appium puede elegir el equivocado. Fija siempre el dispositivo:

```powershell
adb devices
$env:UDID = "emulator-5554"
```

**"System UI isn't responding".** El emulador está sobrecargado, sobre todo justo después de arrancar o reiniciar. Toca "Wait" y espera unos minutos hasta que la carga baje:

```powershell
adb -s emulator-5554 shell uptime
```

Cuando el primer número de `load average` sea menor a 3, corre las pruebas. Si se repite, usa "Cold Boot Now" desde el Device Manager.

**Las pruebas se quedan pegadas o fallan con "reinicia el emulador".** Un comando `adb` de preparación no respondió en 30 segundos. Reinicia el emulador:

```powershell
adb -s emulator-5554 reboot
```

**El panel de notificaciones quedó abierto.** Tapa la app y no se encuentra el login. Cada prueba lo cierra al empezar; para cerrarlo a mano:

```powershell
adb -s emulator-5554 shell cmd statusbar collapse
```

**La prueba "sin internet" necesita más de un corte.** Al apagar wifi y datos, Android reporta que no hay ninguna red y el ping falla, pero en alrededor de 1 de cada 4 cortes la app no muestra el banner. La causa está en `AndroidConnectivityObserver`: en `onLost` decide con `activeNetwork`, que durante ese callback puede seguir apuntando a la red que se está perdiendo, y no llega otro evento que lo corrija. El modo avión, otro orden de corte o una espera más larga no lo cambian. La prueba repite el corte (hasta 4 veces) y muestra con `-s` cuántos hicieron falta; si la app no reacciona en ninguno, falla. Una solución en la app sería llevar la cuenta de las redes disponibles en lugar de consultar `activeNetwork`.

**El emulador se quedó sin internet.** Si una ejecución se corta a mitad de la prueba sin internet, restaura la red (las pruebas ya la restauran al terminar, también si fallan):

```powershell
adb -s emulator-5554 shell svc wifi enable
adb -s emulator-5554 shell svc data enable
```

**El permiso de notificaciones quedó revocado.** La prueba de permisos lo vuelve a conceder siempre al terminar, pero si el emulador se corta a mitad de la prueba, restáuralo a mano (el `conftest.py` asume que está concedido). Revocarlo hace que Android cierre la app:

```powershell
adb -s emulator-5554 shell pm grant ucb.edu.bo.dev android.permission.POST_NOTIFICATIONS
```

**La pantalla quedó en horizontal.**

```powershell
adb -s emulator-5554 shell settings put system user_rotation 0
```

**La prueba `images` se salta.** El servidor no tiene el plugin `images`. Arráncalo con `--use-plugins=images` (ver la sección del plugin).

**`/inspector` da 404.** El servidor se arrancó sin `--use-plugins=inspector` o el plugin no pudo cargar. Revisa el log del servidor (ver la sección del Inspector).

**Connection refused en el puerto 4723.** El servidor Appium no está corriendo. Levántalo con `appium --port 4723` y espera unos 20 segundos.

**No se encuentra `login_email` o un `testTag`.** El APK instalado es viejo. Vuelve a compilar e instalar la app (ver Instalación).

**El login dice "No hay conexión a internet" aunque el emulador tiene red.** El emulador llega a internet por IP pero no resuelve nombres. Compruébalo con `adb -s emulator-5554 shell ping -c1 www.googleapis.com`. Si falla con `unknown host`, arranca el emulador con DNS explícito:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_9 -dns-server 8.8.8.8,8.8.4.4
```

**Las pruebas fallan con los textos en inglés.** El idioma del sistema del emulador no es el español: cámbialo en Ajustes, Sistema, Idiomas, y deja Español (Bolivia) primero. Elegir el idioma solo para la app no sirve, porque `pm clear` lo borra en cada prueba.

**Firestore es compartido.** La prueba "crear actividad" escribe una actividad en el Firestore del equipo y la app no permite borrarla. Por eso lleva el marcador `datos_remotos` y se excluye con `-m "not datos_remotos"`. Si la corres, borra después en la consola de Firebase (proyecto `breaku-ucb`, colección de actividades de Social) las que tengan título `[Appium] ...`.

Lo que sí escriben las pruebas en Realtime Database, y cómo lo dejan:

- **Unir y desunir (Social):** escribe en `activities_live`, y siempre deja al usuario desunido.
- **Iniciar sesión:** la app registra el token del dispositivo en `device_tokens/<token>` con el correo de prueba. Como cada prueba empieza con `pm clear`, el token cambia en cada una. Al terminar, cada prueba cierra sesión si quedó dentro, y la app borra ese nodo. Si una ejecución se corta antes del cierre, pueden quedar nodos sueltos: bórralos en la consola de Firebase (Realtime Database, `device_tokens`) buscando el correo `estudiante@ucb.edu.bo`.

Las demás pruebas, incluidas gestos, rotación, red y notificaciones, no escriben en servicios compartidos.

**El login recorta el correo, no la clave.** Un correo con espacios alrededor sí inicia sesión. Una clave de cinco espacios da "La contraseña debe tener al menos 6 caracteres", y una de seis espacios pasa esa validación pero Firebase Auth la rechaza con "Correo o contraseña incorrectos". Las pruebas reflejan ese comportamiento real.

**Las pruebas dependen de los datos de la base.** Sugerencias ordena las tarjetas por duración y los gestos buscan la primera, "Respiración guiada", y la última, "Partido improvisado", que vienen de la semilla de Sugerencias. Si alguien cambia esos datos en Firestore, hay que actualizar `pages/suggestions_page.py`.
