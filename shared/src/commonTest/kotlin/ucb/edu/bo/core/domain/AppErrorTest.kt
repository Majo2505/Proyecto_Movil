package ucb.edu.bo.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import ucb.edu.bo.testing.runSuspending

class AppErrorTest {

    @Test
    fun codigosHttpSeConviertenEnErroresTipados() {
        assertEquals(AppError.Unauthorized, httpStatusToAppError(401))
        assertEquals(AppError.Unauthorized, httpStatusToAppError(403))
        assertEquals(AppError.NotFound, httpStatusToAppError(404))
        assertEquals(AppError.Server(500), httpStatusToAppError(500))
    }

    @Test
    fun safeCallConMapeoDevuelveElErrorTipado() {
        val result = runSuspending { safeCall<Unit>({ AppError.Timeout }) { error("fallo") } }

        assertEquals(AppError.Timeout, result.exceptionOrNull()?.toAppError())
    }

    @Test
    fun safeCallConMapeoConservaElExito() {
        val result = runSuspending { safeCall({ AppError.Timeout }) { 7 } }

        assertEquals(7, result.getOrNull())
    }

    @Test
    fun excepcionNoTipadaEsDesconocida() {
        assertTrue(IllegalStateException("x").toAppError() is AppError.Unknown)
    }
}
