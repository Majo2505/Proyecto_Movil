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
## Cómo agregar textos (flujo del equipo)

El plan gratis de Loco solo permite el rol Translator, que edita traducciones pero no crea claves. Por eso los textos nuevos se escriben en el repositorio y luego se importan a Loco.

1. Cada persona escribe los textos de su feature en dos archivos dentro de su PR:

```
shared/src/commonMain/composeResources/values/strings_<feature>.xml
shared/src/commonMain/composeResources/values-en/strings_<feature>.xml
```

2. Formato, igual que `strings_common.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<resources>
    <string name="home_greeting">Hola</string>
</resources>
```

3. Reglas: las mismas claves en los dos archivos, apóstrofe como `\'`, el signo `&` como `&amp;`, y reutilizar las claves de `strings_common.xml` (`common_retry`, `error_no_connection`, etc.) en vez de repetirlas.

4. Usarlo en la pantalla:

```kotlin
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.home_greeting

Text(stringResource(Res.string.home_greeting))
```

5. Cuando el PR se une a `main`, Naza importa los dos archivos a Loco (Import, idioma correspondiente y la etiqueta de la feature). Desde ahí Loco es la fuente final de los textos.

Quien prefiera no escribir XML puede mandarle a Naza una lista con una línea por texto, `clave | español | inglés`, y ella genera los archivos.

El paquete `proyecto.shared.generated.resources` se genera solo al compilar. Si una clave nueva no aparece, vuelve a compilar o haz "Sync Project with Gradle Files".

## Descargar desde Loco (solo quien importa)

La tarea de descarga necesita la clave de exportación de Loco (**Developer Tools → API Keys**). La clave **nunca** se sube al repositorio. Se guarda solo en la computadora de quien descarga, en:

```
C:\Users\<usuario>\.gradle\gradle.properties
```

Con esta línea:

```
LOCO_API_KEY=<clave>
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

- Cada persona escribe solo los archivos `strings_<feature>.xml` de su feature.
- Después de importar una feature a Loco, los cambios se hacen en Loco y se vuelve a descargar. La descarga sobrescribe el archivo, así que un cambio hecho solo en el XML se pierde.
- Commit de textos: `feat(<feature>): textos de <pantalla>`.