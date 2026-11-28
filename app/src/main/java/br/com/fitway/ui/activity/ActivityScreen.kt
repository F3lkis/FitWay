package br.com.fitway.ui.activity

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.labelRes
import br.com.fitway.ui.components.BottomBarSpacer
import br.com.fitway.ui.components.CalendarDayUi
import br.com.fitway.ui.components.DifficultyBadge
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.LabeledProgressBar
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.WeekStrip
import br.com.fitway.ui.components.monthLabel
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import java.time.LocalDate
import kotlin.math.roundToInt

data class AdjustPlanUi(
    val workoutId: Long,
    val title: String,
    val subtitle: String,
    val level: FitnessLevel,
    val progress: Float,
    val imageKey: String?,
)

data class ActivityUiState(
    val selectedDate: LocalDate,
    val days: List<CalendarDayUi>,
    val calories: Int,
    val trainingTimeProgress: Float,
    val waterCups: Int,
    val waterGoal: Int,
    val environment: TrainingEnvironment,
    val plans: List<AdjustPlanUi>,
    val dayProgress: Float,
    val nextWorkoutId: Long?,
    val canGoToPreviousWeek: Boolean = true,
)

@Composable
fun ActivityScreen(
    state: ActivityUiState,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onEnvironmentClick: () -> Unit,
    onChangeWater: (delta: Int) -> Unit,
    onWorkoutClick: (workoutId: Long) -> Unit,
    onOpenSchedule: () -> Unit,
    onGymsClick: () -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarsAppearance(lightBackground = true)
    Column(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(statusBarsAtLeast(40.dp)),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthLabel(state.selectedDate),
                modifier = Modifier.weight(1f),
                style = FitWayType.SectionTall,
                color = FitWayColors.Ink,
            )
            Text(
                text = stringResource(R.string.activity_month_review),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenReview)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                style = FitWayType.Link,
                color = FitWayColors.Ink,
            )
        }
        Spacer(Modifier.height(9.dp))
        WeekStrip(
            days = state.days,
            selectedDate = state.selectedDate,
            onDateSelected = onDateSelected,
            onPreviousWeek = onPreviousWeek,
            onNextWeek = onNextWeek,
            canGoToPreviousWeek = state.canGoToPreviousWeek,
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.activity_today),
            modifier = Modifier.padding(horizontal = 20.dp),
            style = FitWayType.SectionTall,
            color = FitWayColors.Ink,
        )
        Spacer(Modifier.height(21.dp))
        Row(
            Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CaloriesCard(state.calories, Modifier.weight(141f))
            GymsBanner(onGymsClick, Modifier.weight(195f))
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            TrainingTimeCard(state.trainingTimeProgress, Modifier.weight(112f))
            WaterCard(state.waterCups, state.waterGoal, onChangeWater, Modifier.weight(224f))
        }
        Spacer(Modifier.height(16.dp))
        AdjustWorkoutCard(
            plans = state.plans,
            dayProgress = state.dayProgress,
            environment = state.environment,
            onEnvironmentClick = onEnvironmentClick,
            onWorkoutClick = onWorkoutClick,
            onOpenSchedule = onOpenSchedule,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))
        FitWayButton(
            text = stringResource(R.string.start_workout),
            onClick = { state.nextWorkoutId?.let(onWorkoutClick) ?: onOpenSchedule() },
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        BottomBarSpacer(extra = 15.dp)
    }
}

@Composable
private fun CaloriesCard(calories: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .height(70.dp)
            .background(FitWayColors.OffWhite, shape)
            .border(1.dp, FitWayColors.Ink.copy(alpha = 0.1f), shape)
            .padding(start = 12.dp, top = 12.dp, end = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.activity_calories),
            style = FitWayType.CaptionMedium,
            color = FitWayColors.Ink.copy(alpha = 0.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.activity_calories_value, calories),
            style = FitWayType.Metric,
            color = FitWayColors.Ink,
        )
    }
}

@Composable
private fun GymsBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(62.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FitWayColors.Blush)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.activity_gyms), style = FitWayType.Highlight, color = FitWayColors.Ink)
    }
}

