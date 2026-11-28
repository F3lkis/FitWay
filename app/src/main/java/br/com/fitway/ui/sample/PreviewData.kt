package br.com.fitway.ui.sample

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.domain.model.PartOfDay
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.WeeklyPlan
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.domain.model.WorkoutSession
import br.com.fitway.ui.activity.activityUiState
import br.com.fitway.ui.components.CalendarDayUi
import br.com.fitway.ui.components.toUi
import br.com.fitway.ui.components.weekStart
import br.com.fitway.ui.explore.exploreUiState
import br.com.fitway.ui.home.homeUiState
import br.com.fitway.ui.player.PlayerPhase
import br.com.fitway.ui.player.PlayerUiState
import br.com.fitway.ui.profile.ProfileUiState
import br.com.fitway.ui.review.monthlyReviewUiState
import br.com.fitway.ui.schedule.scheduleUiState
import br.com.fitway.ui.workout.WorkoutDetailUi
import br.com.fitway.ui.workout.detailUi
import java.time.LocalDate
import java.time.YearMonth

object PreviewData {

    private val today: LocalDate = LocalDate.of(2026, 11, 24)
    private val catalog = WorkoutCatalog.withIds
    private val profile = UserProfile(account = GoogleAccount("João Gomes", "joao@example.com"))

    private fun session(workout: Workout, fraction: Float, date: LocalDate = today) = WorkoutSession(
        workoutId = workout.id,
        date = date,
        startedAt = 0,
        finishedAt = 0,
        completedSteps = (workout.totalSteps * fraction).toInt(),
        totalSteps = workout.totalSteps,
        durationSeconds = (workout.durationMinutes * 60 * fraction).toInt(),
        calories = (workout.calories * fraction).toInt(),
    )

    private val pushups = WorkoutCatalog.byKey("flexoes")
    private val squat = WorkoutCatalog.byKey("agachamento")
    private val plank = WorkoutCatalog.byKey("prancha-iniciante")

    private val todaySchedules = listOf(1L to pushups, 2L to squat, 3L to plank)
    private val todaySessions = listOf(session(pushups, 0.4f), session(squat, 0.5f), session(plank, 1f))

    private val todayPlan = DayPlan.of(date = today, schedules = todaySchedules, sessions = todaySessions)

    private val legs = WorkoutCatalog.byKey("treino-de-pernas")

    private val week: List<DayPlan> = (0L..6L).map { offset ->
        val date = weekStart(today).plusDays(offset)
        when {
            date == today -> todayPlan
            offset == 0L -> DayPlan.of(date, listOf(10L to legs), listOf(session(legs, 1f, date)))
            offset % 3 == 0L -> DayPlan(date, emptyList(), emptyList())
            else -> DayPlan.of(date, listOf(10L + offset to legs), emptyList())
        }
    }

    private val weeklyPlan = WeeklyPlan(id = 1L, workoutId = pushups.id, dayOfWeek = today.dayOfWeek, startDate = today)

    private val weekWithWeeklyPlan: List<DayPlan> = week.map { day ->
        if (day.date == today) DayPlan.of(today, todaySchedules, todaySessions, weeklyPlanIds = mapOf(1L to weeklyPlan.id)) else day
    }

    val home = homeUiState(profile, catalog.filter { it.placement == Placement.TRENDING }, todayPlan)

    val homeEvening = homeUiState(profile, catalog.filter { it.placement == Placement.TRENDING }, todayPlan, PartOfDay.EVENING)

    val explore = exploreUiState(
        banner = catalog.filter { it.placement == Placement.BANNER },
        workouts = catalog.filter { it.kind == WorkoutKind.WORKOUT },
        challenges = catalog.filter { it.kind == WorkoutKind.CHALLENGE },
        warmups = catalog.filter { it.kind == WorkoutKind.WARMUP },
    )

    val activity = activityUiState(today, today, week, waterCups = 6, profile = profile)

    val workout = detailUi(WorkoutCatalog.byKey("treino-de-pernas"), todayPlan)

    val challenge = detailUi(WorkoutCatalog.byKey("desafio-polichinelo"), todayPlan)

    val player: PlayerUiState = WorkoutCatalog.byKey("treino-de-pernas").let { legs ->
        PlayerUiState(
            phase = PlayerPhase.Exercise,
            workoutTitle = legs.title,
            workoutImageKey = legs.imageKey,
            exercise = legs.exercises[0].toUi(0),
            nextExercise = legs.exercises[1].toUi(1),
            round = 2,
            totalRounds = legs.rounds,
            exerciseNumber = 1,
            exercisesPerRound = legs.exercises.size,
            remainingSeconds = 18,
            progress = 3f / legs.totalSteps,
            elapsedSeconds = 245,
            caloriesBurned = 12,
        )
    }

    val schedule = scheduleUiState(
        date = today,
        today = today,
        kind = WorkoutKind.WORKOUT,
        week = week,
        catalog = catalog.filter { it.kind == WorkoutKind.WORKOUT },
        profile = profile,
    )

