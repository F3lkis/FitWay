package br.com.fitway.ui.review

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.MonthlyReview
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.historyStart
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.navigation.MonthlyReviewRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class MonthlyReviewUiState(
    val month: YearMonth,
    val months: List<YearMonth>,
    val isCurrentMonth: Boolean,
    val firstName: String,
    val review: MonthlyReview,
    val favoriteTitle: String?,
    val favoriteImageKey: String?,
)

class MonthlyReviewViewModel(
    workouts: WorkoutRepository,
    private val training: TrainingRepository,
    private val savedState: SavedStateHandle,
    initialDate: LocalDate,
) : ViewModel() {

    private val monthFlow = savedState.getStateFlow(KEY_MONTH, reviewableMonth(YearMonth.from(initialDate), training.today()).toString())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MonthlyReviewUiState?> = monthFlow.map(YearMonth::parse).flatMapLatest { month ->
        combine(
            training.observeDays(month.atDay(1), month.atEndOfMonth()),
            workouts.observeAll(),
            training.observeProfile(),
            training.observeToday(),
        ) { days, catalog, profile, today -> monthlyReviewUiState(month, today, days, catalog, profile) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun selectMonth(month: YearMonth) {
        savedState[KEY_MONTH] = reviewableMonth(month, training.today()).toString()
    }

    companion object {
        private const val KEY_MONTH = "review_month"

        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val savedState = createSavedStateHandle()
                MonthlyReviewViewModel(
                    container.workoutRepository,
                    container.trainingRepository,
                    savedState,
                    LocalDate.ofEpochDay(savedState.toRoute<MonthlyReviewRoute>().epochDay),
                )
            }
        }
    }
}

fun reviewableMonths(today: LocalDate): List<YearMonth> = listOf(YearMonth.from(historyStart(today)), YearMonth.from(today))

fun reviewableMonth(month: YearMonth, today: LocalDate): YearMonth {
    val months = reviewableMonths(today)
    return month.coerceIn(months.first(), months.last())
}

fun monthlyReviewUiState(
    month: YearMonth,
    today: LocalDate,
    days: List<DayPlan>,
    catalog: List<Workout>,
    profile: UserProfile,
): MonthlyReviewUiState {
    val review = MonthlyReview.of(month, days, today)
    val favorite = catalog.firstOrNull { it.id == review.favoriteWorkoutId }
    return MonthlyReviewUiState(
        month = month,
        months = reviewableMonths(today),
        isCurrentMonth = month == YearMonth.from(today),
        firstName = profile.firstName,
        review = review,
        favoriteTitle = favorite?.title,
        favoriteImageKey = favorite?.imageKey,
    )
}
