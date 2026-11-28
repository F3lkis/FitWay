package br.com.fitway.ui.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.fitway.AppContainer
import br.com.fitway.FitWayApplication
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.reminders.canPostNotifications
import br.com.fitway.ui.activity.ActivityScreen
import br.com.fitway.ui.activity.ActivityViewModel
import br.com.fitway.ui.challenge.ChallengeRoute
import br.com.fitway.ui.components.BottomBarBottomMargin
import br.com.fitway.ui.components.BottomBarSideMargin
import br.com.fitway.ui.components.FitWayBottomBar
import br.com.fitway.ui.components.FitWayTab
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.explore.ExploreScreen
import br.com.fitway.ui.explore.ExploreViewModel
import br.com.fitway.ui.home.HomeScreen
import br.com.fitway.ui.home.HomeViewModel
import br.com.fitway.ui.login.SignInRoute
import br.com.fitway.ui.onboarding.OnboardingScreen
import br.com.fitway.ui.player.PlayerScreen
import br.com.fitway.ui.player.PlayerViewModel
import br.com.fitway.ui.profile.ProfileRoute
import br.com.fitway.ui.profile.ProfileViewModel
import br.com.fitway.ui.review.MonthlyReviewScreen
import br.com.fitway.ui.review.MonthlyReviewViewModel
import br.com.fitway.ui.schedule.ScheduleScreen
import br.com.fitway.ui.schedule.ScheduleViewModel
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.workout.ScheduleResultMessages
import br.com.fitway.ui.workout.ScheduleWorkoutAction
import br.com.fitway.ui.workout.WorkoutDetailViewModel
import br.com.fitway.ui.workout.WorkoutScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object OnboardingRoute
@Serializable data object HomeRoute
@Serializable data object ExploreRoute
@Serializable data object ActivityTabRoute

@Serializable data class WorkoutDetailRoute(val workoutId: Long)

@Serializable data class PlayerRoute(val workoutId: Long, val exerciseIndex: Int = -1)

@Serializable data class ScheduleRoute(val epochDay: Long)

@Serializable data object ProfileTabRoute

@Serializable data object LoginRoute

@Serializable data class MonthlyReviewRoute(val epochDay: Long)

@Composable
private fun appContainer(): AppContainer = (LocalContext.current.applicationContext as FitWayApplication).container

@Composable
fun FitWayRoot() {
    val container = appContainer()
    val start by produceState<Any?>(null) {
        val profile = container.trainingRepository.profile()
        value = when {
            !profile.onboardingDone -> OnboardingRoute
            !profile.isIdentified -> LoginRoute
            else -> HomeRoute
        }
    }
    start?.let { FitWayApp(startDestination = it) } ?: Box(
        Modifier
            .fillMaxSize()
            .background(FitWayColors.Background),
    )
}