    private val emptyDay = DayPlan(today, emptyList(), emptyList())

    val homeEmpty = homeUiState(UserProfile(), catalog.filter { it.placement == Placement.TRENDING }, emptyDay)

    val warmup = detailUi(WorkoutCatalog.byKey("aquecimento-perna"), todayPlan)

    val playerReps: PlayerUiState = WorkoutCatalog.byKey("flexoes").let { pushups ->
        player.copy(
            workoutTitle = pushups.title,
            exercise = pushups.exercises[0].toUi(0),
            nextExercise = pushups.exercises[0].toUi(0),
            round = 3,
            totalRounds = pushups.rounds,
            exerciseNumber = 1,
            exercisesPerRound = 1,
            remainingSeconds = null,
            progress = 2f / pushups.totalSteps,
        )
    }

    val playerRest: PlayerUiState = player.copy(phase = PlayerPhase.Rest, remainingSeconds = 8)

    val playerPaused: PlayerUiState = player.copy(isPaused = true)

    val playerFinished: PlayerUiState = player.copy(
        phase = PlayerPhase.Finished,
        progress = 1f,
        remainingSeconds = null,
        elapsedSeconds = 1_210,
        caloriesBurned = 95,
    )

    val playerUnavailable: PlayerUiState = PlayerUiState(phase = PlayerPhase.Unavailable, workoutTitle = "Treino novo")

    val scheduleRestDay = scheduleUiState(
        date = today.plusDays(2),
        today = today,
        kind = WorkoutKind.WARMUP,
        week = week,
        catalog = catalog.filter { it.kind == WorkoutKind.WARMUP },
        profile = profile,
    )

    val schedulePastDay = scheduleUiState(
        date = weekStart(today),
        today = today,
        kind = WorkoutKind.CHALLENGE,
        week = week,
        catalog = catalog.filter { it.kind == WorkoutKind.CHALLENGE },
        profile = profile,
    )

    val calendarDays = week.map { CalendarDayUi(it.date, it.status(today)) }

    val activityOtherDay = activityUiState(today.plusDays(1), today, week, waterCups = 2, profile = profile)

    val profileSignedIn = ProfileUiState(profile.account, remindersEnabled = true, reminderMinutes = 7 * 60, signingIn = false)

    val profileSignedOut = ProfileUiState(null, remindersEnabled = true, reminderMinutes = 7 * 60, signingIn = false)

    val profileLocal = profileSignedOut.copy(name = "Ana Lima")

    val loginGoogleUnavailable = profileSignedOut.copy(googleUnavailable = true)

    val scheduleWeekly = scheduleUiState(
        date = today,
        today = today,
        kind = WorkoutKind.WORKOUT,
        week = weekWithWeeklyPlan,
        catalog = catalog.filter { it.kind == WorkoutKind.WORKOUT },
        profile = profile,
        repeatWeekly = true,
        weeklyPlans = listOf(weeklyPlan),
    )

    private val reviewMonth = YearMonth.from(today)

    private val reviewDays: List<DayPlan> = (1..reviewMonth.lengthOfMonth()).map { dayOfMonth ->
        val date = reviewMonth.atDay(dayOfMonth)
        val workout = if (dayOfMonth % 3 == 0) squat else pushups
        val trained = !date.isAfter(today) && date.dayOfWeek.value <= 5 && dayOfMonth % 4 != 0
        DayPlan.of(
            date = date,
            schedules = if (date.dayOfWeek.value <= 5) listOf(100L + dayOfMonth to workout) else emptyList(),
            sessions = if (trained) listOf(session(workout, 1f, date)) else emptyList(),
        )
    }

    val monthlyReview = monthlyReviewUiState(reviewMonth, today, reviewDays, catalog, profile)

    val monthlyReviewEmpty = monthlyReviewUiState(reviewMonth.minusMonths(1), today, emptyList(), catalog, profile)

    val profileSigningIn = profileSignedOut.copy(signingIn = true)

    val profileRemindersOff = profileSignedIn.copy(remindersEnabled = false, reminderMinutes = 19 * 60 + 30)

    val routines: List<WorkoutDetailUi> = catalog.filter { it.kind != WorkoutKind.CHALLENGE }.map { detailUi(it, emptyDay) }

    val challenges: List<WorkoutDetailUi> = catalog.filter { it.kind == WorkoutKind.CHALLENGE }.map { detailUi(it, emptyDay) }
}

class RoutinePreviewProvider : PreviewParameterProvider<WorkoutDetailUi> {
    override val values: Sequence<WorkoutDetailUi> = PreviewData.routines.asSequence()
}

class ChallengePreviewProvider : PreviewParameterProvider<WorkoutDetailUi> {
    override val values: Sequence<WorkoutDetailUi> = PreviewData.challenges.asSequence()
}
