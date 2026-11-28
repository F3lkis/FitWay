package br.com.fitway.data

import br.com.fitway.domain.model.PartOfDay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class TodayFlowTest {

    @Test
    fun emitsTheNewDateRightAfterMidnight() = runTest {
        val start = ZonedDateTime.of(2026, 11, 24, 23, 59, 0, 0, ZoneOffset.UTC).toInstant()
        val clock = object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC
            override fun withZone(zone: ZoneId?): Clock = this
            override fun instant(): Instant = start.plusMillis(testScheduler.currentTime)
        }

        val dates = clock.todayFlow().take(2).toList()

        assertEquals(listOf(LocalDate.of(2026, 11, 24), LocalDate.of(2026, 11, 25)), dates)
        assertEquals(60_001L, testScheduler.currentTime)
    }

    @Test
    fun greetingChangesAtNoonSixPmAndFiveAm() = runTest {
        val start = ZonedDateTime.of(2026, 11, 24, 11, 59, 0, 0, ZoneOffset.UTC).toInstant()
        val clock = object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC
            override fun withZone(zone: ZoneId?): Clock = this
            override fun instant(): Instant = start.plusMillis(testScheduler.currentTime)
        }

        val parts = clock.partOfDayFlow().take(4).toList()

        assertEquals(listOf(PartOfDay.MORNING, PartOfDay.AFTERNOON, PartOfDay.EVENING, PartOfDay.MORNING), parts)
        assertEquals(Duration.ofHours(17).plusMinutes(1).toMillis() + 1, testScheduler.currentTime)
    }
}
