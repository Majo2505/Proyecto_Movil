# Idiomas con Loco

BreakU guarda todos sus textos en [Loco](https://localise.biz) (proyecto **BreakU**). Un script de Gradle los descarga como recursos de Compose Multiplatform y la app elige el idioma del sistema.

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

Features: `common`, `navigation`, `designsystem`, `signin`, `home`, `mood`, `suggestions`, `places`, `social`, `discover`, `profile`, `schedule`, `push`, `network`, `config`.

Así cada persona edita solo los textos de su zona y no hay conflictos en Git.

## Convención de claves

`<feature>_<elemento>`, en minúsculas y con guion bajo.

Ejemplos: `home_greeting`, `mood_title`, `social_join_button`, `profile_theme_label`.

Claves comunes (feature `common`):

- `common_*`: botones y palabras generales (`common_retry`, `common_cancel`, `common_save`, `common_back`, `common_loading`).
- `error_*`: errores (`error_no_connection`, `error_timeout`, `error_generic`).
- `empty_default_title`: texto de lista vacía.
## Agregar un texto nuevo

1. En Loco, abre **Manage** y crea el asset con su clave (por ejemplo `home_greeting`).
2. Escribe la traducción en **Spanish (Bolivia)** y en **English**.
3. Ponle la etiqueta de su feature (por ejemplo `home`).
4. Descarga los textos:

```powershell
./gradlew :shared:downloadLocaliseTranslations
```

5. Úsalo en la pantalla:

```kotlin
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.home_greeting

Text(stringResource(Res.string.home_greeting))
```

El paquete `proyecto.shared.generated.resources` se genera solo al compilar. Si una clave nueva no aparece, vuelve a compilar o haz "Sync Project with Gradle Files".

## Configurar la clave de la API

La tarea necesita la clave de exportación de Loco (**Developer Tools → API Keys**). La clave **nunca** se sube al repositorio. Se guarda solo en tu computadora, en este archivo:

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

- Los archivos `strings_*.xml` se descargan de Loco. No se editan a mano; el cambio se hace en Loco y se vuelve a descargar.
- Cada persona agrega y pasa a `stringResource` solo los textos de sus carpetas.
- Commit de textos: `feat(<feature>): textos en Loco`.