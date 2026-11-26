package br.com.fitway.ui.challenge

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun copyAsParcelWould(value: Any?): Any? = when (value) {
    is MutableIntState -> mutableIntStateOf(value.intValue)
    is MutableState<*> -> mutableStateOf(value.value)
    else -> value
}

@RunWith(RobolectricTestRunner::class)
class ChallengeTimerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun recreatingTheScreenDoesNotRecordTheSameSecondsTwice() {
        val runs = mutableListOf<Int>()
        var registry by mutableStateOf(SaveableStateRegistry(null) { true })
        var shown by mutableStateOf(true)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            if (shown) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    FitWayTheme {
                        ChallengeRoute(
                            state = PreviewData.challenge,
                            onBack = {},
                            onRecordRun = { _, runSeconds -> runs += runSeconds },
                            onPlayExercise = {},
                        )
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithText("Começar desafio").performClick()
        composeRule.mainClock.advanceTimeBy(3_100)

        val saved = registry.performSave().mapValues { (_, values) -> values.map(::copyAsParcelWould) }
        shown = false
        Snapshot.sendApplyNotifications()
        composeRule.mainClock.advanceTimeBy(100)
        registry = SaveableStateRegistry(saved) { true }
        shown = true
        Snapshot.sendApplyNotifications()
        composeRule.mainClock.advanceTimeBy(2_100)
        composeRule.onNodeWithText("Pausar desafio").performClick()
        composeRule.mainClock.advanceTimeBy(100)

        assertEquals(5, runs.sum())
    }

    @Test
    fun leavingTheScreenWhileRunningRecordsTheSeconds() {
        val runs = mutableListOf<Int>()
        var shown by mutableStateOf(true)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            if (shown) {
                FitWayTheme {
                    ChallengeRoute(
                        state = PreviewData.challenge,
                        onBack = {},
                        onRecordRun = { _, runSeconds -> runs += runSeconds },
                        onPlayExercise = {},
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithText("Começar desafio").performClick()
        composeRule.mainClock.advanceTimeBy(3_100)
        shown = false
        Snapshot.sendApplyNotifications()
        composeRule.mainClock.advanceTimeBy(100)
        assertEquals(listOf(3), runs)
    }
}
