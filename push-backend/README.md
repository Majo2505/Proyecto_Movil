# push-backend

API en Node + Express que envía notificaciones push (FCM) a los dispositivos guardados en Realtime Database (`device_tokens/{token}` con `userId`, `email` y `platform`).

## Requisitos

- Node 18 o superior.
- Clave de cuenta de servicio de Firebase (Firebase Console, Configuración del proyecto, Cuentas de servicio, Generar nueva clave privada).
- Realtime Database habilitada en el proyecto `breaku-ucb`.

## Credenciales

La clave nunca se sube al repositorio. Se lee de una de estas dos formas:

1. Archivo `push-backend/serviceAccountKey.json` (ya está en `.gitignore`).
2. Variable de entorno `GOOGLE_APPLICATION_CREDENTIALS` con la ruta del archivo de la clave.

La URL de Realtime Database se toma de `DATABASE_URL`. Si no se define se usa `https://breaku-ucb-default-rtdb.firebaseio.com`. Debe coincidir con la URL que muestra la consola en Realtime Database (cambia si la base está en otra región).

## Cómo correrlo

```powershell
cd push-backend
npm install
npm start
```

Con la variable de entorno en lugar del archivo:

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\ruta\fuera\del\repo\clave.json"
npm start
```

El servidor escucha en `http://localhost:3000` (cambiar con `$env:PORT`).

## Endpoints

| Método | Ruta | Body | Qué hace |
|---|---|---|---|
| GET | `/health` | | Comprueba que el servidor está vivo |
| POST | `/send` | `titulo`, `contenido`, `icono` | Envía a todos los tokens |
| POST | `/send-to-user` | `userId`, `titulo`, `contenido`, `icono` | Envía solo a los tokens de ese usuario |

`titulo` y `contenido` son obligatorios; `icono` es opcional y es el nombre de un recurso drawable de la app; si la app no tiene ese recurso se usa el icono por defecto. Cada mensaje lleva `notification` y `data { titulo, contenido, icono }`, con `android.notification.channelId = notificaciones_generales`. Los tokens que Firebase reporta como inválidos se eliminan de `device_tokens`.

El `userId` es el que genera el login de la app (el correo en minúsculas).

## Ejemplos en PowerShell

```powershell
Invoke-RestMethod http://localhost:3000/health
```

A todos los dispositivos:

```powershell
$body = @{ titulo = "Hola"; contenido = "Prueba desde el backend"; icono = "ic_dialog_info" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:3000/send -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
```

A un usuario:

```powershell
$body = @{ userId = "ana@ucb.edu.bo"; titulo = "Hola"; contenido = "Solo para ti"; icono = "ic_dialog_info" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:3000/send-to-user -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
```

Con curl:

```powershell
curl.exe -X POST http://localhost:3000/send-to-user -H "Content-Type: application/json" -d "{\"userId\":\"ana@ucb.edu.bo\",\"titulo\":\"Hola\",\"contenido\":\"Solo para ti\",\"icono\":\"ic_dialog_info\"}"
```

## Casos de uso de BreakU

Brecha próxima:

```json
{
  "userId": "ana@ucb.edu.bo",
  "titulo": "Tu brecha empieza en 10 min",
  "contenido": "¿Qué tal un café?",
  "icono": "ic_dialog_info"
}
```

Alguien se unió a una actividad social:

```json
{
  "userId": "ana@ucb.edu.bo",
  "titulo": "Nueva persona en tu actividad",
  "contenido": "Alguien se unió a tu actividad social",
  "icono": "ic_dialog_info"
}
```

## Aviso automático al unirse a una actividad

Mientras el servidor está levantado, vigila `activities_live`. Cuando alguien se une a una actividad, el backend envía "Nueva persona en tu actividad" a las personas que ya estaban en esa actividad, nunca a quien se acaba de unir. Cuando alguien sale, envía "Alguien salió de tu actividad" a quienes se quedan en ella.

- Al arrancar solo lee el estado actual; no envía nada por los participantes que ya existían.
- Una actividad recién creada no notifica a nadie, porque solo tiene a su creador.
- Si la última persona sale de una actividad, no se envía nada, porque no queda nadie a quien avisar.
- Si el usuario no tiene dispositivos en `device_tokens`, no se envía nada.
- Solo funciona mientras `npm start` esté corriendo.
- Cada envío se registra en la terminal con el resultado (`enviados`, `fallidos`, `eliminados`).

## Aviso automático de actividad nueva

Mientras el servidor está levantado, también vigila la colección `activities` de Firestore. Cuando se crea una actividad nueva, envía "Nueva actividad en Social" con el título de la actividad a todos los dispositivos registrados.

- Al arrancar ignora las actividades que ya existen.
- Ignora las actividades precargadas (versión 1); solo avisa de las creadas por usuarios.
- El creador no se guarda en la actividad, así que el aviso también le llega a quien la creó.
- Las actividades de las pruebas automáticas de Appium también generan el aviso mientras el servidor esté corriendo.

## Datos iniciales de Firestore (seed)

Crea en Firestore los documentos de Sugerencias, Lugares, Descubre y Social con los mismos ids que usa la app (`suggestions`, `places`, `events`, `activities`). Cada colección tiene una versión (`updatedAt`): solo se escriben los documentos que faltan o que tienen una versión más vieja, así que se puede correr varias veces. Los eventos van en la versión 2 (con `description` e `imageUrl`).

```powershell
cd push-backend
npm install
npm run seed
```

Usa las mismas credenciales que el servidor (`serviceAccountKey.json` o `GOOGLE_APPLICATION_CREDENTIALS`). Firestore debe estar habilitado en el proyecto `breaku-ucb`. La app también sube estos datos sola en la primera sincronización con internet si faltan.

## Demo automática

Dispara uno de los dos casos contra el servidor ya levantado:

```powershell
npm run demo -- brecha
npm run demo -- actividad ana@ucb.edu.bo
npm run demo -- salida ana@ucb.edu.bo
npm run demo -- nueva
```

Los casos `actividad`, `salida` y `nueva` envían los mismos textos que los avisos automáticos de Social, para poder probarlos desde la terminal sin crear actividades.

Sin segundo argumento se envía a todos los dispositivos; con `userId`, solo a ese usuario.

## Probar en el emulador

- Usar un emulador con Google Play (Pixel con Play Store).
- Con la app en primer plano, la notificación la muestra la app; en segundo plano la muestra el sistema.
- Android 13 o superior: aceptar el permiso de notificaciones al abrir la app.
