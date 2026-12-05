package ucb.edu.bo.schedule.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_back
import proyecto.shared.generated.resources.common_cancel
import proyecto.shared.generated.resources.common_save
import proyecto.shared.generated.resources.schedule_add_class
import proyecto.shared.generated.resources.schedule_day_friday
import proyecto.shared.generated.resources.schedule_day_friday_short
import proyecto.shared.generated.resources.schedule_day_monday
import proyecto.shared.generated.resources.schedule_day_monday_short
import proyecto.shared.generated.resources.schedule_day_saturday
import proyecto.shared.generated.resources.schedule_day_saturday_short
import proyecto.shared.generated.resources.schedule_day_sunday
import proyecto.shared.generated.resources.schedule_day_sunday_short
import proyecto.shared.generated.resources.schedule_day_thursday
import proyecto.shared.generated.resources.schedule_day_thursday_short
import proyecto.shared.generated.resources.schedule_day_tuesday
import proyecto.shared.generated.resources.schedule_day_tuesday_short
import proyecto.shared.generated.resources.schedule_day_wednesday
import proyecto.shared.generated.resources.schedule_day_wednesday_short
import proyecto.shared.generated.resources.schedule_delete_class
import proyecto.shared.generated.resources.schedule_dialog_title
import proyecto.shared.generated.resources.schedule_empty_day
import proyecto.shared.generated.resources.schedule_empty_message
import proyecto.shared.generated.resources.schedule_end_label
import proyecto.shared.generated.resources.schedule_free_gap
import proyecto.shared.generated.resources.schedule_load_sample_button
import proyecto.shared.generated.resources.schedule_name_label
import proyecto.shared.generated.resources.schedule_room_label
import proyecto.shared.generated.resources.schedule_saving_button
import proyecto.shared.generated.resources.schedule_start_label
import proyecto.shared.generated.resources.schedule_title
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.animation.StaggeredItem
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.core.designsystem.onContainer
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.TimelineItem
import ucb.edu.bo.schedule.domain.model.formatTime

