package br.com.fitway.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.DayStatus
import br.com.fitway.domain.model.historyStart
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class CalendarDayUi(val date: LocalDate, val status: DayStatus)

private val PtBr: Locale = Locale.forLanguageTag("pt-BR")

fun monthLabel(date: LocalDate): String =
    DateTimeFormatter.ofPattern("LLLL yyyy", PtBr).format(date).replaceFirstChar { it.titlecase(PtBr) }

fun shortDateLabel(date: LocalDate): String = DateTimeFormatter.ofPattern("dd/MM", PtBr).format(date)

fun monthName(month: YearMonth): String = DateTimeFormatter.ofPattern("LLLL", PtBr).format(month).lowercase(PtBr)

fun weekdayName(day: DayOfWeek): String = day.getDisplayName(TextStyle.FULL, PtBr)

fun weekStart(date: LocalDate): LocalDate = date.minusDays((date.dayOfWeek.value % 7).toLong())

fun DayStatus.chipColor(): Color = when (this) {
    DayStatus.DONE -> FitWayColors.Pink
    DayStatus.PLANNED -> FitWayColors.Lime
    DayStatus.MISSED -> FitWayColors.Grey
    DayStatus.REST -> FitWayColors.Blush
}

fun canGoBeforeWeekOf(date: LocalDate, today: LocalDate): Boolean = weekStart(date).isAfter(historyStart(today))

@Composable
fun WeekStrip(
    days: List<CalendarDayUi>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    modifier: Modifier = Modifier,
    canGoToPreviousWeek: Boolean = true,
) {
    val weekdays = stringArrayResource(R.array.weekdays_short)
    Column(modifier) {
        Box(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .padding(horizontal = 22.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                days.forEach { day ->
                    DayChip(
                        weekday = weekdays[day.date.dayOfWeek.value % 7],
                        day = day,
                        selected = day.date == selectedDate,
                        onClick = { onDateSelected(day.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (canGoToPreviousWeek) {
                WeekArrow(
                    description = stringResource(R.string.calendar_previous_week),
                    mirrored = false,
                    onClick = onPreviousWeek,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
            WeekArrow(
                description = stringResource(R.string.calendar_next_week),
                mirrored = true,
                onClick = onNextWeek,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
        Spacer(Modifier.height(11.5.dp))
        Row(
            Modifier.padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            days.forEach { day ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (day.date == selectedDate) {
                        Box(
                            Modifier
                                .size(5.75.dp)
                                .background(FitWayColors.Ink, CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayChip(
    weekday: String,
    day: CalendarDayUi,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusLabel = when (day.status) {
        DayStatus.REST -> stringResource(R.string.day_status_rest)
        DayStatus.PLANNED -> stringResource(R.string.day_status_planned)
        DayStatus.DONE -> stringResource(R.string.day_status_done)
        DayStatus.MISSED -> stringResource(R.string.day_status_missed)
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(day.status.chipColor())
            .then(if (selected) Modifier.border(2.dp, FitWayColors.Ink, shape) else Modifier)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = "$weekday ${day.date.dayOfMonth}, $statusLabel" }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (day.status == DayStatus.DONE) {
            Text(
                text = "✓",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 5.dp)
                    .clearAndSetSemantics { },
                style = FitWayType.Tag,
                color = FitWayColors.Ink,
            )
        }
        Text(
            text = "$weekday\n${day.date.dayOfMonth}",
            style = if (selected) FitWayType.Link else FitWayType.Label,
            color = FitWayColors.Ink,
            textAlign = TextAlign.Center,
            maxLines = 2,
            softWrap = false,
        )
    }
}

@Composable
private fun WeekArrow(description: String, mirrored: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(width = 22.dp, height = 44.dp)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_calendar_chevron),
            contentDescription = null,
            modifier = Modifier.scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f),
        )
    }
}
