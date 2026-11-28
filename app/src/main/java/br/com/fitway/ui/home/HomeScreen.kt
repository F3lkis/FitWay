package br.com.fitway.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.PartOfDay
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.labelRes
import br.com.fitway.ui.components.BottomBarSpacer
import br.com.fitway.ui.components.DifficultyBadge
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.LabeledProgressBar
import br.com.fitway.ui.components.ProgressColors
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient

data class FeaturedWorkoutUi(
    val id: Long,
    val title: String,
    val calories: Int,
    val minutes: Int,
    val imageKey: String?,
)

data class TodayPlanUi(
    val workoutId: Long,
    val title: String,
    val subtitle: String,
    val level: FitnessLevel,
    val progress: Float,
    val imageKey: String?,
    val progressColors: ProgressColors = ProgressColors.Lime,
)

data class HomeUiState(
    val userName: String,
    val featured: List<FeaturedWorkoutUi>,
    val todayPlans: List<TodayPlanUi>,
    val partOfDay: PartOfDay = PartOfDay.MORNING,
)

@StringRes
fun PartOfDay.greetingRes(): Int = when (this) {
    PartOfDay.MORNING -> R.string.greeting_morning
    PartOfDay.AFTERNOON -> R.string.greeting_afternoon
    PartOfDay.EVENING -> R.string.greeting_evening
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchClick: () -> Unit,
    onWorkoutClick: (workoutId: Long) -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarsAppearance(lightBackground = true)
    Column(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(statusBarsAtLeast(30.dp)),
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(stringResource(state.partOfDay.greetingRes()), style = FitWayType.Label, color = FitWayColors.Ink)
            Spacer(Modifier.height(3.dp))
            Text(
                text = state.userName.ifBlank { stringResource(R.string.home_welcome) },
                style = FitWayType.ScreenTitle,
                color = FitWayColors.Ink,
            )
            Spacer(Modifier.height(23.dp))
            SearchField(onClick = onSearchClick)
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.home_trending), style = FitWayType.Section, color = FitWayColors.Ink)
        }
        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(state.featured, key = { it.id }) { workout ->
                FeaturedWorkoutCard(workout, onClick = { onWorkoutClick(workout.id) })
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_today_plan),
                modifier = Modifier.weight(1f),
                style = FitWayType.Section,
                color = FitWayColors.Ink,
            )
            Text(
                text = stringResource(R.string.home_schedule_link),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenSchedule)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                style = FitWayType.Link,
                color = FitWayColors.Ink,
            )
        }
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (state.todayPlans.isEmpty()) {
                EmptyTodayCard(onOpenSchedule)
            }
            state.todayPlans.forEach { plan ->
                TodayPlanCard(plan, onClick = { onWorkoutClick(plan.workoutId) })
            }
        }
        BottomBarSpacer()
    }
}

@Composable
private fun SearchField(onClick: () -> Unit) {
    val label = stringResource(R.string.home_search)
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.ic_search), contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text(label, style = FitWayType.Placeholder, color = FitWayColors.Ink.copy(alpha = 0.5f))
    }
}

@Composable
private fun FeaturedWorkoutCard(workout: FeaturedWorkoutUi, onClick: () -> Unit) {
    Box(
        Modifier
            .size(280.dp, 174.dp)
            .clip(RoundedCornerShape(23.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        WorkoutImage(workout.imageKey, ArtSlot.Featured, Modifier.matchParentSize())
        Box(
            Modifier
                .matchParentSize()
                .figmaGradient(FitWayGradients.CardShade),
        )
        Box(
            Modifier
                .fillMaxHeight()
                .width(147.dp)
                .figmaGradient(FitWayGradients.CardTextShade),
        )
        Text(
            text = workout.title,
            modifier = Modifier.padding(start = 20.dp, top = 20.dp),
            style = FitWayType.ImageTitle,
            color = FitWayColors.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
        Column(
            Modifier.padding(start = 20.dp, top = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InfoChip(R.drawable.ic_flame, stringResource(R.string.kcal_value, workout.calories))
            InfoChip(R.drawable.ic_timer, stringResource(R.string.minutes_value, workout.minutes))
        }
        Image(
            painter = painterResource(R.drawable.ic_play),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp),
        )
    }
}

@Composable
private fun InfoChip(@DrawableRes icon: Int, text: String) {
    Row(
        Modifier
            .background(FitWayColors.White.copy(alpha = 0.8f), RoundedCornerShape(9.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(14.dp), tint = FitWayColors.Black)
        Text(text, style = FitWayType.Chip, color = FitWayColors.Ink)
    }
}

@Composable
private fun TodayPlanCard(plan: TodayPlanUi, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        WorkoutImage(
            imageKey = plan.imageKey,
            slot = ArtSlot.Plan,
            modifier = Modifier
                .padding(10.dp)
                .size(100.dp),
            shape = RoundedCornerShape(16.dp),
        )
        Column(Modifier.padding(start = 122.dp, top = 24.dp, end = 19.dp)) {
            Text(plan.title, style = FitWayType.PlanTitle, color = FitWayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(plan.subtitle, style = FitWayType.PlanSubtitle, color = FitWayColors.Ink.copy(alpha = 0.5f), maxLines = 1)
            Spacer(Modifier.height(14.dp))
            LabeledProgressBar(
                progress = plan.progress,
                modifier = Modifier.fillMaxWidth(),
                colors = plan.progressColors,
            )
        }
        DifficultyBadge(
            text = stringResource(plan.level.labelRes()),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp),
        )
    }
}

@Composable
private fun EmptyTodayCard(onOpenSchedule: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(FitWayColors.White, RoundedCornerShape(23.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_empty_today),
            style = FitWayType.PlanSubtitle,
            color = FitWayColors.Ink.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        FitWayButton(text = stringResource(R.string.action_schedule_workout), onClick = onOpenSchedule)
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun HomeScreenPreview() {
    FitWayTheme { HomeScreen(PreviewData.home, onSearchClick = {}, onWorkoutClick = {}, onOpenSchedule = {}) }
}

@Preview(name = "Home sem treino hoje e sem login", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun HomeEmptyPreview() {
    FitWayTheme { HomeScreen(PreviewData.homeEmpty, onSearchClick = {}, onWorkoutClick = {}, onOpenSchedule = {}) }
}

@Preview(name = "Home à noite", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun HomeEveningPreview() {
    FitWayTheme { HomeScreen(PreviewData.homeEvening, onSearchClick = {}, onWorkoutClick = {}, onOpenSchedule = {}) }
}

@Preview(name = "Card Em Alta", group = "Itens da Home", showBackground = true, backgroundColor = 0xFFF7F6FA)
@Composable
private fun FeaturedWorkoutCardPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            PreviewData.home.featured.forEach { FeaturedWorkoutCard(it, onClick = {}) }
        }
    }
}

@Preview(name = "Cards Treino de hoje", group = "Itens da Home", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun TodayPlanCardPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            PreviewData.home.todayPlans.forEach { TodayPlanCard(it, onClick = {}) }
            EmptyTodayCard(onOpenSchedule = {})
        }
    }
}

@Preview(name = "Busca e chips", group = "Itens da Home", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun SearchAndChipsPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SearchField(onClick = {})
            InfoChip(R.drawable.ic_flame, "95 Kcal")
            InfoChip(R.drawable.ic_timer, "20 Min")
        }
    }
}
