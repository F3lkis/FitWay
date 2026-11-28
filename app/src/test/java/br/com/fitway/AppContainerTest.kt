package br.com.fitway

import br.com.fitway.TestApp.workoutId
import br.com.fitway.data.toEntity
import br.com.fitway.domain.model.MonthlyReview
import br.com.fitway.domain.model.WorkoutSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppContainerTest {

    private val container = TestApp.install()

    @After
    fun tearDown() = container.database.close()

    private fun sessionOn(date: LocalDate) = runBlocking {
        val pushups = requireNotNull(container.workoutRepository.findWorkout(container.workoutId("flexoes")))
        container.database.trainingDao().insertSession(
            WorkoutSession(
                workoutId = pushups.id,
                date = date,
                startedAt = 0,
                finishedAt = 0,
                completedSteps = pushups.totalSteps,
                totalSteps = pushups.totalSteps,
                durationSeconds = 600,
                calories = pushups.calories,
            ).toEntity(),
        )
    }

    @Test
    fun startingTheAppDropsHistoryOlderThanThePreviousMonthAndKeepsItsReview() {
        sessionOn(LocalDate.of(2026, 9, 30))
        sessionOn(LocalDate.of(2026, 10, 1))
        sessionOn(LocalDate.of(2026, 10, 2))

        container.start()

        val training = container.trainingRepository
        val deadline = System.currentTimeMillis() + 5_000
        while (runBlocking { training.observeDay(LocalDate.of(2026, 9, 30)).first().sessions.isNotEmpty() }) {
            check(System.currentTimeMillis() < deadline) { "histórico antigo não foi apagado" }
            Thread.sleep(20)
        }
        val october = runBlocking {
            training.observeDays(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)).first()
        }
        val review = MonthlyReview.of(YearMonth.of(2026, 10), october, TestApp.TODAY)
        assertEquals(2, review.activeDays)
        assertEquals(2, review.longestStreak)
        assertTrue(runBlocking { training.profile() }.isIdentified)
    }
}
