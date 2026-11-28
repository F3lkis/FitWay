package br.com.fitway.ui.review

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.components.DetailTopBar
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.monthLabel
import br.com.fitway.ui.components.monthName
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.components.weekdayName
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import kotlinx.coroutines.launch
import java.time.YearMonth

data class ReviewSlide(
    val background: Color,
    val content: Color,
    val eyebrow: String,
    val value: String,
    val caption: String?,
    val imageKey: String? = null,
    val valueIsTitle: Boolean = false,
)

@Composable
fun MonthlyReviewScreen(
    state: MonthlyReviewUiState,
    onBack: () -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slides = reviewSlides(state)
    key(state.month) {
        val pager = rememberPagerState { slides.size }
        val scope = rememberCoroutineScope()
        val current = slides[pager.currentPage.coerceIn(slides.indices)]
        val background by animateColorAsState(current.background, label = "review-background")
        val isLast = pager.currentPage >= slides.lastIndex
        val darkSlide = current.content.luminance() > 0.5f
        SystemBarsAppearance(lightBackground = !darkSlide)
        Column(
            modifier
                .fillMaxSize()
                .background(background)
                .windowInsetsPadding(statusBarsAtLeast(28.dp)),
        ) {
            DetailTopBar(title = stringResource(R.string.review_title), onBack = onBack, contentColor = current.content)
            Spacer(Modifier.height(8.dp))
            MonthTabs(state.months, state.month, current.content, onMonthSelected)
            Spacer(Modifier.height(16.dp))
            StoryProgress(slides.size, pager.currentPage, current.content)
            HorizontalPager(
                state = pager,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { page -> SlideContent(slides[page]) }
            FitWayButton(
                text = when {
                    !state.review.hasActivity -> stringResource(R.string.action_schedule_workout)
                    isLast -> stringResource(R.string.player_finish)
                    else -> stringResource(R.string.review_next)
                },
                onClick = {
                    when {
                        !state.review.hasActivity -> onOpenSchedule()
                        isLast -> onBack()
                        else -> scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp),
                containerColor = if (darkSlide) FitWayColors.Lime else FitWayColors.Ink,
                contentColor = if (darkSlide) FitWayColors.Ink else FitWayColors.White,
            )
            Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
        }
    }
}

@Composable
private fun reviewSlides(state: MonthlyReviewUiState): List<ReviewSlide> {
    val review = state.review
    val month = monthName(state.month)
    val eyebrow = stringResource(R.string.review_intro_eyebrow, month)
    if (!review.hasActivity) {
        return listOf(
            ReviewSlide(
                background = FitWayColors.Ink,
                content = FitWayColors.White,
                eyebrow = eyebrow,
                value = stringResource(R.string.review_empty_title, month),
                caption = stringResource(R.string.review_empty_message),
                valueIsTitle = true,
            ),
        )
    }
    val minutes = (review.trainingSeconds + 30) / 60
    return buildList {
        add(
            ReviewSlide(
                background = FitWayColors.Ink,
                content = FitWayColors.Lime,
                eyebrow = eyebrow,
                value = if (state.firstName.isBlank()) {
                    stringResource(R.string.review_intro_title)
                } else {
                    stringResource(R.string.review_intro_title_named, state.firstName)
                },
                caption = stringResource(if (state.isCurrentMonth) R.string.review_intro_current else R.string.review_intro_past),
                valueIsTitle = true,
            ),
        )
        add(
            if (review.completedWorkouts > 0) {
                ReviewSlide(
                    background = FitWayColors.Lime,
                    content = FitWayColors.Ink,
                    eyebrow = stringResource(R.string.review_completed_eyebrow),
                    value = review.completedWorkouts.toString(),
                    caption = pluralStringResource(R.plurals.review_completed_caption, review.activeDays, review.activeDays),
                )
            } else {
                ReviewSlide(
                    background = FitWayColors.Lime,
                    content = FitWayColors.Ink,
                    eyebrow = stringResource(R.string.review_active_days_eyebrow),
                    value = review.activeDays.toString(),
                    caption = stringResource(R.string.review_active_days_caption),
                )
            },
        )
        add(
            ReviewSlide(
                background = FitWayColors.Purple,
                content = FitWayColors.Ink,
                eyebrow = stringResource(R.string.review_time_eyebrow),
                value = if (minutes >= 60) {
                    stringResource(R.string.review_hours_minutes, minutes / 60, minutes % 60)
                } else {
                    stringResource(R.string.minutes_value_lower, minutes)
                },
                caption = stringResource(R.string.review_time_caption, review.calories),
            ),
        )
        if (state.favoriteTitle != null) {
            add(
                ReviewSlide(
                    background = FitWayColors.Pink,
                    content = FitWayColors.Ink,
                    eyebrow = stringResource(R.string.review_favorite_eyebrow),
                    value = state.favoriteTitle,
                    caption = pluralStringResource(R.plurals.review_favorite_caption, review.favoriteWorkoutDays, review.favoriteWorkoutDays),
                    imageKey = state.favoriteImageKey,
                    valueIsTitle = true,
                ),
            )
        }
        add(
            ReviewSlide(
                background = FitWayColors.Apricot,
                content = FitWayColors.Ink,
                eyebrow = stringResource(R.string.review_streak_eyebrow),
                value = pluralStringResource(R.plurals.review_streak_value, review.longestStreak, review.longestStreak),
                caption = review.strongestWeekday?.let { stringResource(R.string.review_streak_caption, weekdayName(it)) },
            ),
        )
        if (review.plannedWorkouts > 0) {
            add(
                ReviewSlide(
                    background = FitWayColors.Violet,
                    content = FitWayColors.Ink,
                    eyebrow = stringResource(R.string.review_plan_eyebrow),
                    value = stringResource(R.string.percent, review.plannedDone * 100 / review.plannedWorkouts),
                    caption = stringResource(R.string.review_plan_caption, review.plannedDone, review.plannedWorkouts),
                ),
            )
        }
    }
}

@Composable
private fun MonthTabs(months: List<YearMonth>, selected: YearMonth, content: Color, onSelected: (YearMonth) -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 20.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        months.forEach { month ->
            val isSelected = month == selected
            val shape = RoundedCornerShape(43.dp)
            Text(
                text = monthLabel(month.atDay(1)),
                modifier = Modifier
                    .clip(shape)
                    .background(if (isSelected) content else Color.Transparent)
                    .border(1.dp, content.copy(alpha = if (isSelected) 1f else 0.5f), shape)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelected(month) })
                    .heightIn(min = 48.dp)
                    .wrapContentHeight()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                style = FitWayType.NavLabel,
                color = if (isSelected) contentColorOn(content) else content,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private fun contentColorOn(color: Color): Color = if (color.luminance() > 0.5f) FitWayColors.Ink else FitWayColors.White

@Composable
private fun StoryProgress(count: Int, current: Int, color: Color) {
    val position = stringResource(R.string.review_position, current + 1, count)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clearAndSetSemantics { contentDescription = position },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = if (index <= current) 1f else 0.3f)),
            )
        }
    }
}

