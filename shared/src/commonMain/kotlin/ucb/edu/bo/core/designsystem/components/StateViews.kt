package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme
import androidx.compose.material.icons.filled.Inbox

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.error,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}


@Composable
fun EmptyView(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            BreakUTheme.spacing.medium
        ),
    ) {
        Icon(
            imageVector = Icons.Filled.Inbox,
            contentDescription = null,
            tint = BreakUTheme.colors.primary,
            modifier = Modifier.size(64.dp)
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (actionText != null) {
            PrimaryButton(
                text = actionText,
                onClick = onAction,
                fillWidth = false
            )
        }
    }
}


@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = BreakUTheme.spacing.small)
            .clip(RoundedCornerShape(BreakUTheme.radius.medium))
            .background(BreakUTheme.colors.surfaceVariant)
            .padding(horizontal = BreakUTheme.spacing.medium, vertical = BreakUTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
    ) {
        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(
            "Sin conexión: mostrando datos guardados",
            style = MaterialTheme.typography.bodySmall,
            color = BreakUTheme.colors.onSurfaceVariant,
        )
    }
}
