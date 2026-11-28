package br.com.fitway.ui

import android.app.AlarmManager
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import br.com.fitway.AppContainer
import br.com.fitway.FakeGoogleSignIn
import br.com.fitway.TestApp
import br.com.fitway.TestApp.workoutId
import br.com.fitway.auth.GoogleSignInResult
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.ui.navigation.ActivityTabRoute
import br.com.fitway.ui.navigation.FitWayApp
import br.com.fitway.ui.navigation.FitWayRoot
import br.com.fitway.ui.navigation.HomeRoute
import br.com.fitway.ui.navigation.ProfileTabRoute
import br.com.fitway.ui.navigation.ScheduleRoute
import br.com.fitway.ui.navigation.WorkoutDetailRoute
import br.com.fitway.ui.theme.FitWayTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class FitWayAppTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var container: AppContainer

    @After
    fun tearDown() = container.database.close()

    private fun start(destination: (AppContainer) -> Any) {
        container = TestApp.install()
        val route = destination(container)
        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = route) } }
    }

    private fun waitForText(text: String) =
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun eventually(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "condição não atingida" }
            composeRule.waitForIdle()
            Thread.sleep(20)
        }
    }

    private fun titlesOn(date: LocalDate): List<String> = runBlocking {
        container.trainingRepository.observeDay(date).first().scheduled.map { it.workout.title }
    }

    private fun todayTitles(): List<String> = titlesOn(TestApp.TODAY)

    @Test
    fun onboardingIsShownOnceAndOpensHome() {
        container = TestApp.install(onboardingDone = false)
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Comece já")
        composeRule.onNodeWithText("Comece já").performClick()

        waitForText("João Gomes")
        composeRule.onNodeWithText("Home").assertIsSelected()
        eventually { runBlocking { container.trainingRepository.profile().onboardingDone } }
    }

    @Test
    fun homeShowsTodaysScheduleAndBottomBarSwitchesTabs() {
        start { HomeRoute }
        waitForText("100 Flexões")
        composeRule.onNodeWithText("20 Agachamentos").assertExists()
        composeRule.onNodeWithText("Bom dia!").assertExists()

        composeRule.onNodeWithContentDescription("Pesquisar").performClick()
        waitForText("Melhor para Você")

        composeRule.onNodeWithContentDescription("Ajustes").performClick()
        waitForText("Ajuste seu treino")
        composeRule.onNodeWithText("Ajustes").assertIsSelected()
    }

    @Test
    fun eachWorkoutOpensItsOwnDetail() {
        start { HomeRoute }
        waitForText("100 Flexões")
        composeRule.onNodeWithText("Flexões").performScrollTo().performClick()

        waitForText("Cinco séries de 20 flexões para peito, ombros e tríceps.")
        composeRule.onNodeWithText("Seu Treino").assertExists()
        composeRule.onNodeWithText("20 reps").assertExists()

        composeRule.onNodeWithContentDescription("Voltar").performClick()
        waitForText("João Gomes")
    }

    @Test
    fun warmupsOpenTheWarmupScreen() {
        start { WorkoutDetailRoute(it.workoutId("aquecimento-costas")) }
        waitForText("Aquecimento")
        composeRule.onNodeWithText("Mobilidade e alongamento para a coluna e os ombros.").assertExists()
        composeRule.onNodeWithText("Alongamento de costas").assertExists()
    }

    @Test
    fun challengeTimerSavesProgressWhenPaused() {
        container = TestApp.install()
        val challengeId = container.workoutId("desafio-prancha")
        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = WorkoutDetailRoute(challengeId)) } }
        waitForText("05:00")

        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText("Começar desafio").performClick()
        composeRule.mainClock.advanceTimeBy(2_100)
        composeRule.onNodeWithText("04:58").assertExists()

        composeRule.onNodeWithText("Pausar desafio").performClick()
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithText("Continuar desafio").assertExists()
        composeRule.waitUntil(5_000) {
            runBlocking { container.trainingRepository.completedStepsToday(challengeId, 300) } == 2
        }
    }

    @Test
    fun finishingAWorkoutInThePlayerUpdatesHome() {
        start { HomeRoute }
        waitForText("100 Flexões")
        composeRule.onNodeWithText("Flexões").performScrollTo().performClick()
        waitForText("Começar treino")
        composeRule.onNodeWithText("Começar treino").performClick()

        waitForText("20 repetições")
        repeat(4) {
            composeRule.onNodeWithText("Concluí").performClick()
            waitForText("Pular descanso")
            composeRule.onNodeWithText("Pular descanso").performClick()
            waitForText("Concluí")
        }
        composeRule.onNodeWithText("Concluí").performClick()
        waitForText("Treino concluído!")
        composeRule.onNodeWithText("Concluir").performClick()

        waitForText("Seu Treino")
        composeRule.onNodeWithContentDescription("Voltar").performClick()
        waitForText("João Gomes")
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText("100%")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun schedulingInTheAgendaShowsOnHome() {
        start { HomeRoute }
        waitForText("Agenda")
        composeRule.onNodeWithText("Agenda").performScrollTo().performClick()

        waitForText("Treinos do dia")
        composeRule.onNodeWithContentDescription("Adicionar Bíceps").performScrollTo().performClick()
        eventually { "Bíceps" in todayTitles() }

        composeRule.onNodeWithContentDescription("Voltar").performScrollTo().performClick()
        waitForText("192 roscas")
    }

    @Test
    fun removingFromTheAgendaUpdatesActivity() {
        start { ActivityTabRoute }
        waitForText("100 Flexões")
        composeRule.onNodeWithContentDescription("Abrir agenda do dia").performScrollTo().performClick()

        waitForText("Treinos do dia")
        composeRule.onNodeWithContentDescription("Remover Flexões").performClick()
        eventually { "Flexões" !in todayTitles() }
        composeRule.onNodeWithContentDescription("Voltar").performClick()

        waitForText("Ajuste seu treino")
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText("100 Flexões")).fetchSemanticsNodes().isEmpty() }
        assertEquals(listOf("Agachamento", "Prancha"), todayTitles())
    }

    @Test
    fun activityWaterCardAddsACupAndLocationCycles() {
        start { ActivityTabRoute }
        waitForText("0/8 Copos")
        composeRule.onNodeWithText("Water").performClick()
        waitForText("1/8 Copos")

        composeRule.onNodeWithText("Local: Academia").performScrollTo().performClick()
        waitForText("Local: Ao ar livre")
        assertEquals(TrainingEnvironment.OUTDOOR, runBlocking { container.trainingRepository.profile() }.preferredEnvironment)
    }

    @Test
    fun signingInWithGoogleShowsTheNameOnProfileAndHome() {
        val google = FakeGoogleSignIn(GoogleSignInResult.Success(GoogleAccount("Maria Souza", "maria@example.com")))
        container = TestApp.install(account = null, googleSignIn = google)
        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = HomeRoute) } }
        waitForText("Boas-vindas!")

        composeRule.onNodeWithContentDescription("Perfil").performClick()
        waitForText("Entrar com Google")
        composeRule.onNodeWithText("Entrar com Google").performClick()
        waitForText("maria@example.com")
        composeRule.onNodeWithText("Maria Souza").assertExists()

        composeRule.onNodeWithContentDescription("Home").performClick()
        waitForText("Maria Souza")

        composeRule.onNodeWithContentDescription("Perfil").performClick()
        waitForText("Sair da conta")
        composeRule.onNodeWithText("Sair da conta").performClick()
        waitForText("Vamos personalizar seus treinos")
        assertEquals(1, google.signOutCalls)
        assertFalse(runBlocking { container.trainingRepository.profile() }.isIdentified)
        composeRule.onNodeWithContentDescription("Home").assertDoesNotExist()
    }

    @Test
    fun loginIsRequiredAtStartAndHomeGreetsByName() {
        val google = FakeGoogleSignIn(GoogleSignInResult.Success(GoogleAccount("Maria Souza", "maria@example.com")))
        container = TestApp.install(account = null, googleSignIn = google)
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Vamos personalizar seus treinos")
        composeRule.onNodeWithContentDescription("Home").assertDoesNotExist()
        composeRule.onNodeWithText("Entrar com Google").performClick()

        waitForText("Maria Souza")
        composeRule.onNodeWithText("Bom dia!").assertExists()
        composeRule.onNodeWithText("Home").assertIsSelected()
    }

    @Test
    fun onboardingLeadsToLoginWhenThereIsNoAccount() {
        container = TestApp.install(onboardingDone = false, account = null)
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Comece já")
        composeRule.onNodeWithText("Comece já").performClick()
        waitForText("Vamos personalizar seus treinos")
    }

    @Test
    fun withoutGoogleTheUserContinuesWithTheirName() {
        container = TestApp.install(account = null, googleSignIn = FakeGoogleSignIn(GoogleSignInResult.NotConfigured))
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Entrar com Google")
        composeRule.onNodeWithText("Sem conta Google?").assertDoesNotExist()
        composeRule.onNodeWithText("Entrar com Google").performClick()

        waitForText("Sem conta Google?")
        composeRule.onNode(hasSetTextAction()).performTextInput("  Ana   Lima ")
        composeRule.onNodeWithText("Continuar").performScrollTo().performClick()

        waitForText("Ana Lima")
        composeRule.onNodeWithText("Bom dia!").assertExists()
        assertEquals("Ana Lima", runBlocking { container.trainingRepository.profile() }.displayName)
        assertEquals(null, runBlocking { container.trainingRepository.profile() }.account)
    }

    @Test
    fun cancellingGoogleKeepsTheLoginWithoutTheNameOption() {
        container = TestApp.install(account = null, googleSignIn = FakeGoogleSignIn(GoogleSignInResult.Cancelled))
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Entrar com Google")
        composeRule.onNodeWithText("Entrar com Google").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Sem conta Google?").assertDoesNotExist()
        composeRule.onNodeWithText("Vamos personalizar seus treinos").assertExists()
    }

    @Test
    fun withoutAGoogleClientIdTheNameOptionShowsRightAway() {
        val google = FakeGoogleSignIn(GoogleSignInResult.NotConfigured, isConfigured = false)
        container = TestApp.install(account = null, googleSignIn = google)
        composeRule.setContent { FitWayTheme { FitWayRoot() } }

        waitForText("Sem conta Google?")
    }

    @Test
    fun weeklySchedulingRepeatsTheWorkoutAndCanBeStopped() {
        start { ScheduleRoute(TestApp.TODAY.toEpochDay()) }
        waitForText("Repetir toda terça-feira")
        composeRule.onNodeWithText("Repetir toda terça-feira").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Adicionar Bíceps").performScrollTo().performClick()

        eventually { "Bíceps" in todayTitles() }
        assertTrue("Bíceps" in titlesOn(TestApp.TODAY.plusWeeks(1)))
        assertTrue("Bíceps" in titlesOn(TestApp.TODAY.plusWeeks(9)))
        assertFalse("Bíceps" in titlesOn(TestApp.TODAY.plusDays(1)))

        waitForText("Toda semana")
        composeRule.onNodeWithContentDescription("Remover Bíceps").performScrollTo().performClick()
        waitForText("Parar de repetir")
        composeRule.onNodeWithText("Parar de repetir").performClick()

        eventually { "Bíceps" !in todayTitles() }
        assertFalse("Bíceps" in titlesOn(TestApp.TODAY.plusWeeks(1)))
        assertFalse("Bíceps" in titlesOn(TestApp.TODAY.plusWeeks(12)))
    }

    @Test
    fun monthlyReviewOpensFromActivityAndShowsTheMonth() {
        start { ActivityTabRoute }
        runBlocking {
            val training = container.trainingRepository
            val pushups = training.observeDay(TestApp.TODAY).first().scheduled.first { it.workout.title == "Flexões" }.workout
            training.recordSession(pushups, pushups.totalSteps, pushups.totalSteps, pushups.totalSteps, 600, 0)
        }
        waitForText("Resumo do mês")
        composeRule.onNodeWithText("Resumo do mês").performClick()

        waitForText("Seu novembro no FitWay")
        composeRule.onNodeWithText("João, este é o seu mês").assertExists()
        composeRule.onNodeWithText("Próximo").performClick()
        waitForText("Treinos concluídos")
        composeRule.onNodeWithText("em 1 dia de treino").assertExists()
    }

    @Test
    fun googleSignInWithoutClientIdShowsAMessage() {
        container = TestApp.install(account = null, googleSignIn = FakeGoogleSignIn(GoogleSignInResult.NotConfigured))
        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = ProfileTabRoute) } }
        waitForText("Entrar com Google")

        composeRule.onNodeWithText("Entrar com Google").performClick()
        waitForText("O login com Google ainda não foi configurado neste app.")
        assertEquals(null, runBlocking { container.trainingRepository.profile() }.account)
    }

    @Test
    fun turningRemindersOffCancelsTheDailyAlarm() {
        container = TestApp.install()
        val alarms = shadowOf(RuntimeEnvironment.getApplication().getSystemService(AlarmManager::class.java))
        runBlocking { container.reminderScheduler.sync(container.trainingRepository.profile()) }
        assertNotNull(alarms.peekNextScheduledAlarm())

        composeRule.setContent { FitWayTheme { FitWayApp(startDestination = ProfileTabRoute) } }
        waitForText("07:00")
        composeRule.onNodeWithText("Lembretes de treino").performClick()

        eventually { !runBlocking { container.trainingRepository.profile() }.remindersEnabled }
        eventually { alarms.peekNextScheduledAlarm() == null }
    }
}
