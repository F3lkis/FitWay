package br.com.fitway.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Intent
import android.os.Looper
import androidx.core.app.NotificationCompat
import br.com.fitway.AppContainer
import br.com.fitway.TestApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.ZoneOffset
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RemindersTest {

    private val app = RuntimeEnvironment.getApplication()
    private lateinit var container: AppContainer

    private val notifications get() = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications
    private val alarms get() = shadowOf(app.getSystemService(AlarmManager::class.java))

    @Before
    fun setUp() {
        container = TestApp.install()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @After
    fun tearDown() = container.database.close()

    @Test
    fun nextReminderIsTodayBeforeTheTimeAndTomorrowAfterIt() {
        val morning = ZonedDateTime.of(2026, 11, 24, 6, 30, 0, 0, ZoneOffset.UTC)
        assertEquals(morning.withHour(7).withMinute(0), nextReminderTime(morning, 7 * 60))
        val atTime = morning.withHour(7).withMinute(0)
        assertEquals(atTime.plusDays(1), nextReminderTime(atTime, 7 * 60))
        assertEquals(morning.plusDays(1).withHour(6).withMinute(0), nextReminderTime(morning, 6 * 60))
    }

    @Test
    fun notificationListsTodaysPendingWorkoutsWithTheUsersFirstName() = runBlocking {
        assertTrue(container.reminderNotifier.notifyToday())

        val notification = notifications.single()
        assertEquals("Hora de treinar, João!", notification.extras.getString(NotificationCompat.EXTRA_TITLE))
        assertEquals("Hoje: Flexões, Agachamento e Prancha", notification.extras.getString(NotificationCompat.EXTRA_TEXT))
    }

    @Test
    fun notificationUsesTheNameTypedAtLoginWhenThereIsNoGoogleAccount() = runBlocking {
        container.trainingRepository.signInWithName("Ana Lima")
        assertTrue(container.reminderNotifier.notifyToday())
        assertEquals("Hora de treinar, Ana!", notifications.single().extras.getString(NotificationCompat.EXTRA_TITLE))
    }

    @Test
    fun noNotificationWhenRemindersAreOffOrEverythingIsDone() = runBlocking {
        container.trainingRepository.setReminder(enabled = false, minutesOfDay = 7 * 60)
        assertFalse(container.reminderNotifier.notifyToday())

        container.trainingRepository.setReminder(enabled = true, minutesOfDay = 7 * 60)
        val training = container.trainingRepository
        for (scheduled in training.observeDay(TestApp.TODAY).first().scheduled) {
            val total = scheduled.workout.totalSteps
            training.recordSession(scheduled.workout, total, total, total, 60, 0)
        }
        assertFalse(container.reminderNotifier.notifyToday())
        assertTrue(notifications.isEmpty())
    }

    @Test
    fun noNotificationWithoutPermission() = runBlocking {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(container.reminderNotifier.notifyToday())
    }

    @Test
    fun schedulerSetsTheAlarmForTheNextReminderAndCancelsWhenDisabled() = runBlocking {
        container.reminderScheduler.sync(container.trainingRepository.profile())
        val expected = ZonedDateTime.of(2026, 11, 25, 7, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()
        assertEquals(expected, alarms.peekNextScheduledAlarm()?.triggerAtMs)

        container.trainingRepository.setReminder(enabled = true, minutesOfDay = 20 * 60 + 30)
        container.reminderScheduler.sync(container.trainingRepository.profile())
        val evening = ZonedDateTime.of(2026, 11, 24, 20, 30, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()
        assertEquals(evening, alarms.peekNextScheduledAlarm()?.triggerAtMs)
        assertEquals(1, alarms.scheduledAlarms.size)

        container.trainingRepository.setReminder(enabled = false, minutesOfDay = 20 * 60 + 30)
        container.reminderScheduler.sync(container.trainingRepository.profile())
        assertNull(alarms.peekNextScheduledAlarm())
    }

    @Test
    fun receiverShowsTheReminderAndSchedulesTheNextOne() {
        app.sendBroadcast(Intent(app, ReminderReceiver::class.java).setAction(ReminderScheduler.ACTION_REMIND))
        val deadline = System.currentTimeMillis() + 5_000
        while (notifications.isEmpty() || alarms.peekNextScheduledAlarm() == null) {
            shadowOf(Looper.getMainLooper()).idle()
            check(System.currentTimeMillis() < deadline) { "lembrete não disparou" }
            Thread.sleep(10)
        }
        assertEquals("Hoje: Flexões, Agachamento e Prancha", notifications.single().extras.getString(NotificationCompat.EXTRA_TEXT))
    }
}