@Composable
private fun TrainingTimeCard(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(132.dp)
            .background(FitWayColors.Lavender, RoundedCornerShape(12.dp)),
    ) {
        Text(
            text = stringResource(R.string.activity_training_time),
            modifier = Modifier.padding(start = 10.dp, top = 10.dp),
            style = FitWayType.CaptionMedium,
            color = FitWayColors.Ink,
            maxLines = 1,
        )
        ProgressRing(
            progress = progress,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp)
                .size(74.dp),
        )
    }
}

@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    val value = progress.coerceIn(0f, 1f)
    Box(modifier.progressSemantics(value), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 11.1.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)
            drawCircle(FitWayColors.White, radius = radius, style = Stroke(stroke))
            val capDegrees = Math.toDegrees((stroke / 2f / radius).toDouble()).toFloat()
            val sweep = value * 360f - 2 * capDegrees
            if (sweep > 0f) {
                drawArc(
                    color = FitWayColors.Violet,
                    startAngle = -90f - capDegrees,
                    sweepAngle = -sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = stringResource(R.string.percent, (value * 100).roundToInt()),
            style = FitWayType.Label,
            color = FitWayColors.Ink,
        )
    }
}

@Composable
private fun WaterCard(cups: Int, goal: Int, onChangeWater: (Int) -> Unit, modifier: Modifier = Modifier) {
    val addLabel = stringResource(R.string.activity_add_water)
    val removeLabel = stringResource(R.string.activity_remove_water)
    val fraction = if (goal <= 0) 0f else (cups.toFloat() / goal).coerceIn(0f, 1f)
    val waveHeight by animateDpAsState(66.dp * 0.954f * fraction, label = "water")
    Box(
        modifier
            .height(128.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(FitWayColors.Mist)
            .combinedClickable(
                role = Role.Button,
                onClickLabel = addLabel,
                onLongClickLabel = removeLabel,
                onLongClick = { onChangeWater(-1) },
                onClick = { onChangeWater(+1) },
            ),
    ) {
        Row(
            Modifier.padding(start = 17.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(27.dp, 28.dp)
                    .background(FitWayColors.Sky, RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(R.drawable.ic_water_drop), contentDescription = null)
            }
            Spacer(Modifier.width(9.dp))
            Text(stringResource(R.string.activity_water), style = FitWayType.CardTitle, color = FitWayColors.Ink)
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 17.dp, end = 17.dp, bottom = 12.dp)
                .fillMaxWidth()
                .height(66.dp)
                .background(FitWayColors.White, RoundedCornerShape(bottomStart = 19.dp, bottomEnd = 19.dp)),
        ) {
            Image(
                painter = painterResource(R.drawable.shape_water_wave),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(waveHeight),
                contentScale = ContentScale.FillBounds,
            )
            Text(
                text = stringResource(R.string.activity_water_cups, cups, goal),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 23.dp),
                style = FitWayType.Counter,
                color = FitWayColors.Ink,
            )
        }
    }
}

@Composable
private fun AdjustWorkoutCard(
    plans: List<AdjustPlanUi>,
    dayProgress: Float,
    environment: TrainingEnvironment,
    onEnvironmentClick: () -> Unit,
    onWorkoutClick: (Long) -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(241.dp)
            .background(FitWayColors.Ink, RoundedCornerShape(15.dp)),
    ) {
        Text(
            text = stringResource(R.string.activity_adjust_title),
            modifier = Modifier.padding(start = 13.dp, top = 9.dp),
            style = FitWayType.CardTitle,
            color = FitWayColors.OffWhite,
        )
        val changeLocation = stringResource(R.string.activity_change_location)
        Text(
            text = stringResource(R.string.activity_location, stringResource(environment.labelRes())),
            modifier = Modifier
                .padding(start = 13.dp, top = 39.dp)
                .clickable(role = Role.Button, onClickLabel = changeLocation, onClick = onEnvironmentClick),
            style = FitWayType.Overline,
            color = FitWayColors.Water,
        )
        Row(
            Modifier
                .padding(start = 21.dp, top = 71.dp, end = 21.dp)
                .height(158.dp),
        ) {
            VerticalProgress(
                progress = dayProgress,
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight(),
            )
            Spacer(Modifier.width(12.dp))
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                if (plans.isEmpty()) {
                    Text(
                        text = stringResource(R.string.schedule_rest_day),
                        modifier = Modifier.padding(top = 8.dp),
                        style = FitWayType.Caption,
                        color = FitWayColors.White.copy(alpha = 0.5f),
                    )
                }
                plans.forEach { plan -> AdjustPlanCard(plan, onClick = { onWorkoutClick(plan.workoutId) }) }
            }
            Spacer(Modifier.width(18.dp))
            val openLabel = stringResource(R.string.activity_open_schedule)
            Box(
                Modifier
                    .width(55.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(32.dp))
                    .background(FitWayColors.Apricot)
                    .clickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpenSchedule)
                    .semantics { contentDescription = openLabel },
                contentAlignment = Alignment.Center,
            ) {
                Text(">", style = FitWayType.BigGlyph, color = FitWayColors.Ink)
            }
        }
    }
}

