# Reglas de Firebase

Las reglas viven en la carpeta `firebase/` del repositorio y se publican a mano en Firebase Console.

| Servicio | Archivo | Dónde se pega |
|---|---|---|
| Cloud Firestore | `firebase/firestore.rules` | Firestore Database, pestaña Rules, Publish |
| Realtime Database | `firebase/database.rules.json` | Realtime Database, pestaña Reglas, Publicar |

Ninguna regla tiene fecha de expiración.

## Por qué no se exige `request.auth`

El inicio de sesión de BreakU es simulado (`AuthRepositoryImpl`): no usa Firebase Authentication, así que `request.auth` siempre es nulo. Exigirlo dejaría la app sin sincronización, sin Social y sin push.

Como mitigación, el acceso se limita por ruta, forma y tamaño de los datos.

## Firestore

| Colección | Leer | Crear y actualizar | Borrar |
|---|---|---|---|
| `suggestions`, `places`, `events`, `activities` | Sí | Solo con los campos esperados y tamaños máximos | No |
| `moods` | Sí | Solo con `id`, `userId`, `mood`, `timestamp`, `updatedAt` | No |
| Cualquier otra | No | No | No |

En todas las colecciones el `id` debe coincidir con el nombre del documento y `updatedAt` no puede retroceder.

Si se agrega un campo a un documento, hay que agregarlo también en las reglas.

## Realtime Database

| Ruta | Usada por | Leer | Escribir |
|---|---|---|---|
| `activities_live/{activityId}/participants/{userKey}` | `ActivityLiveDatabase` | Pública | Solo `true` o borrar |
| `device_tokens/{token}` | `PushTokenDataBase` | Nadie desde el cliente | Solo `userId`, `email` y `platform`, o borrar |

`push-backend/` usa el SDK de administrador, que no pasa por las reglas, y por eso puede leer `device_tokens`.

## El aviso de reglas públicas

Firebase Console avisa que las reglas permiten acceso público. En este proyecto académico es esperado por el login simulado.

Riesgos que siguen abiertos:

- Cualquiera que conozca el proyecto puede leer las colecciones y escribir datos que cumplan el formato.
- La colección `moods` guarda el correo como `userId` y es legible.
- Quien conozca un token FCM puede sobrescribirlo o borrarlo.

Mitigación actual: sin borrado en Firestore, validación de campos y tamaños, tokens sin lectura desde el cliente y solo datos de prueba.

Para producción: activar Firebase Authentication, exigir `request.auth != null`, limitar `moods` y `device_tokens` al dueño y activar App Check.

## Secretos

- `.gitignore` cubre `serviceAccountKey.json`, `*-adminsdk-*.json`, `.env` y `local.properties`.
- La clave del backend de push se coloca solo en la computadora local (ver `push-backend/README.md`).
- `androidApp/google-services.json` es configuración del cliente y sí se versiona.

Revisión del historial:

```powershell
git log --all --diff-filter=A --name-only | Select-String "adminsdk|serviceAccount|\.env|LOCO|private_key"
```

La única coincidencia esperada es `docs/LOCO.md`. Si aparece un archivo de clave, se debe revocar en Firebase Console y generar otra.

## Cómo comprobar

1. Publicar ambas reglas.
2. Abrir Descubre, Social y Sugerencias con internet y confirmar que cargan.
3. Unirse a una actividad y ver `activities_live` en la consola.
4. Activar notificaciones en Perfil y ver el token en `device_tokens`.
5. Elegir un ánimo y ver el documento en `moods`.
