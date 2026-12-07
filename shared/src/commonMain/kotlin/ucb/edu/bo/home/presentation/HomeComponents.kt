package ucb.edu.bo.home.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.designsystem_duration_minutes
import proyecto.shared.generated.resources.home_add_classes_description
import proyecto.shared.generated.resources.home_add_schedule
import proyecto.shared.generated.resources.home_class_ends
import proyecto.shared.generated.resources.home_current_gap
import proyecto.shared.generated.resources.home_day_finished
import proyecto.shared.generated.resources.home_enjoy_free_time
import proyecto.shared.generated.resources.home_free_minutes
import proyecto.shared.generated.resources.home_in_class
import proyecto.shared.generated.resources.home_next_class
import proyecto.shared.generated.resources.home_no_classes
import proyecto.shared.generated.resources.home_progress_used
import proyecto.shared.generated.resources.home_schedule
import proyecto.shared.generated.resources.home_today
import proyecto.shared.generated.resources.home_view_schedule
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DarkBreakUColors
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryIcon
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.palette
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.schedule.domain.model.ScheduleStatus

private const val LargeFontScale = 1.3f
private val RingSize = 80.dp
private val LargeRingSize = 136.dp

private data class StatusCardColors(
    val container: Color,
    val content: Color,
    val border: Color?,
    val button: Color,
    val onButton: Color,
)

@Composable
private fun statusCardColors(): StatusCardColors {
    val colors = BreakUTheme.colors
    val highlight = Category.SOCIAL.palette
    return when (colors) {
        HighContrastBreakUColors -> StatusCardColors(
            container = colors.background,
            content = colors.onBackground,
            border = colors.outline,
            button = colors.onBackground,
            onButton = colors.background,
        )
        DarkBreakUColors -> StatusCardColors(
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            border = null,
            button = highlight.accent,
            onButton = highlight.onAccent,
        )
        else -> StatusCardColors(
            container = colors.primary,
            content = colors.onPrimary,
            border = null,
            button = highlight.accent,
            onButton = highlight.onAccent,
        )
    }
}

@Composable
internal fun StatusCard(status: ScheduleStatus, onCalendarClick: () -> Unit) {
    val (label, title, detail) = when (status) {
        is ScheduleStatus.Gap -> Triple(
            stringResource(Res.string.home_current_gap),
            stringResource(Res.string.home_free_minutes, status.freeMinutes),
            stringResource(Res.string.home_next_class, status.nextClass, status.nextClassTime),
        )
        is ScheduleStatus.InClass -> Triple(
            stringResource(Res.string.home_in_class),
            status.className,
            stringResource(Res.string.home_class_ends, status.endsAt, status.minutesLeft),
        )
        ScheduleStatus.DayFinished -> Triple(
            stringResource(Res.string.home_today),
            stringResource(Res.string.home_day_finished),
            stringResource(Res.string.home_enjoy_free_time),
        )
        ScheduleStatus.NoClasses -> Triple(
            stringResource(Res.string.home_schedule),
            stringResource(Res.string.home_no_classes),
            stringResource(Res.string.home_add_classes_description),
        )
    }
    val style = statusCardColors()
    val largeFont = LocalDensity.current.fontScale > LargeFontScale

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakUTheme.radius.large),
        colors = CardDefaults.cardColors(containerColor = style.container, contentColor = style.content),
        border = style.border?.let { BorderStroke(1.dp, it) },
    ) {
        Column(
            Modifier.padding(BreakUTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                    Text(label, style = MaterialTheme.typography.bodySmall)
                    Text(
                        title,
                        style = if (status is ScheduleStatus.Gap) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (status is ScheduleStatus.Gap && !largeFont) {
                    UsedRing(status.progress, style.content)
                }
            }
            if (status is ScheduleStatus.Gap && largeFont) {
                UsedRing(status.progress, style.content, Modifier.align(Alignment.CenterHorizontally), large = true)
            }
            Button(
                onClick = onCalendarClick,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(BreakUTheme.radius.large),
                colors = ButtonDefaults.buttonColors(containerColor = style.button, contentColor = style.onButton),
            ) {
                Text(
                    if (status == ScheduleStatus.NoClasses) stringResource(Res.string.home_add_schedule) else stringResource(Res.string.home_view_schedule),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun UsedRing(progress: Float, color: Color, modifier: Modifier = Modifier, large: Boolean = false) {
    val size = if (large) LargeRingSize else RingSize
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(size),
            color = color,
            trackColor = color.copy(alpha = 0.25f),
            strokeWidth = 4.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.home_progress_used), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun HomeSuggestionRow(title: String, place: String, minutes: Int, category: Category) {
    val largeFont = LocalDensity.current.fontScale > LargeFontScale
    BreakUCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
        ) {
            CategoryIcon(category)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                PlaceLabel(place)
                if (largeFont) DurationPill(minutes, category)
            }
            if (!largeFont) DurationPill(minutes, category)
        }
    }
}

@Composable
private fun DurationPill(minutes: Int, category: Category) {
    val palette = category.palette
    val shape = RoundedCornerShape(BreakUTheme.radius.pill)
    Text(
        stringResource(Res.string.designsystem_duration_minutes, minutes),
        style = MaterialTheme.typography.labelLarge,
        color = palette.onContainer,
        maxLines = 1,
        modifier = Modifier
            .background(palette.container, shape)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = BreakUTheme.spacing.medium, vertical = BreakUTheme.spacing.extraSmall),
    )
}
