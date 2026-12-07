# Ktor y errores tipados

## Piezas

| Archivo | Qué hace |
|---|---|
| `core/domain/AppError.kt` | Errores tipados y `safeCall(mapError) { }`, que mantiene `Result<T>` |
| `core/network/HttpClientFactory.kt` | Cliente Ktor con `ContentNegotiation`, `HttpTimeout` (8 s) y `Logging` solo en debug |
| `HttpClientFactory.android.kt` / `.ios.kt` | Motor OkHttp en Android y Darwin en iOS |
| `core/network/NetworkError.kt` | Convierte las excepciones de Ktor en `AppError` |
| `core/network/RemoteApi.kt` | `GET https://dummyjson.com/quotes/random`, sin clave |

## Cuándo se usa la API y cuándo la lista local

La tarjeta **Frase del día** de Descubre depende del idioma que muestra la app (Perfil → Idioma, o el del sistema).

| Idioma de la app | Situación | Qué se muestra |
|---|---|---|
| Inglés | La API responde | Frase de `dummyjson.com` |
| Inglés | La petición está en curso | Frase local en inglés, que se reemplaza al llegar la respuesta |
| Inglés | Sin internet, timeout o error HTTP | Frase local en inglés |
| Cualquier otro (la app se ve en español) | Siempre | Frase local en español; no se llama a la API |

- La frase local se elige según el día del año entre las 15 de `strings_discover.xml` (`discover/presentation/DailyQuotes.kt`).
- La frase de la API es aleatoria, no fija por día. Se pide una vez y se conserva mientras viva `DiscoverViewModel`.
- Si la petición falló y vuelve la conexión con la app abierta, se pide de nuevo.
- El respaldo es silencioso: la tarjeta no tiene estado de carga, mensaje de error ni botón de reintento.

## Flujo

```
DiscoverScreen -> DiscoverViewModel -> GetDailyQuoteUseCase
  -> QuoteRepository -> RemoteApi -> Ktor
```

`DiscoverScreen` avisa el idioma con `DiscoverEvent.OnLanguageShown`; el ViewModel solo pide la frase si es inglés.

## Errores

`QuoteRepositoryImpl` devuelve `Result<DailyQuote>` con el error ya convertido:

| Situación | `AppError` |
|---|---|
| Sin red | `NoConnection` |
| Tarda más de 8 s | `Timeout` |
| 401 o 403 | `Unauthorized` |
| 404 | `NotFound` |
| Otro código HTTP | `Server(code)` |
| Cualquier otro | `Unknown` |

Hoy ninguna pantalla muestra estos errores. Los textos `error_no_connection`, `error_timeout`, `error_generic` y `network_error_*` siguen en los XML, sin uso.

## Dependencias

Se agregaron `ktor-client-logging` y `ktor-client-mock` (pruebas), ambas en la versión de Ktor ya declarada.

## Pruebas

`RemoteApiTest` usa `MockEngine`: éxito, 404, timeout y sin conexión.

```powershell
./gradlew :shared:testAndroidHostTest
```
