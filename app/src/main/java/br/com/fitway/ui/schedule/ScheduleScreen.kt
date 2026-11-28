package br.com.fitway.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.labelRes
import br.com.fitway.ui.components.CalendarDayUi
import br.com.fitway.ui.components.DetailTopBar
import br.com.fitway.ui.components.InfoTag
import br.com.fitway.ui.components.LabeledProgressBar
import br.com.fitway.ui.components.ProgressColors
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.WeekStrip
import br.com.fitway.ui.components.monthLabel
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import java.time.LocalDate

data class ScheduledItemUi(
    val scheduleId: Long,
    val workoutId: Long,
    val title: String,
    val subtitle: String,
    val level: FitnessLevel,
    val progress: Float,
    val imageKey: String?,
    val weeklyPlanId: Long? = null,
)

data class SuggestionUi(
    val workoutId: Long,
    val title: String,
    val minutes: Int,
    val level: FitnessLevel,
    val imageKey: String?,
    val isScheduled: Boolean,
)

data class ScheduleUiState(
    val selectedDate: LocalDate,
    val days: List<CalendarDayUi>,
    val scheduled: List<ScheduledItemUi>,
    val selectedKind: WorkoutKind,
    val suggestions: List<SuggestionUi>,
    val canAdd: Boolean,
    val repeatWeekly: Boolean = false,
    val canGoToPreviousWeek: Boolean = true,
)

@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onBack: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onKindSelected: (WorkoutKind) -> Unit,
    onRepeatWeeklyChange: (Boolean) -> Unit,
    onAdd: (workoutId: Long) -> Unit,
    onRemove: (scheduleId: Long) -> Unit,
    onStopWeekly: (weeklyPlanId: Long) -> Unit,
    onWorkoutClick: (workoutId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val everyWeekday = stringArrayResource(R.array.weekday_every)[state.selectedDate.dayOfWeek.value % 7]
    var weeklyToRemoveId by rememberSaveable { mutableStateOf<Long?>(null) }
    SystemBarsAppearance(lightBackground = true)
    Column(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(statusBarsAtLeast(28.dp)),
    ) {
        DetailTopBar(title = stringResource(R.string.schedule_title), onBack = onBack, contentColor = FitWayColors.Ink)
        Spacer(Modifier.height(12.dp))
        Text(
            text = monthLabel(state.selectedDate),
            modifier = Modifier.padding(horizontal = 20.dp),
            style = FitWayType.SectionTall,
            color = FitWayColors.Ink,
        )
        Spacer(Modifier.height(9.dp))
        WeekStrip(
            days = state.days,
            selectedDate = state.selectedDate,
            onDateSelected = onDateSelected,
            onPreviousWeek = onPreviousWeek,
            onNextWeek = onNextWeek,
            canGoToPreviousWeek = state.canGoToPreviousWeek,
        )
        Spacer(Modifier.height(24.dp))
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(stringResource(R.string.schedule_day_workouts), style = FitWayType.Section, color = FitWayColors.Ink)
            Spacer(Modifier.height(16.dp))
            if (state.scheduled.isEmpty()) {
                Text(
                    text = stringResource(R.string.schedule_rest_day),
                    style = FitWayType.PlanSubtitle,
                    color = FitWayColors.Ink.copy(alpha = 0.5f),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.scheduled.forEach { item ->
                    ScheduledCard(
                        item = item,
                        onClick = { onWorkoutClick(item.workoutId) },
                        onRemove = { if (item.weeklyPlanId == null) onRemove(item.scheduleId) else weeklyToRemoveId = item.scheduleId },
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.schedule_add), style = FitWayType.Section, color = FitWayColors.Ink)
            Spacer(Modifier.height(12.dp))
            if (state.canAdd) {
                RepeatWeeklyToggle(everyWeekday, state.repeatWeekly, onRepeatWeeklyChange)
                Spacer(Modifier.height(12.dp))
            }
            KindTabs(state.selectedKind, onKindSelected)
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.suggestions.forEach { suggestion ->
                    SuggestionRow(
                        suggestion = suggestion,
                        canAdd = state.canAdd,
                        weekly = state.repeatWeekly,
                        onAdd = { onAdd(suggestion.workoutId) },
                        onClick = { onWorkoutClick(suggestion.workoutId) },
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
    }
    state.scheduled.firstOrNull { it.scheduleId == weeklyToRemoveId && it.weeklyPlanId != null }?.let { item ->
        RemoveWeeklyDialog(
            title = item.title,
            everyWeekday = everyWeekday,
            onOnlyThisDay = {
                onRemove(item.scheduleId)
                weeklyToRemoveId = null
            },
            onStopRepeating = {
                item.weeklyPlanId?.let(onStopWeekly)
                weeklyToRemoveId = null
            },
            onDismiss = { weeklyToRemoveId = null },
        )
    }
}

@Composable
private fun RepeatWeeklyToggle(everyWeekday: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FitWayColors.White)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.schedule_repeat, everyWeekday), style = FitWayType.Label, color = FitWayColors.Ink)
            Text(
                text = stringResource(R.string.schedule_repeat_hint),
                style = FitWayType.Caption,
                color = FitWayColors.Ink.copy(alpha = 0.6f),
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = FitWayColors.Ink,
                checkedTrackColor = FitWayColors.Lime,
                uncheckedThumbColor = FitWayColors.Grey,
                uncheckedTrackColor = FitWayColors.TrackGrey,
                uncheckedBorderColor = FitWayColors.Grey,
            ),
        )
    }
}

