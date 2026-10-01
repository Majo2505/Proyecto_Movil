package ucb.edu.bo.core.designsystem

import androidx.compose.ui.graphics.Color

/** Categorías de actividad, cada una con su juego de colores. */
enum class Category(
    val label: String,
    val light: Color,
    val main: Color,
    val tint: Color,
    /** Color legible sobre [main] (el dorado lleva texto oscuro). */
    val onMain: Color,
) {
    ESTUDIO("Estudio", EstudioClaro, EstudioPrincipal, EstudioTinte, Color.White),
    RELAX("Relax", RelaxClaro, RelaxPrincipal, RelaxTinte, Color.White),
    SOCIAL("Social", SocialClaro, SocialPrincipal, SocialTinte, NeutroOscuro),
    ENERGIA("Energía", EnergiaClaro, EnergiaPrincipal, EnergiaTinte, Color.White),
}
