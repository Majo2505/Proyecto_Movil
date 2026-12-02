package ucb.edu.bo.suggestions.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_back
import proyecto.shared.generated.resources.suggestions_timer_back
import proyecto.shared.generated.resources.suggestions_timer_completed
import proyecto.shared.generated.resources.suggestions_timer_error_start
import proyecto.shared.generated.resources.suggestions_timer_finish
import proyecto.shared.generated.resources.suggestions_timer_pause
import proyecto.shared.generated.resources.suggestions_timer_paused
import proyecto.shared.generated.resources.suggestions_timer_repeat
import proyecto.shared.generated.resources.suggestions_timer_resume
import proyecto.shared.generated.resources.suggestions_timer_running
import proyecto.shared.generated.resources.suggestions_timer_success
import proyecto.shared.generated.resources.suggestions_timer_title
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.suggestions.domain.model.Suggestion

@Composable
fun TimerScreen(
    suggestionId: Int,
    onNavigateBack: () -> Unit,
    viewModel: TimerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(suggestionId) {
        viewModel.emitEvent(TimerEvent.OnLoad(suggestionId))
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TimerEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    TimerContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun TimerContent(state: TimerState, onEvent: (TimerEvent) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            IconButton(onClick = { onEvent(TimerEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
            }
            Text(stringResource(Res.string.suggestions_timer_title), style = MaterialTheme.typography.titleMedium, color = BreakUTheme.colors.primary)
        }

        val suggestion = state.suggestion
        when {
            state.isLoading -> LoadingView()
            state.error != null -> {
                val errorMessage = when (state.error) {
                    "ERROR_START_ACTIVITY", "No se pudo iniciar la actividad" -> stringResource(Res.string.suggestions_timer_error_start)
                    else -> state.error
                }
                ErrorView(errorMessage, onRetry = { onEvent(TimerEvent.OnBackClick) })
            }
            suggestion != null -> TimerBody(state, suggestion.localized(), onEvent)
        }
    }
}

@Composable
private fun TimerBody(
    state: TimerState,
    suggestion: Suggestion,
    onEvent: (TimerEvent) -> Unit,
) {
    val category = suggestion.category

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CategoryTag(category)

        Text(
            text = suggestion.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )

        Text(
            text = suggestion.description,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        PlaceLabel(suggestion.place)

        BreakUCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    progress = { state.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.size(160.dp),
                    color = category.accent,
                    trackColor = category.container,
                    strokeWidth = 8.dp,
                )

                Text(
                    text = state.remainingText,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = BreakUTheme.colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = when {
                        state.isFinished -> stringResource(Res.string.suggestions_timer_completed)
                        state.isRunning -> stringResource(Res.string.suggestions_timer_running)
                        else -> stringResource(Res.string.suggestions_timer_paused)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }

        if (state.isFinished) {
            Text(
                text = stringResource(Res.string.suggestions_timer_success),
                style = MaterialTheme.typography.titleMedium,
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
            )

            PrimaryButton(
                text = stringResource(Res.string.suggestions_timer_back),
                onClick = { onEvent(TimerEvent.OnBackClick) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            )

            OutlinedButton(
                onClick = { onEvent(TimerEvent.OnRestartClick) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(Res.string.suggestions_timer_repeat))
            }
        } else {
            PrimaryButton(
                text = if (state.isRunning) stringResource(Res.string.suggestions_timer_pause) else stringResource(Res.string.suggestions_timer_resume),
                onClick = { onEvent(TimerEvent.OnPauseResumeClick) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            )

            OutlinedButton(
                onClick = { onEvent(TimerEvent.OnFinishClick) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(Res.string.suggestions_timer_finish))
            }
        }
    }
}
