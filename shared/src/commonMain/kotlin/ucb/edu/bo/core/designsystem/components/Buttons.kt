
package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.pressScale

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 48.dp)
            .pressScale(interactionSource),
        shape = RoundedCornerShape(BreakUTheme.radius.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
        ),
    ) {
        Text(text)
    }
}

@Composable
fun SmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 28.dp)
            .pressScale(interactionSource),
        shape = RoundedCornerShape(BreakUTheme.radius.pill),
        contentPadding = PaddingValues(
            horizontal = BreakUTheme.spacing.medium
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall)
    }
}
