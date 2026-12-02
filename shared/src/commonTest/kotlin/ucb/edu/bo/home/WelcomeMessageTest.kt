package ucb.edu.bo.home

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import ucb.edu.bo.home.presentation.shouldShowDefaultWelcomeMessage

class WelcomeMessageTest {

    @Test
    fun reconoceSaludosAntiguosYPorDefecto() {
        val legacyMessages = listOf(
            "",
            "   ",
            "Bienvenido a BreakU",
            "HOLA ESTAS EN BREAKU! DISFRITA TU TIEMPO LIBRE",
            "HOLA ESTAS EN BREAKU! DISFRITA TU TIEEMPO LIBRE",
            "HOLA ESTÁS EN BREAKU! DISFRUTA TU TIEMPO LIBRE",
            "¡Hola! Estás en BreakU. Disfruta tu tiempo libre.",
        )

        for (msg in legacyMessages) {
            assertTrue(
                shouldShowDefaultWelcomeMessage(msg),
                "El mensaje '$msg' debe ser reconocido como saludo antiguo/predeterminado",
            )
        }
    }

    @Test
    fun conservaSaludosPersonalizadosDeFirebase() {
        val customMessages = listOf(
            "¡Hola desde Remote Config!",
            "Oferta especial de fin de semana",
            "Bienvenido estudiante UCB 2026",
            "Welcome back student!",
        )

        for (msg in customMessages) {
            assertFalse(
                shouldShowDefaultWelcomeMessage(msg),
                "El mensaje personalizado '$msg' no debe ser reemplazado por el saludo por defecto",
            )
        }
    }
}
