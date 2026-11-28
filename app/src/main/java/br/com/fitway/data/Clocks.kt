package br.com.fitway.data

import br.com.fitway.domain.model.PartOfDay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object CurrentZoneClock : Clock() {
    override fun getZone(): ZoneId = ZoneId.systemDefault()

    override fun withZone(zone: ZoneId?): Clock = system(zone ?: getZone())

    override fun instant(): Instant = Instant.now()
}

fun Clock.todayFlow(): Flow<LocalDate> = flow {
    while (true) {
        val now = ZonedDateTime.now(this@todayFlow)
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
        delay(Duration.between(now, nextMidnight).toMillis().coerceAtLeast(0) + 1)
    }
}.distinctUntilChanged()

fun Clock.partOfDayFlow(): Flow<PartOfDay> = flow {
    while (true) {
        val now = ZonedDateTime.now(this@partOfDayFlow)
        emit(PartOfDay.of(now.toLocalTime()))
        delay(Duration.between(now, nextPartOfDayStart(now)).toMillis().coerceAtLeast(0) + 1)
    }
}.distinctUntilChanged()

fun nextPartOfDayStart(now: ZonedDateTime): ZonedDateTime {
    val today = now.toLocalDate()
    return PartOfDay.starts.map { today.atTime(it).atZone(now.zone) }.firstOrNull { it.isAfter(now) }
        ?: today.plusDays(1).atTime(PartOfDay.starts.first()).atZone(now.zone)
}
