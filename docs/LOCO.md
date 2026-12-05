# Idiomas con Loco

BreakU guarda todos sus textos en [Loco](https://localise.biz) (proyecto **BreakU**), en español e inglés. Cada persona escribe sus textos directamente en los XML del proyecto y la responsable de Loco (Naza) los importa a Loco después del merge. Un script de Gradle descarga los textos de Loco y sirve para comprobar que Loco y el código dicen lo mismo.

La app muestra el idioma del sistema, o el que se elige en **Perfil → Idioma** (Sistema, Español o English).

## Idiomas

| Idioma en Loco | Carpeta en el proyecto |
|----------------|------------------------|
| Español (Bolivia) `es-BO` | `values/` (idioma por defecto) |
| Inglés `en` | `values-en/` |

Ruta base: `shared/src/commonMain/composeResources/`

## Un archivo por feature

Cada feature tiene su propia etiqueta (tag) en Loco y su propio archivo:

```
values/strings_<feature>.xml
values-en/strings_<feature>.xml
```

Features: `common`, `navigation`, `designsystem`, `signin`, `register`, `home`, `mood`, `suggestions`, `places`, `social`, `discover`, `profile`, `schedule`, `push`, `network`, `config`.

Así cada persona edita solo los textos de su zona y no hay conflictos en Git.

## Convención de claves

`<feature>_<elemento>`, en minúsculas y con guion bajo. Ejemplos: `home_greeting`, `mood_title`, `social_join_button`.

Claves comunes (feature `common`):

- `common_*`: botones y palabras generales (`common_retry`, `common_cancel`, `common_save`, `common_back`, `common_loading`).
- `error_*`: errores (`error_no_connection`, `error_timeout`, `error_generic`).
- `empty_default_title`: texto de lista vacía.
- `category_*`: nombres de las categorías (`category_estudio`, `category_relax`, `category_social`, `category_energia`).

## Agregar un texto nuevo (todo el equipo)

No hace falta entrar a Loco ni tener la clave de la API para agregar textos.

1. Escribe la clave en **los dos** archivos de su feature, con el mismo nombre: `values/strings_<feature>.xml` (español) y `values-en/strings_<feature>.xml` (inglés).
2. Úsala en la pantalla, sin texto fijo:

```kotlin
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.home_greeting

Text(stringResource(Res.string.home_greeting))
```

3. Haz el PR con commit `feat(<feature>): textos en es y en`.
4. Cuando el PR se mergee, avisa a Naza para que lo importe a Loco.

El paquete `proyecto.shared.generated.resources` se genera solo al compilar. Si una clave nueva no aparece, vuelve a compilar o haz "Sync Project with Gradle Files".

## Importar a Loco (responsable de Loco)

1. En Loco, abre **Import**.
2. Elige el archivo (por ejemplo `values/strings_home.xml`).
3. Formato **XML**, fuente **Keys are asset IDs**.
4. Idioma: **es-BO** para `values/` y **English** para `values-en/`. Se elige a mano en cada importación.
5. Tag: la feature. **Existing assets: Update**.
6. Importa primero el español (crea los assets) y después el inglés (solo agrega traducciones, sin assets nuevos).

## Comprobar que Loco y el código coinciden

Con `main` actualizado y sin cambios pendientes:

```powershell
./gradlew :shared:downloadLocaliseTranslations
git --no-pager diff -U0 | Select-String '^[-+]\s*<(string|plurals|item)'
```

No debe aparecer ningún texto distinto (pueden salir líneas idénticas por saltos de línea). Loco agrega un comentario de encabezado con la fecha de exportación a cada archivo: ese cambio no se sube. Para descartarlo:

```powershell
git checkout -- shared/src/commonMain/composeResources
```

## Clave de la API (solo para descargar)

Solo la responsable de Loco necesita la clave de exportación (**Developer Tools → API Keys**). La clave **nunca** se sube al repositorio. Se guarda en tu computadora, en este archivo:

```
C:\Users\<usuario>\.gradle\gradle.properties
```

Con esta línea:

```
LOCO_API_KEY=<tu clave>
```

Si la clave falta, la tarea se detiene con un mensaje claro.

## Qué hace la tarea

`downloadLocaliseTranslations` recorre cada idioma y cada feature, y pide a Loco:

```
GET https://localise.biz/api/export/locale/<idioma>.xml?filter=<feature>
Authorization: Loco <clave>
```

Solo escribe el archivo si la feature tiene textos. Las features sin textos se omiten.

El mensaje "1 problem was found storing the configuration cache" al ejecutarla es esperado: la tarea hace una descarga externa y no usa la caché de configuración. No afecta al resultado.

## Reglas del equipo

- Ninguna pantalla tiene texto fijo: todo pasa por `stringResource`.
- Cada clave existe en español e inglés, con el mismo nombre.
- Cada persona agrega solo los textos de sus carpetas.
- Los textos se importan a Loco después del merge, no antes.
- Los cambios de encabezado que genera la descarga no se suben.