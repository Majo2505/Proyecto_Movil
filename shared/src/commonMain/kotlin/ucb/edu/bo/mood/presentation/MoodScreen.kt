package ucb.edu.bo.mood.presentation
import proyecto.shared.generated.resources.mood_error_load
import proyecto.shared.generated.resources.mood_social
import proyecto.shared.generated.resources.mood_energetic
import proyecto.shared.generated.resources.mood_focused
import proyecto.shared.generated.resources.mood_tired
import proyecto.shared.generated.resources.mood_see_suggestions
import proyecto.shared.generated.resources.mood_subtitle
import proyecto.shared.generated.resources.mood_title
import proyecto.shared.generated.resources.common_back
import proyecto.shared.generated.resources.Res
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.iconContainer
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.core.designsystem.border
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood

@Composable
fun MoodScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSuggestions: (Category) -> Unit,
    viewModel: MoodViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MoodEffect.NavigateBack -> onNavigateBack()
                is MoodEffect.NavigateToSuggestions -> onNavigateToSuggestions(effect.category)
            }
        }
    }

    MoodContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun MoodContent(state: MoodState, onEvent: (MoodEvent) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            IconButton(onClick = { onEvent(MoodEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
            }
            Text("BreakU", style = MaterialTheme.typography.titleMedium, color = BreakUTheme.colors.primary)
        }

        Spacer(Modifier.size(16.dp))
        Text(
            stringResource(Res.string.mood_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(Res.string.mood_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        )

        when {
            state.isLoading -> LoadingView()
            state.error != null -> {
                val errorMessage = when (state.error) {
                    "ERROR_LOAD_MOODS", "No se pudieron cargar los estados de ánimo" -> stringResource(Res.string.mood_error_load)
                    else -> state.error
                }
                ErrorView(errorMessage, onRetry = { onEvent(MoodEvent.OnRetry) })
            }
            else -> {

                state.moods.chunked(2).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        row.forEach { mood ->
                            MoodCard(
                                mood = mood,
                                selected = mood == state.selected,
                                onClick = { onEvent(MoodEvent.OnMoodSelected(mood)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.size(24.dp))
        PrimaryButton(
            text = stringResource(Res.string.mood_see_suggestions),
            onClick = { onEvent(MoodEvent.OnSeeSuggestionsClick) },
            enabled = state.selected != null,
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
}

@Composable
private fun MoodCard(
    mood: Mood,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val category = mood.category

    Card(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 128.dp)
            .semantics { this.selected = selected },
        shape = RoundedCornerShape(BreakUTheme.radius.card),
        colors = CardDefaults.cardColors(
            containerColor = category.container,
            contentColor = BreakUTheme.colors.onSurface,
        ),
        border = if (selected) {
            BorderStroke(2.dp, BreakUTheme.colors.primary)
        } else {
            BorderStroke(1.dp, category.border)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(category.iconContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = mood.icon,
                        contentDescription = null,
                        tint = category.accent,
                        modifier = Modifier.size(24.dp),
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = BreakUTheme.colors.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp),
                    )
                }
            }

            Text(
                text = stringResource(mood.labelResource),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val Mood.icon: ImageVector
    get() = when (this) {
        Mood.CANSADO -> Icons.Filled.Bedtime
        Mood.ENFOCADO -> Icons.AutoMirrored.Filled.MenuBook
        Mood.ENERGETICO -> Icons.Filled.Bolt
        Mood.SOCIAL -> Icons.Filled.Groups
    }

private val Mood.labelResource: StringResource
    get() = when (this) {
        Mood.CANSADO -> Res.string.mood_tired
        Mood.ENFOCADO -> Res.string.mood_focused
        Mood.ENERGETICO -> Res.string.mood_energetic
        Mood.SOCIAL -> Res.string.mood_social
    }
