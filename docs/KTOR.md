# Ktor y errores tipados

## Piezas

| Archivo | Qué hace |
|---|---|
| `core/domain/AppError.kt` | Errores tipados y `safeCall(mapError) { }`, que mantiene `Result<T>` |
| `core/network/HttpClientFactory.kt` | Cliente Ktor con `ContentNegotiation`, `HttpTimeout` (8 s) y `Logging` solo en debug |
| `HttpClientFactory.android.kt` / `.ios.kt` | Motor OkHttp en Android y Darwin en iOS |
| `core/network/NetworkError.kt` | Convierte las excepciones de Ktor en `AppError` |
| `core/network/RemoteApi.kt` | `GET https://dummyjson.com/quotes/random`, sin clave |

## Flujo

```
DiscoverScreen -> DiscoverViewModel -> GetDailyQuoteUseCase
  -> QuoteRepository -> RemoteApi -> Ktor
```

## Errores

| Situación | `AppError` | Texto |
|---|---|---|
| Sin red | `NoConnection` | `error_no_connection` |
| Tarda más de 8 s | `Timeout` | `error_timeout` |
| 401 o 403 | `Unauthorized` | `network_error_unauthorized` |
| 404 | `NotFound` | `network_error_not_found` |
| Otro código HTTP | `Server(code)` | `network_error_server` |
| Cualquier otro | `Unknown` | `error_generic` |

Como solo falla la frase, el error se muestra en una tarjeta pequeña (`BreakUCard`) con el mensaje y un botón Reintentar, en lugar de `ErrorView`, que ocupa casi toda la pantalla. Los eventos siguen saliendo de Room.

## Dependencias

Se agregaron `ktor-client-logging` y `ktor-client-mock` (pruebas), ambas en la versión de Ktor ya declarada.

## Pruebas

`RemoteApiTest` usa `MockEngine`: éxito, 404, timeout y sin conexión.

```powershell
./gradlew :shared:testAndroidHostTest
```
