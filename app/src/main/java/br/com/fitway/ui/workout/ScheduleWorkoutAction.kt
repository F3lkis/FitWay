package br.com.fitway.ui.workout

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.components.shortDateLabel
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayType
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleWorkoutAction(today: LocalDate, onSchedule: (LocalDate) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Text(
        text = stringResource(R.string.action_schedule),
        modifier = Modifier
            .clip(shape)
            .border(1.dp, FitWayColors.Lime, shape)
            .clickable(role = Role.Button) { showPicker = true }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = FitWayType.Link,
        color = FitWayColors.Lime,
    )
    if (showPicker) {
        val todayMillis = today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = todayMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayMillis
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSchedule(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun ScheduleResultMessages(events: Flow<ScheduleResult>, snackbarHostState: SnackbarHostState) {
    val context = LocalContext.current
    LaunchedEffect(events) {
        events.collect { result ->
            val message = if (result.added) R.string.schedule_done else R.string.schedule_duplicate
            snackbarHostState.showSnackbar(context.getString(message, shortDateLabel(result.date)))
        }
    }
}
