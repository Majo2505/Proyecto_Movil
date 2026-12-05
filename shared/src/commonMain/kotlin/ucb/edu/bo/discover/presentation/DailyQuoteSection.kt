package ucb.edu.bo.discover.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_retry
import proyecto.shared.generated.resources.discover_quote_title
import proyecto.shared.generated.resources.error_generic
import proyecto.shared.generated.resources.error_no_connection
import proyecto.shared.generated.resources.error_timeout
import proyecto.shared.generated.resources.network_error_not_found
import proyecto.shared.generated.resources.network_error_server
import proyecto.shared.generated.resources.network_error_unauthorized
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.SkeletonList
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.core.domain.AppError

@Composable
fun DailyQuoteSection(state: DiscoverState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val quote = state.quote
    val error = state.quoteError
    Column(modifier.padding(top = BreakUTheme.spacing.medium)) {
        when {
            state.isQuoteLoading -> SkeletonList(count = 1)
            error != null -> QuoteErrorCard(error.toText(), onRetry)
            quote != null -> BreakUCard {
                Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                    Text(
                        stringResource(Res.string.discover_quote_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = BreakUTheme.colors.primary,
                    )
                    Text(
                        quote.text,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        quote.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteErrorCard(message: String, onRetry: () -> Unit) {
    BreakUCard {
        Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
            Text(
                stringResource(Res.string.discover_quote_title),
                style = MaterialTheme.typography.labelLarge,
                color = BreakUTheme.colors.primary,
            )
            Text(message, style = MaterialTheme.typography.bodyMedium, color = BreakUTheme.colors.error)
            SmallButton(stringResource(Res.string.common_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun AppError.toText(): String = when (this) {
    AppError.NoConnection -> stringResource(Res.string.error_no_connection)
    AppError.Timeout -> stringResource(Res.string.error_timeout)
    AppError.Unauthorized -> stringResource(Res.string.network_error_unauthorized)
    AppError.NotFound -> stringResource(Res.string.network_error_not_found)
    is AppError.Server -> stringResource(Res.string.network_error_server, code)
    is AppError.Unknown -> stringResource(Res.string.error_generic)
}
