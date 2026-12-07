# Reglas de Firebase

Las reglas de seguridad se mantienen en la carpeta `firebase/` del repositorio y se publican manualmente desde Firebase Console.

## Estado de las reglas publicadas

Revisión y publicación realizadas el 7 de diciembre de 2026 en Firebase Console, proyecto `breaku-ucb`.

Hasta el 5 de diciembre las reglas publicadas estaban abiertas (`allow read, write: if true` en Cloud Firestore y `.read` y `.write` en `true` en Realtime Database). El 7 de diciembre se publicaron las reglas guardadas en el repositorio:

| Servicio | Archivo publicado |
|---|---|
| Cloud Firestore | `firebase/firestore.rules` |
| Realtime Database | `firebase/database.rules.json` |

Si fuera necesario, las reglas anteriores se pueden restaurar desde el historial de reglas de la consola.

## Firebase Authentication

El inicio de sesión y el registro ya utilizan Firebase Authentication. La autenticación permite identificar a los usuarios que han iniciado sesión.

Sin embargo, las reglas publicadas de Firestore y Realtime Database no utilizan `request.auth` ni exigen una sesión autenticada para acceder a los datos. La aplicación sí exige iniciar sesión para entrar a sus pantallas, pero esa protección está en la app y no en la base de datos.

Por tanto, tener Firebase Authentication implementado no significa que las bases de datos estén protegidas mediante autenticación.

## Reglas guardadas en el repositorio

Los archivos locales son las reglas que están publicadas actualmente.

| Servicio | Archivo | Configuración guardada |
|---|---|---|
| Cloud Firestore | `firebase/firestore.rules` | Validación de campos, tipos de datos, tamaños y colecciones |
| Realtime Database | `firebase/database.rules.json` | Acceso restringido por rutas, validación de datos y escritura |

### Firestore

El archivo `firebase/firestore.rules` establece:

- Lectura pública en las colecciones definidas.
- Creación y actualización condicionadas a validaciones de campos y tipos de datos.
- Sin permisos de eliminación.
- Rechazo de operaciones en colecciones no contempladas.

Las colecciones contempladas son `suggestions`, `places`, `events`, `activities` y `moods`.

### Realtime Database

El archivo `firebase/database.rules.json` establece:

- Lectura y escritura denegadas por defecto.
- Lectura pública en `activities_live`.
- Escritura de participantes con validación de sus valores.
- Escritura de tokens en `device_tokens` con validación de campos.
- Sin lectura de tokens desde el cliente.

El backend de notificaciones utiliza Firebase Admin SDK para acceder a `device_tokens`, sin depender de las reglas de acceso del cliente.

## Riesgos pendientes

Las reglas publicadas coinciden con las del repositorio. Validan campos, tipos, tamaños y categorías, y no permiten eliminar documentos. No identifican quién escribe, por lo que siguen pendientes estos puntos:

- Cualquier cliente puede crear o actualizar documentos con el formato válido, sin haber iniciado sesión.
- La colección `moods` tiene lectura pública, y un usuario puede modificar el documento de otro. Restringir la lectura requiere cambiar el código para consultar solo los documentos del usuario, porque hoy la app descarga la colección y filtra en el dispositivo.
- En `activities_live` cualquiera puede agregar o quitar a cualquier participante.
- En `device_tokens` cualquiera puede registrar un token con cualquier `userId` o `email`.
- El backend de push no tiene autenticación en sus endpoints y está pensado para ejecutarse solo en una computadora local.

**Mejora pendiente:** reglas que usen `request.auth` en Firestore, que comparen el correo de la sesión con `userId` en `moods` y con la clave del participante en `activities_live`.

## Secretos

- `.gitignore` cubre `serviceAccountKey.json`, `*-adminsdk-*.json`, `.env` y `local.properties`.
- La clave del backend de push se coloca solo en la computadora local (ver `push-backend/README.md`).
- `androidApp/google-services.json` es configuración del cliente y sí se versiona.

Revisión del historial:

```powershell
git log --all --diff-filter=A --name-only | Select-String "adminsdk|serviceAccount|\.env|LOCO|private_key"
```

La única coincidencia esperada es `docs/LOCO.md`. Si aparece un archivo de clave, se debe revocar en Firebase Console y generar otra.

## Comprobación realizada

El 7 de diciembre de 2026 se comprobó:

| Prueba | Resultado |
|---|---|
| Simulador de Firestore: creación válida en `places`, `suggestions`, `events`, `activities` y `moods` | Permitida |
| Simulador de Firestore: campo desconocido, `id` distinto del documento, categoría o minutos inválidos | Rechazada |
| Simulador de Realtime Database: `device_tokens` y `participants` con datos válidos | Permitida |
| Simulador de Realtime Database: token sin `platform`, `platform` inválido, participante en `false`, ruta no contemplada, lectura de `device_tokens` | Rechazada |
| Aplicación: Descubre, Social y Sugerencias cargan con internet | Correcto |
| Aplicación: unirse a una actividad y ver el cambio en `activities_live` | Correcto |
| Aplicación: crear una actividad y ver el documento en `activities` | Correcto |
| Aplicación: elegir un ánimo y ver el documento en `moods` | Correcto |
| Aplicación: activar las notificaciones y ver el token en `device_tokens` | Correcto |
| Backend de push con Admin SDK: envío a un usuario y a todos los dispositivos | Correcto |

Para repetir la comprobación después de cambiar las reglas:

1. Abrir Descubre, Social y Sugerencias con internet y confirmar que cargan.
2. Unirse a una actividad y comprobar `activities_live` en Firebase Console.
3. Activar las notificaciones en Perfil y comprobar el token en `device_tokens`.
4. Elegir un ánimo y comprobar el documento correspondiente en `moods`.

Si una regla bloquea una función de la app, restaurar las reglas anteriores desde el historial de reglas de la consola y corregir el archivo del repositorio antes de volver a publicar.