@Composable
private fun VerticalProgress(progress: Float, modifier: Modifier = Modifier) {
    val value = progress.coerceIn(0f, 1f)
    Box(
        modifier
            .background(FitWayColors.TrackGrey, CircleShape)
            .progressSemantics(value),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(value)
                .background(FitWayColors.Lime, RoundedCornerShape(3.dp)),
        )
    }
}

@Composable
private fun AdjustPlanCard(plan: AdjustPlanUi, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(75.5.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        WorkoutImage(
            imageKey = plan.imageKey,
            slot = ArtSlot.AdjustPlan,
            modifier = Modifier
                .padding(6.3.dp)
                .size(62.86.dp),
            shape = RoundedCornerShape(16.dp),
        )
        Column(Modifier.padding(start = 77.dp, top = 15.dp, end = 12.dp)) {
            Text(plan.title, style = FitWayType.PlanTitleSmall, color = FitWayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(plan.subtitle, style = FitWayType.PlanSubtitleSmall, color = FitWayColors.Ink.copy(alpha = 0.5f), maxLines = 1)
            Spacer(Modifier.height(4.dp))
            LabeledProgressBar(progress = plan.progress, modifier = Modifier.fillMaxWidth(), height = 13.dp)
        }
        DifficultyBadge(
            text = stringResource(plan.level.labelRes()),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 19.dp),
            textStyle = FitWayType.BadgeTiny,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ActivityScreenPreview() {
    FitWayTheme {
        ActivityScreen(
            state = PreviewData.activity,
            onDateSelected = {},
            onPreviousWeek = {},
            onNextWeek = {},
            onEnvironmentClick = {},
            onChangeWater = {},
            onWorkoutClick = {},
            onOpenSchedule = {},
            onGymsClick = {},
            onOpenReview = {},
        )
    }
}

@Preview(name = "Atividade de outro dia", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ActivityOtherDayPreview() {
    FitWayTheme {
        ActivityScreen(
            state = PreviewData.activityOtherDay,
            onDateSelected = {},
            onPreviousWeek = {},
            onNextWeek = {},
            onEnvironmentClick = {},
            onChangeWater = {},
            onWorkoutClick = {},
            onOpenSchedule = {},
            onGymsClick = {},
            onOpenReview = {},
        )
    }
}

@Preview(name = "Cards de métricas", group = "Itens da Atividade", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun MetricCardsPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CaloriesCard(645, Modifier.weight(141f))
                GymsBanner(onClick = {}, modifier = Modifier.weight(195f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                TrainingTimeCard(0.8f, Modifier.weight(112f))
                WaterCard(6, 8, onChangeWater = {}, modifier = Modifier.weight(224f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                TrainingTimeCard(0f, Modifier.weight(112f))
                WaterCard(0, 8, onChangeWater = {}, modifier = Modifier.weight(224f))
            }
        }
    }
}

@Preview(name = "Ajuste seu treino", group = "Itens da Atividade", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun AdjustWorkoutCardPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AdjustWorkoutCard(
                plans = PreviewData.activity.plans,
                dayProgress = PreviewData.activity.dayProgress,
                environment = TrainingEnvironment.GYM,
                onEnvironmentClick = {},
                onWorkoutClick = {},
                onOpenSchedule = {},
            )
            AdjustWorkoutCard(
                plans = emptyList(),
                dayProgress = 0f,
                environment = TrainingEnvironment.HOME,
                onEnvironmentClick = {},
                onWorkoutClick = {},
                onOpenSchedule = {},
            )
        }
    }
}
