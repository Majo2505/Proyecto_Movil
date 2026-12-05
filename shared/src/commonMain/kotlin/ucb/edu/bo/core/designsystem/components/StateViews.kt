
package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_retry
import proyecto.shared.generated.resources.designsystem_offline_banner
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.SkeletonList
import ucb.edu.bo.core.designsystem.animation.OfflineWifiIcon

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    SkeletonList(
        count = 4,
        modifier = modifier.padding(BreakUTheme.spacing.large)
    )
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BreakUTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            BreakUTheme.spacing.medium
        )
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = BreakUTheme.colors.error,
            modifier = Modifier.size(64.dp)
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.error,
            textAlign = TextAlign.Center
        )

        PrimaryButton(
            text = stringResource(Res.string.common_retry),
            onClick = onRetry,
            fillWidth = false
        )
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
            .padding(
                horizontal = BreakUTheme.spacing.medium,
                vertical = BreakUTheme.spacing.small
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            BreakUTheme.spacing.small
        ),
    ) {
        OfflineWifiIcon(
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = stringResource(Res.string.designsystem_offline_banner),
            style = MaterialTheme.typography.bodySmall,
            color = BreakUTheme.colors.onSurfaceVariant,
        )
    }
}
