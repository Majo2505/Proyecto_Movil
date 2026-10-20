package ucb.edu.bo.core.designsystem

import androidx.compose.ui.graphics.Color
import ucb.edu.bo.core.domain.Category

/** Colores de cada categoria. El dominio no los conoce; solo el Design System. */
val Category.light: Color
    get() = when (this) {
        Category.ESTUDIO -> EstudioClaro
        Category.RELAX -> RelaxClaro
        Category.SOCIAL -> SocialClaro
        Category.ENERGIA -> EnergiaClaro
    }

val Category.main: Color
    get() = when (this) {
        Category.ESTUDIO -> EstudioPrincipal
        Category.RELAX -> RelaxPrincipal
        Category.SOCIAL -> SocialPrincipal
        Category.ENERGIA -> EnergiaPrincipal
    }

val Category.tint: Color
    get() = when (this) {
        Category.ESTUDIO -> EstudioTinte
        Category.RELAX -> RelaxTinte
        Category.SOCIAL -> SocialTinte
        Category.ENERGIA -> EnergiaTinte
    }

/** Color legible sobre [main] (el dorado lleva texto oscuro). */
val Category.onMain: Color
    get() = when (this) {
        Category.SOCIAL -> NeutroOscuro
        else -> Color.White
    }