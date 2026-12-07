package ucb.edu.bo.social.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_cancel
import proyecto.shared.generated.resources.social_category_label
import proyecto.shared.generated.resources.social_create_activity
import proyecto.shared.generated.resources.social_create_button
import proyecto.shared.generated.resources.social_description_label
import proyecto.shared.generated.resources.social_dialog_title
import proyecto.shared.generated.resources.social_duration_label
import proyecto.shared.generated.resources.social_duration_minutes
import proyecto.shared.generated.resources.social_empty_message
import proyecto.shared.generated.resources.social_header_subtitle
import proyecto.shared.generated.resources.social_header_title
import proyecto.shared.generated.resources.social_join_button
import proyecto.shared.generated.resources.social_joined_button
import proyecto.shared.generated.resources.social_people
import proyecto.shared.generated.resources.social_place_label
import proyecto.shared.generated.resources.social_saving_button
import proyecto.shared.generated.resources.social_title_label
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.animation.StaggeredItem
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.BreakULogo
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.social.domain.model.SocialActivity

@Composable
fun SocialScreen(viewModel: SocialViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SocialContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun SocialContent(state: SocialState, onEvent: (SocialEvent) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (state.activities.isNotEmpty()) {
                state.error?.let { message ->
                    Text(
                        message,
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(
                            horizontal = BreakUTheme.spacing.large,
                            vertical = BreakUTheme.spacing.small,
                        ),
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = BreakUTheme.spacing.large,
                    end = BreakUTheme.spacing.large,
                    bottom = FabClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                item { SocialHeader() }
                if (state.isOffline) {
                    item { OfflineBanner() }
                }
                when {
                    state.isLoading -> item { LoadingView() }
                    state.error != null && state.activities.isEmpty() -> item {
                        ErrorView(state.error, onRetry = { onEvent(SocialEvent.OnRetry) })
                    }
                    state.activities.isEmpty() -> item {
                        EmptyView(
                            stringResource(Res.string.social_empty_message),
                            actionText = stringResource(Res.string.social_create_activity),
                            onAction = { onEvent(SocialEvent.OnCreateClick) },
                        )
                    }
                    else -> itemsIndexed(state.activities, key = { _, a -> a.id }) { index, a ->
                        StaggeredItem(index) {
                            ActivityCard(a, onJoin = { onEvent(SocialEvent.OnJoinClick(a.id)) })
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { onEvent(SocialEvent.OnCreateClick) },
            shape = CircleShape,
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("social_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.social_create_activity))
        }
    }

    state.form?.let { form ->
        CreateActivityDialog(form = form, onEvent = onEvent)
    }
}

private val FabClearance = 88.dp

private val HeaderMarkSize = 28.dp

@Composable
private fun SocialHeader() {
    Column(Modifier.fillMaxWidth()) {
        BreakULogo(
            modifier = Modifier.fillMaxWidth().padding(vertical = BreakUTheme.spacing.medium),
            markSize = HeaderMarkSize,
        )
        Text(
            stringResource(Res.string.social_header_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(Res.string.social_header_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = BreakUTheme.spacing.medium),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityCard(activity: SocialActivity, onJoin: () -> Unit) {
    BreakUCard {
        Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
            CategoryTag(activity.category)
            Text(
                activity.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("social_title_${activity.id}"),
            )
            PlaceLabel(activity.place)
            if (activity.description.isNotBlank()) {
                Text(
                    activity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(top = BreakUTheme.spacing.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
                ) {
                    Duration(activity, Modifier.align(Alignment.CenterVertically))
                    Participants(activity, Modifier.align(Alignment.CenterVertically))
                }
                SmallButton(
                    stringResource(if (activity.joined) Res.string.social_joined_button else Res.string.social_join_button),
                    onClick = onJoin,
                    modifier = Modifier.testTag("social_join_${activity.id}"),
                )
            }
        }
    }
}

@Composable
private fun Duration(activity: SocialActivity, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
        Icon(Icons.Filled.Timer, null, tint = activity.category.accent, modifier = Modifier.size(16.dp))
        Text(
            stringResource(Res.string.social_duration_minutes, activity.minutes),
            style = MaterialTheme.typography.labelLarge,
            color = BreakUTheme.colors.onSurface,
        )
    }
}

@Composable
private fun Participants(activity: SocialActivity, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
        Icon(Icons.Filled.Groups, null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(
            pluralStringResource(Res.plurals.social_people, activity.people, activity.people),
            style = MaterialTheme.typography.bodySmall,
            color = BreakUTheme.colors.onSurfaceVariant,
            modifier = Modifier.testTag("social_people_${activity.id}"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateActivityDialog(form: ActivityForm, onEvent: (SocialEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!form.isSaving) onEvent(SocialEvent.OnFormDismiss) },
        modifier = Modifier.imePadding(),
        containerColor = BreakUTheme.colors.surface,
        title = { Text(stringResource(Res.string.social_dialog_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                ) {
                    OutlinedTextField(
                        value = form.title,
                        onValueChange = { onEvent(SocialEvent.OnFormChange(form.copy(title = it))) },
                        label = { Text(stringResource(Res.string.social_title_label)) },
                        isError = form.errorField == ActivityField.TITLE,
                        singleLine = true,
                        enabled = !form.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = form.description,
                        onValueChange = { onEvent(SocialEvent.OnFormChange(form.copy(description = it))) },
                        label = { Text(stringResource(Res.string.social_description_label)) },
                        enabled = !form.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = form.place,
                        onValueChange = { onEvent(SocialEvent.OnFormChange(form.copy(place = it))) },
                        label = { Text(stringResource(Res.string.social_place_label)) },
                        isError = form.errorField == ActivityField.PLACE,
                        singleLine = true,
                        enabled = !form.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = form.minutes,
                        onValueChange = { onEvent(SocialEvent.OnFormChange(form.copy(minutes = it))) },
                        label = { Text(stringResource(Res.string.social_duration_label)) },
                        isError = form.errorField == ActivityField.MINUTES,
                        singleLine = true,
                        enabled = !form.isSaving,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(Res.string.social_category_label), style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                    ) {
                        Category.entries.forEach { category ->
                            CategoryChip(
                                category = category,
                                selected = form.category == category,
                                onClick = { onEvent(SocialEvent.OnFormChange(form.copy(category = category))) },
                            )
                        }
                    }
                }
                form.error?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(SocialEvent.OnFormSave) }, enabled = !form.isSaving) {
                Text(stringResource(if (form.isSaving) Res.string.social_saving_button else Res.string.social_create_button))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(SocialEvent.OnFormDismiss) }, enabled = !form.isSaving) {
                Text(stringResource(Res.string.common_cancel))
            }
        },
    )
}