@Composable
private fun SlideContent(slide: ReviewSlide) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            slide.imageKey?.let {
                WorkoutImage(it, ArtSlot.Tile, Modifier.size(140.dp), RoundedCornerShape(23.dp))
                Spacer(Modifier.height(24.dp))
            }
            Text(slide.eyebrow, style = FitWayType.Highlight, color = slide.content.copy(alpha = 0.8f))
            Spacer(Modifier.height(12.dp))
            Text(
                text = slide.value,
                modifier = Modifier.semantics { heading() },
                style = if (slide.valueIsTitle) FitWayType.StoryTitle else FitWayType.StoryValue,
                color = slide.content,
            )
            slide.caption?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, style = FitWayType.StoryCaption, color = slide.content)
            }
        }
    }
}

@Preview(name = "Resumo do mês", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun MonthlyReviewPreview() {
    FitWayTheme { MonthlyReviewScreen(PreviewData.monthlyReview, onBack = {}, onMonthSelected = {}, onOpenSchedule = {}) }
}

@Preview(name = "Resumo do mês sem treinos", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun MonthlyReviewEmptyPreview() {
    FitWayTheme { MonthlyReviewScreen(PreviewData.monthlyReviewEmpty, onBack = {}, onMonthSelected = {}, onOpenSchedule = {}) }
}

@Preview(name = "Páginas do resumo", group = "Itens do Resumo", showBackground = true, widthDp = 390)
@Composable
private fun ReviewSlidesPreview() {
    FitWayTheme {
        Column {
            reviewSlides(PreviewData.monthlyReview).forEach { slide ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(slide.background),
                ) { SlideContent(slide) }
            }
            Box(Modifier.background(FitWayColors.Ink).padding(vertical = 12.dp)) {
                Column {
                    MonthTabs(PreviewData.monthlyReview.months, PreviewData.monthlyReview.month, FitWayColors.Lime, onSelected = {})
                    Spacer(Modifier.height(12.dp))
                    StoryProgress(6, 2, FitWayColors.Lime)
                }
            }
        }
    }
}
