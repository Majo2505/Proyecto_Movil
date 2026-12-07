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
import proyecto.shared.generated.resources.discover_quote_title
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.BreakUCard

@Composable
fun DailyQuoteSection(dayOfYear: Int, modifier: Modifier = Modifier) {
    val quote = quoteForDay(dayOfYear)
    Column(modifier.padding(top = BreakUTheme.spacing.medium)) {
        BreakUCard {
            Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                Text(
                    stringResource(Res.string.discover_quote_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = BreakUTheme.colors.primary,
                )
                Text(
                    stringResource(quote.text),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(quote.author),
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
