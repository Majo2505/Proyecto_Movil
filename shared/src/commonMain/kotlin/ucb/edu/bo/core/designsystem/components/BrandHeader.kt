package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme

private val HeaderMarkSize = 28.dp

@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    BreakULogo(
        modifier = modifier.fillMaxWidth().padding(vertical = BreakUTheme.spacing.medium),
        markSize = HeaderMarkSize,
    )
}