@Composable
private fun RemoveWeeklyDialog(
    title: String,
    everyWeekday: String,
    onOnlyThisDay: () -> Unit,
    onStopRepeating: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.schedule_remove_weekly_title, title)) },
        text = { Text(stringResource(R.string.schedule_remove_weekly_message, everyWeekday)) },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onOnlyThisDay) { Text(stringResource(R.string.schedule_remove_only_day)) }
                TextButton(onClick = onStopRepeating) {
                    Text(stringResource(R.string.schedule_stop_weekly), color = FitWayColors.Red)
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun ScheduledCard(item: ScheduledItemUi, onClick: () -> Unit, onRemove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(23.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WorkoutImage(item.imageKey, ArtSlot.Tile, Modifier.size(72.dp), RoundedCornerShape(16.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = FitWayType.PlanTitle, color = FitWayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.subtitle, style = FitWayType.PlanSubtitle, color = FitWayColors.Ink.copy(alpha = 0.5f), maxLines = 1)
            if (item.weeklyPlanId != null) {
                Spacer(Modifier.height(4.dp))
                InfoTag(stringResource(R.string.schedule_weekly_tag))
            }
            Spacer(Modifier.height(8.dp))
            LabeledProgressBar(
                progress = item.progress,
                modifier = Modifier.fillMaxWidth(),
                height = 13.dp,
                colors = if (item.progress >= 1f) ProgressColors.Green else ProgressColors.Lime,
            )
        }
        Spacer(Modifier.width(8.dp))
        val removeLabel = "${stringResource(R.string.action_remove)} ${item.title}"
        Text(
            text = stringResource(R.string.action_remove),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onRemove)
                .semantics { contentDescription = removeLabel }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            style = FitWayType.Link,
            color = FitWayColors.Red,
        )
    }
}

