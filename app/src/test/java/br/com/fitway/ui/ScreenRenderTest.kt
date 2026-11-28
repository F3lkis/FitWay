package br.com.fitway.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import br.com.fitway.AppContainer
import br.com.fitway.TestApp
import br.com.fitway.TestApp.workoutId
import br.com.fitway.data.toEntity
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.domain.model.WorkoutSession
import br.com.fitway.ui.navigation.ActivityTabRoute
import br.com.fitway.ui.navigation.ExploreRoute
import br.com.fitway.ui.navigation.FitWayApp
import br.com.fitway.ui.navigation.HomeRoute
import br.com.fitway.ui.navigation.LoginRoute
import br.com.fitway.ui.navigation.MonthlyReviewRoute
import br.com.fitway.ui.navigation.OnboardingRoute
import br.com.fitway.ui.navigation.PlayerRoute
import br.com.fitway.ui.navigation.ProfileTabRoute
import br.com.fitway.ui.navigation.ScheduleRoute
import br.com.fitway.ui.navigation.WorkoutDetailRoute
import br.com.fitway.ui.theme.FitWayTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class ScreenRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var container: AppContainer? = null

    @After
    fun tearDown() {
        container?.database?.close()
    }

    @Test fun onboarding() = render("onboarding", waitFor = "Comece já") { OnboardingRoute }

    @Test fun home() = render("home", waitFor = "100 Flexões") { HomeRoute }

    @Test fun explore() = render("explore", waitFor = "Melhor para Você") { ExploreRoute }

    @Test fun activity() = render("activity", waitFor = "100 Flexões") { ActivityTabRoute }

    @Test fun workout() = render("workout", waitFor = "Treino de Pernas") { WorkoutDetailRoute(it.workoutId("treino-de-pernas")) }

    @Test fun challenge() = render("challenge", waitFor = "Desafio do Polichinelo") {
        WorkoutDetailRoute(it.workoutId("desafio-polichinelo"))
    }

    @Test fun player() = render("player", waitFor = "Polichinelo") { PlayerRoute(it.workoutId("treino-de-pernas")) }

    @Test fun profile() = render("profile", waitFor = "Lembretes de treino") { ProfileTabRoute }

    @Test fun schedule() = render("schedule", waitFor = "Treinos do dia") { ScheduleRoute(TestApp.TODAY.toEpochDay()) }

    @Test fun profileSignedOut() = render("profile-signed-out", waitFor = "Entrar com Google", account = null) { ProfileTabRoute }

    @Test fun homeSignedOut() = render("home-signed-out", waitFor = "100 Flexões", account = null) { HomeRoute }

    @Test fun homeLargeFont() = render("large-home", waitFor = "100 Flexões", fontScale = 1.5f) { HomeRoute }

    @Test fun activityLargeFont() = render("large-activity", waitFor = "100 Flexões", fontScale = 1.5f) { ActivityTabRoute }

    @Test fun exploreLargeFont() = render("large-explore", waitFor = "Melhor para Você", fontScale = 1.5f) { ExploreRoute }

    @Test fun scheduleLargeFont() = render("large-schedule", waitFor = "Treinos do dia", fontScale = 1.5f) {
        ScheduleRoute(TestApp.TODAY.toEpochDay())
    }

    @Test fun profileLargeFont() = render("large-profile", waitFor = "Lembretes de treino", fontScale = 1.5f) { ProfileTabRoute }

    @Test fun playerLargeFont() = render("large-player", waitFor = "Polichinelo", fontScale = 1.5f) {
        PlayerRoute(it.workoutId("treino-de-pernas"))
    }

    @Test fun login() = render("login", waitFor = "Vamos personalizar seus treinos", account = null) { LoginRoute }

    @Test fun loginLargeFont() = render("large-login", waitFor = "Vamos personalizar seus treinos", account = null, fontScale = 1.5f) {
        LoginRoute
    }

    @Test fun monthlyReview() = render("monthly-review", waitFor = "Seu novembro no FitWay", setup = ::trainSomeDays) {
        MonthlyReviewRoute(TestApp.TODAY.toEpochDay())
    }

    @Test fun monthlyReviewEmpty() = render("monthly-review-empty", waitFor = "Nenhum treino registrado em novembro") {
        MonthlyReviewRoute(TestApp.TODAY.toEpochDay())
    }

    private fun trainSomeDays(container: AppContainer): Unit = runBlocking {
        val training = container.trainingRepository
        val pushups = requireNotNull(container.workoutRepository.findWorkout(container.workoutId("flexoes")))
        for (daysAgo in listOf(0L, 1L, 2L, 5L, 9L)) {
            container.database.trainingDao().insertSession(
                WorkoutSession(
                    workoutId = pushups.id,
                    date = TestApp.TODAY.minusDays(daysAgo),
                    startedAt = 0,
                    finishedAt = 0,
                    completedSteps = pushups.totalSteps,
                    totalSteps = pushups.totalSteps,
                    durationSeconds = 1_200,
                    calories = pushups.calories,
                ).toEntity(),
            )
        }
        training.schedule(pushups.id, TestApp.TODAY.minusDays(1))
        Unit
    }

    private fun render(
        name: String,
        waitFor: String,
        account: GoogleAccount? = TestApp.ACCOUNT,
        fontScale: Float = 1f,
        setup: (AppContainer) -> Unit = {},
        route: (AppContainer) -> Any,
    ) {
        RuntimeEnvironment.setFontScale(fontScale)
        val installed = TestApp.install(account = account).also { container = it }
        setup(installed)
        val destination = route(installed)
        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = destination) } }
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText(waitFor)).fetchSemanticsNodes().isNotEmpty() }
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/outputs/screens").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