@Composable
fun FitWayApp(
    startDestination: Any,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val container = appContainer()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.toTab()
    val openWorkout: (Long) -> Unit = { navController.navigate(WorkoutDetailRoute(it)) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val context = LocalContext.current
    val goBack: () -> Unit = { navController.popBackStack() }

    Box(modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = startDestination) {
            composable<OnboardingRoute> {
                OnboardingScreen(
                    onStart = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !context.canPostNotifications()) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        scope.launch {
                            val training = container.trainingRepository
                            training.completeOnboarding()
                            navController.navigate(if (training.profile().isIdentified) HomeRoute else LoginRoute) {
                                popUpTo<OnboardingRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            composable<LoginRoute> {
                val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let { login ->
                    LaunchedEffect(login.isIdentified) {
                        if (login.isIdentified) {
                            navController.navigate(HomeRoute) {
                                popUpTo<LoginRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                    SignInRoute(
                        state = login,
                        errorMessages = viewModel.errorMessages,
                        onGoogleSignIn = viewModel::signIn,
                        onContinueWithName = viewModel::continueWithName,
                    )
                } ?: Loading(FitWayColors.Background)
            }
            composable<MonthlyReviewRoute> {
                val viewModel: MonthlyReviewViewModel = viewModel(factory = MonthlyReviewViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let { review ->
                    MonthlyReviewScreen(
                        state = review,
                        onBack = goBack,
                        onMonthSelected = viewModel::selectMonth,
                        onOpenSchedule = {
                            navController.navigate(ScheduleRoute(container.trainingRepository.today().toEpochDay()))
                        },
                    )
                } ?: Loading(FitWayColors.Ink)
            }
            composable<HomeRoute> {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let {
                    HomeScreen(
                        state = it,
                        onSearchClick = { navController.navigateToTab(FitWayTab.Explore) },
                        onWorkoutClick = openWorkout,
                        onOpenSchedule = {
                            navController.navigate(ScheduleRoute(container.trainingRepository.today().toEpochDay()))
                        },
                    )
                } ?: Loading(FitWayColors.Background)
            }
            composable<ExploreRoute> {
                val viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let { ExploreScreen(state = it, onWorkoutClick = openWorkout) } ?: Loading(FitWayColors.Background)
            }
            composable<ActivityTabRoute> {
                val viewModel: ActivityViewModel = viewModel(factory = ActivityViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let { activity ->
                    ActivityScreen(
                        state = activity,
                        onDateSelected = viewModel::selectDate,
                        onPreviousWeek = viewModel::previousWeek,
                        onNextWeek = viewModel::nextWeek,
                        onEnvironmentClick = viewModel::cycleEnvironment,
                        onChangeWater = viewModel::changeWater,
                        onWorkoutClick = openWorkout,
                        onOpenSchedule = { navController.navigate(ScheduleRoute(activity.selectedDate.toEpochDay())) },
                        onGymsClick = {},
                        onOpenReview = { navController.navigate(MonthlyReviewRoute(activity.selectedDate.toEpochDay())) },
                    )
                } ?: Loading(FitWayColors.Background)
            }
            composable<WorkoutDetailRoute> {
                val viewModel: WorkoutDetailViewModel = viewModel(factory = WorkoutDetailViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                ScheduleResultMessages(viewModel.scheduleEvents, snackbarHostState)
                val detail = state
                if (detail == null) {
                    Loading(FitWayColors.Ink)
                } else {
                    val scheduleAction: @Composable () -> Unit = {
                        ScheduleWorkoutAction(today = detail.today, onSchedule = viewModel::schedule)
                    }
                    val playExercise: (Int) -> Unit = { navController.navigate(PlayerRoute(detail.id, it)) }
                    if (detail.kind == WorkoutKind.CHALLENGE) {
                        ChallengeRoute(
                            state = detail,
                            onBack = goBack,
                            onRecordRun = viewModel::recordChallengeRun,
                            onPlayExercise = playExercise,
                            snackbarHostState = snackbarHostState,
                            scheduleAction = scheduleAction,
                        )
                    } else {
                        WorkoutScreen(
                            state = detail,
                            onBack = goBack,
                            onStartWorkout = { navController.navigate(PlayerRoute(detail.id)) },
                            onPlayExercise = playExercise,
                            snackbarHostState = snackbarHostState,
                            scheduleAction = scheduleAction,
                        )
                    }
                }
            }
            composable<PlayerRoute> {
                val viewModel: PlayerViewModel = viewModel(factory = PlayerViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val leave: () -> Unit = {
                    viewModel.save()
                    navController.popBackStack()
                }
                BackHandler(onBack = leave)
                PlayerScreen(
                    state = state,
                    onBack = leave,
                    onTogglePause = viewModel::togglePause,
                    onCompleteStep = viewModel::completeStep,
                    onSkip = viewModel::skip,
                )
            }
            composable<ProfileTabRoute> {
                val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    viewModel.signedOut.collect {
                        navController.navigate(LoginRoute) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
                state?.let {
                    ProfileRoute(
                        state = it,
                        errorMessages = viewModel.errorMessages,
                        onSignIn = viewModel::signIn,
                        onSignOut = viewModel::signOut,
                        onReminderChange = viewModel::setReminder,
                    )
                } ?: Loading(FitWayColors.Background)
            }
            composable<ScheduleRoute> {
                val viewModel: ScheduleViewModel = viewModel(factory = ScheduleViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                state?.let {
                    ScheduleScreen(
                        state = it,
                        onBack = goBack,
                        onDateSelected = viewModel::selectDate,
                        onPreviousWeek = viewModel::previousWeek,
                        onNextWeek = viewModel::nextWeek,
                        onKindSelected = viewModel::selectKind,
                        onRepeatWeeklyChange = viewModel::setRepeatWeekly,
                        onAdd = viewModel::add,
                        onRemove = viewModel::remove,
                        onStopWeekly = viewModel::stopWeekly,
                        onWorkoutClick = openWorkout,
                    )
                } ?: Loading(FitWayColors.Background)
            }
        }
        if (currentTab != null) {
            FitWayBottomBar(
                selectedTab = currentTab,
                onTabSelected = { navController.navigateToTab(it) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(navigationBarsAtLeast(BottomBarBottomMargin))
                    .padding(horizontal = BottomBarSideMargin),
            )
        }
    }
}

@Composable
private fun Loading(color: Color) {
    Box(
        Modifier
            .fillMaxSize()
            .background(color),
    )
}

private fun NavDestination.toTab(): FitWayTab? = when {
    hasRoute<HomeRoute>() -> FitWayTab.Home
    hasRoute<ExploreRoute>() -> FitWayTab.Explore
    hasRoute<ActivityTabRoute>() -> FitWayTab.Activity
    hasRoute<ProfileTabRoute>() -> FitWayTab.Profile
    else -> null
}

private fun NavHostController.navigateToTab(tab: FitWayTab) {
    val route: Any = when (tab) {
        FitWayTab.Home -> HomeRoute
        FitWayTab.Explore -> ExploreRoute
        FitWayTab.Activity -> ActivityTabRoute
        FitWayTab.Profile -> ProfileTabRoute
    }
    navigate(route) {
        popUpTo<HomeRoute> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
