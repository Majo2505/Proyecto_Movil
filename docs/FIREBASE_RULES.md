# Reglas de Firebase

Las reglas de seguridad se mantienen en la carpeta `firebase/` del repositorio y se publican manualmente desde Firebase Console.

## Estado de las reglas publicadas

Revisión realizada el 5 de diciembre de 2026 en Firebase Console, proyecto `breaku-ucb`.

### Cloud Firestore

Las reglas publicadas actualmente son:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

Esto permite lectura y escritura públicas en todos los documentos, sin exigir autenticación.

### Realtime Database

Las reglas publicadas actualmente son:

```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

Esto permite lectura y escritura públicas en toda la base de datos, sin exigir autenticación.

## Firebase Authentication

El inicio de sesión y el registro ya utilizan Firebase Authentication. La autenticación permite identificar a los usuarios que han iniciado sesión.

Sin embargo, las reglas actualmente publicadas de Firestore y Realtime Database no utilizan `request.auth` ni exigen una sesión autenticada para acceder a los datos.

Por tanto, tener Firebase Authentication implementado no significa que las bases de datos estén protegidas mediante autenticación.

## Reglas guardadas en el repositorio

Los archivos locales contienen reglas más restrictivas que las publicadas actualmente.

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

## Diferencias y riesgos pendientes

Las reglas publicadas actualmente no coinciden con las reglas guardadas en el repositorio.

La configuración publicada es más permisiva y permite operaciones sin autenticación.

Riesgos identificados:

- Cualquier persona puede leer y modificar los documentos de Firestore.
- Cualquier persona puede leer y modificar los datos de Realtime Database.
- Los datos de usuarios y participantes pueden quedar expuestos o ser modificados por terceros.

La implementación de Firebase Authentication no elimina estos riesgos mientras las reglas publicadas no exijan autenticación.

**Acción pendiente:** coordinar con el equipo la publicación de reglas restrictivas compatibles con la autenticación de la aplicación. Esta modificación no forma parte de la actualización documental actual.

## Secretos

- `.gitignore` cubre `serviceAccountKey.json`, `*-adminsdk-*.json`, `.env` y `local.properties`.
- La clave del backend de push se coloca solo en la computadora local (ver `push-backend/README.md`).
- `androidApp/google-services.json` es configuración del cliente y sí se versiona.

Revisión del historial:

```powershell
git log --all --diff-filter=A --name-only | Select-String "adminsdk|serviceAccount|\.env|LOCO|private_key"
```

La única coincidencia esperada es `docs/LOCO.md`. Si aparece un archivo de clave, se debe revocar en Firebase Console y generar otra.

## Cómo comprobar después de publicar reglas coordinadas

Antes de publicar cambios, comparar las reglas locales con las publicadas y obtener la aprobación del equipo.

Una vez aprobadas y publicadas:

1. Abrir Descubre, Social y Sugerencias con internet y confirmar que cargan.
2. Unirse a una actividad y comprobar `activities_live` en Firebase Console.
3. Activar las notificaciones en Perfil y comprobar el token en `device_tokens`.
4. Elegir un ánimo y comprobar el documento correspondiente en `moods`.

No publicar las reglas locales sin verificar previamente su compatibilidad con la aplicación.