@Composable
private fun KindTabs(selected: WorkoutKind, onSelected: (WorkoutKind) -> Unit) {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WorkoutKind.entries.forEach { kind ->
            val isSelected = kind == selected
            val label = when (kind) {
                WorkoutKind.WORKOUT -> R.string.kind_workout
                WorkoutKind.WARMUP -> R.string.kind_warmup
                WorkoutKind.CHALLENGE -> R.string.kind_challenge
            }
            Text(
                text = stringResource(label),
                modifier = Modifier
                    .clip(RoundedCornerShape(43.dp))
                    .background(if (isSelected) FitWayColors.Ink else FitWayColors.White)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelected(kind) })
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                style = FitWayType.NavLabel,
                color = if (isSelected) FitWayColors.White else FitWayColors.Ink,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun SuggestionRow(suggestion: SuggestionUi, canAdd: Boolean, weekly: Boolean, onAdd: () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WorkoutImage(suggestion.imageKey, ArtSlot.Tile, Modifier.size(72.dp), RoundedCornerShape(6.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(suggestion.title, style = FitWayType.Label, color = FitWayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoTag(stringResource(R.string.minutes_value_lower, suggestion.minutes))
                InfoTag(stringResource(suggestion.level.labelRes()))
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.padding(end = 6.dp)) {
            if (suggestion.isScheduled) {
                Text(
                    text = stringResource(if (weekly) R.string.schedule_weekly_tag else R.string.schedule_added),
                    modifier = Modifier
                        .background(FitWayColors.Lime, RoundedCornerShape(43.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = FitWayType.NavLabel,
                    color = FitWayColors.Ink,
                )
            } else if (canAdd) {
                val addLabel = "${stringResource(R.string.action_add)} ${suggestion.title}"
                Text(
                    text = stringResource(R.string.action_add),
                    modifier = Modifier
                        .clip(RoundedCornerShape(43.dp))
                        .background(FitWayColors.Ink)
                        .clickable(role = Role.Button, onClick = onAdd)
                        .semantics { contentDescription = addLabel }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = FitWayType.NavLabel,
                    color = FitWayColors.White,
                )
            }
        }
    }
}


@Composable
private fun SchedulePreviewScreen(state: ScheduleUiState) {
    FitWayTheme {
        ScheduleScreen(
            state = state,
            onBack = {},
            onDateSelected = {},
            onPreviousWeek = {},
            onNextWeek = {},
            onKindSelected = {},
            onRepeatWeeklyChange = {},
            onAdd = {},
            onRemove = {},
            onStopWeekly = {},
            onWorkoutClick = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ScheduleScreenPreview() = SchedulePreviewScreen(PreviewData.schedule)

@Preview(name = "Agenda em dia de descanso", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ScheduleRestDayPreview() = SchedulePreviewScreen(PreviewData.scheduleRestDay)

@Preview(name = "Agenda em dia passado", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun SchedulePastDayPreview() = SchedulePreviewScreen(PreviewData.schedulePastDay)

@Preview(name = "Agenda repetindo toda semana", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ScheduleWeeklyPreview() = SchedulePreviewScreen(PreviewData.scheduleWeekly)

@Preview(name = "Remover treino semanal", group = "Itens da Agenda", widthDp = 390, heightDp = 500)
@Composable
private fun RemoveWeeklyDialogPreview() {
    FitWayTheme {
        RemoveWeeklyDialog(
            title = PreviewData.scheduleWeekly.scheduled.first().title,
            everyWeekday = "toda terça-feira",
            onOnlyThisDay = {},
            onStopRepeating = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Itens da Agenda", group = "Itens da Agenda", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun ScheduleItemsPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PreviewData.scheduleWeekly.scheduled.forEach { ScheduledCard(it, onClick = {}, onRemove = {}) }
            RepeatWeeklyToggle("toda segunda-feira", checked = false, onCheckedChange = {})
            RepeatWeeklyToggle("todo sábado", checked = true, onCheckedChange = {})
            KindTabs(WorkoutKind.WORKOUT, onSelected = {})
            PreviewData.schedule.suggestions.take(3).forEach {
                SuggestionRow(it, canAdd = true, weekly = false, onAdd = {}, onClick = {})
            }
            SuggestionRow(PreviewData.schedule.suggestions.first().copy(isScheduled = true), canAdd = true, weekly = true, onAdd = {}, onClick = {})
            SuggestionRow(PreviewData.schedule.suggestions.first(), canAdd = false, weekly = false, onAdd = {}, onClick = {})
        }
    }
}