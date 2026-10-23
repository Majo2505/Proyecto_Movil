package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme

/** Botón principal azul marino. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.then(if (fillWidth) Modifier.fillMaxWidth() else Modifier).height(48.dp),
        shape = RoundedCornerShape(BreakUTheme.radius.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
        ),
    ) {
        Text(text)
    }
}

/** Botón pequeño tipo píldora (Start, Unirse, Ver detalles). */
@Composable
fun SmallButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(28.dp),
        shape = RoundedCornerShape(BreakUTheme.radius.pill),
        contentPadding = PaddingValues(horizontal = BreakUTheme.spacing.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}