@Composable
fun ScheduleScreen(
    onNavigateBack: () -> Unit,
    viewModel: ScheduleViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ScheduleEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    ScheduleContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun ScheduleContent(state: ScheduleState, onEvent: (ScheduleEvent) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                IconButton(onClick = { onEvent(ScheduleEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
                }
                Text(
                    stringResource(Res.string.schedule_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = BreakUTheme.colors.primary,
                )
            }

            val dayListState = rememberLazyListState()
            LaunchedEffect(state.selectedDay) {
                dayListState.revealItem(state.selectedDay - 1)
            }
            LazyRow(
                state = dayListState,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                modifier = Modifier.padding(bottom = BreakUTheme.spacing.medium),
            ) {
                itemsIndexed(WeekDays) { index, label ->
                    CategoryChip(
                        category = Category.ESTUDIO,
                        selected = state.selectedDay == index + 1,
                        onClick = { onEvent(ScheduleEvent.OnDaySelected(index + 1)) },
                        label = stringResource(label),
                    )
                }
            }
            val dayName = stringResource(WeekDayNames[state.selectedDay - 1])
            Text(dayName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))

            val timeline = state.timeline
            when {
                state.isLoading -> LoadingView()
                state.error != null && state.classes.isEmpty() ->
                    ErrorView(state.error, onRetry = { onEvent(ScheduleEvent.OnRetry) })
                state.classes.isEmpty() -> EmptyView(
                    stringResource(Res.string.schedule_empty_message),
                    actionText = stringResource(Res.string.schedule_load_sample_button),
                    onAction = { onEvent(ScheduleEvent.OnLoadSampleClick) },
                )
                timeline.isEmpty() -> EmptyView(
                    stringResource(Res.string.schedule_empty_day),
                    actionText = stringResource(Res.string.schedule_add_class),
                    onAction = { onEvent(ScheduleEvent.OnAddClick) },
                )
                else -> {
                    state.error?.let { message ->
                        Text(
                            message,
                            style = MaterialTheme.typography.bodySmall,
                            color = BreakUTheme.colors.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        )
                    }
                    BoxWithConstraints {
                        val cardWidth = maxWidth - BreakUTheme.spacing.medium * 2
                        val spaceBesideTime = cardWidth - timeColumnWidth() - DeleteButtonSize - BreakUTheme.spacing.medium * 2
                        val dayNames = timeline.filterIsInstance<TimelineItem.Lesson>().joinToString(" ") { it.session.name }
                        val stacked = longestWordWidth(dayNames, MaterialTheme.typography.titleMedium) > spaceBesideTime
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                            contentPadding = PaddingValues(bottom = FabClearance),
                        ) {
                            itemsIndexed(timeline, key = { _, item -> item.listKey() }) { index, item ->
                                StaggeredItem(index) {
                                    when (item) {
                                        is TimelineItem.Lesson -> LessonCard(
                                            item.session,
                                            stacked = stacked,
                                            cardWidth = cardWidth,
                                            onDelete = { onEvent(ScheduleEvent.OnDeleteClick(item.session.id)) },
                                        )
                                        is TimelineItem.Free -> FreeGapRow(item, stacked = stacked)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { onEvent(ScheduleEvent.OnAddClick) },
            shape = CircleShape,
            containerColor = BreakUTheme.colors.primary,
            contentColor = BreakUTheme.colors.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("schedule_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.schedule_add_class))
        }
    }

    state.form?.let { form ->
        AddClassDialog(form = form, dayName = stringResource(WeekDayNames[state.selectedDay - 1]), onEvent = onEvent)
    }
}

private val WeekDays = listOf(
    Res.string.schedule_day_monday_short,
    Res.string.schedule_day_tuesday_short,
    Res.string.schedule_day_wednesday_short,
    Res.string.schedule_day_thursday_short,
    Res.string.schedule_day_friday_short,
    Res.string.schedule_day_saturday_short,
    Res.string.schedule_day_sunday_short,
)

private val WeekDayNames = listOf(
    Res.string.schedule_day_monday,
    Res.string.schedule_day_tuesday,
    Res.string.schedule_day_wednesday,
    Res.string.schedule_day_thursday,
    Res.string.schedule_day_friday,
    Res.string.schedule_day_saturday,
    Res.string.schedule_day_sunday,
)

private val FabClearance = 88.dp

private fun TimelineItem.listKey(): String = when (this) {
    is TimelineItem.Lesson -> "lesson_${session.id}"
    is TimelineItem.Free -> "free_$startMinute"
}

private val DeleteButtonSize = 48.dp

private val GapIconSize = 16.dp

private suspend fun LazyListState.revealItem(index: Int) {
    val layout = snapshotFlow { layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
    val fullyVisible = layout.visibleItemsInfo.any {
        it.index == index && it.offset >= layout.viewportStartOffset && it.offset + it.size <= layout.viewportEndOffset
    }
    if (!fullyVisible) animateScrollToItem(index)
}

@Composable
private fun timeColumnWidth(): Dp = with(LocalDensity.current) { 12.sp.toDp() } * 4

@Composable
private fun LessonCard(session: ClassSession, stacked: Boolean, cardWidth: Dp, onDelete: () -> Unit) {
    BreakUCard {
        if (stacked) {
            val longestWord = longestWordWidth(session.name, MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
                    StartTime(session, Modifier.alignByBaseline())
                    Text(
                        "- ${formatTime(session.endMinute)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
                DeleteClassButton(session.id, onDelete)
            }
            LessonDetails(session, nameLines = if (longestWord <= cardWidth) 2 else 1)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium)) {
                Column(Modifier.width(timeColumnWidth()), horizontalAlignment = Alignment.CenterHorizontally) {
                    StartTime(session)
                    Text(formatTime(session.endMinute), style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onSurfaceVariant, maxLines = 1)
                }
                LessonDetails(session, nameLines = 2, modifier = Modifier.weight(1f))
                DeleteClassButton(session.id, onDelete)
            }
        }
    }
}

@Composable
private fun StartTime(session: ClassSession, modifier: Modifier = Modifier) {
    Text(
        formatTime(session.startMinute),
        style = MaterialTheme.typography.labelLarge,
        color = Category.ESTUDIO.accent,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun LessonDetails(session: ClassSession, nameLines: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            session.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = nameLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("class_name_${session.id}"),
        )
        if (session.room.isNotBlank()) PlaceLabel(session.room)
    }
}

@Composable
private fun DeleteClassButton(id: Long, onDelete: () -> Unit) {
    IconButton(onClick = onDelete, modifier = Modifier.testTag("class_delete_$id")) {
        Icon(
            Icons.Filled.Delete,
            contentDescription = stringResource(Res.string.schedule_delete_class),
            tint = BreakUTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun longestWordWidth(text: String, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val merged = LocalTextStyle.current.merge(style)
    return remember(text, merged, density, measurer) {
        val widest = text.split(' ').maxOf { measurer.measure(it, merged, softWrap = false, maxLines = 1).size.width }
        with(density) { widest.toDp() }
    }
}

@Composable
private fun FreeGapRow(gap: TimelineItem.Free, stacked: Boolean) {
    val iconColumnWidth = if (stacked) GapIconSize else timeColumnWidth()
    val shape = RoundedCornerShape(BreakUTheme.radius.medium)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Category.RELAX.container)
            .border(1.dp, Category.RELAX.accent, shape)
            .padding(horizontal = BreakUTheme.spacing.medium, vertical = BreakUTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        Box(Modifier.width(iconColumnWidth), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.FreeBreakfast, contentDescription = null, tint = Category.RELAX.accent, modifier = Modifier.size(GapIconSize))
        }
        Text(
            stringResource(Res.string.schedule_free_gap, gap.minutes, formatTime(gap.startMinute), formatTime(gap.endMinute)),
            style = MaterialTheme.typography.bodySmall,
            color = Category.RELAX.onContainer,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AddClassDialog(form: ClassForm, dayName: String, onEvent: (ScheduleEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!form.isSaving) onEvent(ScheduleEvent.OnFormDismiss) },
        containerColor = BreakUTheme.colors.surface,
        title = { Text(stringResource(Res.string.schedule_dialog_title, dayName), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                ) {
                    OutlinedTextField(
                        value = form.name,
                        onValueChange = { onEvent(ScheduleEvent.OnFormChange(form.copy(name = it))) },
                        label = { Text(stringResource(Res.string.schedule_name_label)) },
                        isError = form.errorField == ClassField.NAME,
                        singleLine = true,
                        enabled = !form.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = form.room,
                        onValueChange = { onEvent(ScheduleEvent.OnFormChange(form.copy(room = it))) },
                        label = { Text(stringResource(Res.string.schedule_room_label)) },
                        singleLine = true,
                        enabled = !form.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
                        OutlinedTextField(
                            value = form.start,
                            onValueChange = { onEvent(ScheduleEvent.OnFormChange(form.copy(start = it))) },
                            label = { Text(stringResource(Res.string.schedule_start_label)) },
                            isError = form.errorField == ClassField.START,
                            placeholder = { Text("08:00") },
                            singleLine = true,
                            enabled = !form.isSaving,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = form.end,
                            onValueChange = { onEvent(ScheduleEvent.OnFormChange(form.copy(end = it))) },
                            label = { Text(stringResource(Res.string.schedule_end_label)) },
                            isError = form.errorField == ClassField.END,
                            placeholder = { Text("09:30") },
                            singleLine = true,
                            enabled = !form.isSaving,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                form.error?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(ScheduleEvent.OnFormSave) }, enabled = !form.isSaving) {
                Text(stringResource(if (form.isSaving) Res.string.schedule_saving_button else Res.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(ScheduleEvent.OnFormDismiss) }, enabled = !form.isSaving) {
                Text(stringResource(Res.string.common_cancel))
            }
        },
    )
}
