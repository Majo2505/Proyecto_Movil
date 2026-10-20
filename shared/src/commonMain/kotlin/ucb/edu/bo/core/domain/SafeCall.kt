package ucb.edu.bo.core.domain

import kotlin.coroutines.cancellation.CancellationException

/** Ejecuta [block] y devuelve un Result. No traga la cancelacion de corrutinas. */
suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }