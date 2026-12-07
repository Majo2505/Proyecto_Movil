# Configuración remota (Firebase Remote Config)

Proyecto de Firebase: `breaku-ucb`. Plantilla publicada (versión 25 al 7 de diciembre).

## Parámetros

| Parámetro | Tipo | Valor por defecto en la app | Valores válidos | Efecto en la pantalla Inicio |
|---|---|---|---|---|
| `mensaje_bienvenida` | Cadena | `Bienvenido a BreakU` | Cualquier texto | Texto de bienvenida. Si está vacío se usa el defecto |
| `mostrar_promo` | Booleano | `false` | `true` / `false` | Muestra u oculta el banner de promoción bajo la tarjeta de minutos |
| `max_sugerencias_home` | Número | `5` | 1 a 20 | Cantidad de sugerencias visibles. Fuera de rango se corrige (0 o menos, el defecto; más de 20, 20) |
| `categoria_destacada` | Cadena | `ESTUDIO` | `ESTUDIO`, `RELAX`, `SOCIAL`, `ENERGIA` | Chip de categoría que aparece seleccionado al abrir Inicio. Otro valor vuelve a `ESTUDIO` |

La validación está en `AppConfig.sanitize` y se prueba en `AppConfigTest`.

## Comportamiento

- Android escucha cambios en vivo: al publicar en la consola, Inicio se actualiza sin reiniciar la app.
- iOS lee la configuración al abrir la app.
- Si no hay red o falla la lectura, la app usa los valores por defecto de la tabla.
- `categoria_destacada` define la categoría marcada por defecto en Inicio. El usuario puede tocar otro chip, que lo lleva a Sugerencias; al volver a Inicio se mantiene la categoría de la configuración.
- `mensaje_bienvenida` es texto libre y se muestra tal cual en todos los idiomas. Solo el texto por defecto y los mensajes antiguos conocidos se reemplazan por la versión traducida de la app.

## Cómo cambiar un valor

1. Firebase Console, proyecto `breaku-ucb`, Remote Config.
2. Editar el parámetro con el lápiz y guardar.
3. Pulsar **Publicar cambios**.
4. Esperar unos segundos con la app abierta (Android) o reabrirla (iOS).

## Texto de bienvenida por idioma

Para mostrar un texto distinto en inglés sin tocar código, en el parámetro `mensaje_bienvenida` usar **Agregar nuevo** y crear un valor condicional con una condición de idioma del dispositivo. Los usuarios con el celular en español reciben el valor por defecto y los de inglés el condicional.

## Guion de demostración (1 minuto)

| Paso | Acción en la consola | Resultado esperado en Inicio |
|---|---|---|
| 1 | `mostrar_promo` en `false` y publicar | Desaparece el banner de promoción |
| 2 | `mostrar_promo` en `true` y publicar | Aparece el banner |
| 3 | `max_sugerencias_home` en `2` y publicar | Se muestran 2 sugerencias |
| 4 | `categoria_destacada` en `RELAX` y publicar | El chip RELAX queda seleccionado |
| 5 | `mensaje_bienvenida` con otro texto y publicar | Cambia el saludo |
