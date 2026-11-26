package br.com.fitway.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.com.fitway.FitWayApplication
import br.com.fitway.MainActivity
import br.com.fitway.R
import br.com.fitway.data.TrainingRepository
import br.com.fitway.domain.model.UserProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalTime
import java.time.ZonedDateTime

fun nextReminderTime(now: ZonedDateTime, minutesOfDay: Int): ZonedDateTime {
    val time = LocalTime.of(minutesOfDay / 60, minutesOfDay % 60)
    val today = now.toLocalDate().atTime(time).atZone(now.zone)
    return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
}

fun Context.canPostNotifications(): Boolean {
    val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    return permitted && NotificationManagerCompat.from(this).areNotificationsEnabled()
}

class ReminderScheduler(private val context: Context, private val clock: Clock) {

    private val alarmManager: AlarmManager get() = context.getSystemService(AlarmManager::class.java)

    fun sync(profile: UserProfile) {
        if (profile.remindersEnabled) schedule(profile.reminderMinutes) else cancel()
    }

    private fun schedule(minutesOfDay: Int) {
        val trigger = nextReminderTime(ZonedDateTime.now(clock), minutesOfDay)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toInstant().toEpochMilli(), pendingIntent())
    }

    private fun cancel() = alarmManager.cancel(pendingIntent())

    private fun pendingIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    companion object {
        const val ACTION_REMIND = "br.com.fitway.action.WORKOUT_REMINDER"
        private const val REQUEST_CODE = 7
    }
}

class ReminderNotifier(private val context: Context, private val training: TrainingRepository) {

    suspend fun notifyToday(): Boolean {
        val profile = training.profile()
        if (!profile.remindersEnabled || !context.canPostNotifications()) return false
        val pending = training.observeDay(training.today()).first().scheduled.filterNot { it.isDone }
        if (pending.isEmpty()) return false

        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.reminder_channel_name))
                .setDescription(context.getString(R.string.reminder_channel_description))
                .build(),
        )
        val firstName = profile.account?.name?.substringBefore(' ')
        val title = firstName?.let { context.getString(R.string.reminder_title_named, it) }
            ?: context.getString(R.string.reminder_title)
        val text = context.getString(R.string.reminder_text, joinTitles(pending.map { it.workout.title }))
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(NOTIFICATION_ID, notification)
        }
        return true
    }

    private fun joinTitles(titles: List<String>): String {
        val and = context.getString(R.string.list_last_separator)
        return if (titles.size <= 1) titles.joinToString() else titles.dropLast(1).joinToString(", ") + and + titles.last()
    }

    companion object {
        const val CHANNEL_ID = "workout_reminders"
        const val NOTIFICATION_ID = 1001
    }
}

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val container = (context.applicationContext as FitWayApplication).container
        val pendingResult = goAsync()
        container.appScope.launch {
            try {
                if (intent.action == ReminderScheduler.ACTION_REMIND) container.reminderNotifier.notifyToday()
                container.reminderScheduler.sync(container.trainingRepository.profile())
            } finally {
                pendingResult.finish()
            }
        }
    }
}
