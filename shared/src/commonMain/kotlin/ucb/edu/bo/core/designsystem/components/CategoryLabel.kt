package ucb.edu.bo.core.designsystem.components

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.category_energia
import proyecto.shared.generated.resources.category_estudio
import proyecto.shared.generated.resources.category_relax
import proyecto.shared.generated.resources.category_social
import ucb.edu.bo.core.domain.Category

/** Nombre de la categoria en el idioma actual (viene de Loco). */
val Category.label: String
    @Composable
    get() = stringResource(
        when (this) {
            Category.ESTUDIO -> Res.string.category_estudio
            Category.RELAX -> Res.string.category_relax
            Category.SOCIAL -> Res.string.category_social
            Category.ENERGIA -> Res.string.category_energia
        },
    )