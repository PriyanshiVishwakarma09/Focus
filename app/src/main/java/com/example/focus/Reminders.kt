package com.example.focus

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

object Reminders {
    const val CHANNEL = "study_reminders"
    const val TYPE_STUDY = 1
    const val TYPE_STREAK = 2
    private const val STREAK_HOUR = 21   // streak saver fires at 9:00 PM

    private fun prefs(c: Context) = c.getSharedPreferences("reminders", Context.MODE_PRIVATE)

    fun studyEnabled(c: Context) = prefs(c).getBoolean("study_on", false)
    fun studyHour(c: Context) = prefs(c).getInt("study_h", 19)
    fun studyMinute(c: Context) = prefs(c).getInt("study_m", 0)
    fun streakEnabled(c: Context) = prefs(c).getBoolean("streak_on", false)

    fun setStudy(c: Context, on: Boolean, hour: Int = studyHour(c), minute: Int = studyMinute(c)) {
        prefs(c).edit().putBoolean("study_on", on).putInt("study_h", hour).putInt("study_m", minute).apply()
        if (on) schedule(c, TYPE_STUDY) else cancel(c, TYPE_STUDY)
    }

    fun setStreak(c: Context, on: Boolean) {
        prefs(c).edit().putBoolean("streak_on", on).apply()
        if (on) schedule(c, TYPE_STREAK) else cancel(c, TYPE_STREAK)
    }

    fun rescheduleAll(c: Context) {
        if (studyEnabled(c)) schedule(c, TYPE_STUDY)
        if (streakEnabled(c)) schedule(c, TYPE_STREAK)
    }

    fun createChannel(c: Context) {
        val ch = NotificationChannel(CHANNEL, "Study reminders", NotificationManager.IMPORTANCE_DEFAULT)
        ch.description = "Daily nudges to study and keep your streak"
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    private fun pending(c: Context, type: Int) = PendingIntent.getBroadcast(
        c, type, Intent(c, ReminderReceiver::class.java).putExtra("type", type),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    /** Schedules the next occurrence (today if still ahead, otherwise tomorrow). */
    fun schedule(c: Context, type: Int) {
        val hour = if (type == TYPE_STUDY) studyHour(c) else STREAK_HOUR
        val minute = if (type == TYPE_STUDY) studyMinute(c) else 0
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 1000) add(Calendar.DAY_OF_YEAR, 1)
        }
        // inexact-but-doze-friendly alarm: needs no special permission
        c.getSystemService(AlarmManager::class.java)
            .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending(c, type))
    }

    fun cancel(c: Context, type: Int) {
        c.getSystemService(AlarmManager::class.java).cancel(pending(c, type))
    }

    fun canNotify(c: Context) = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun notifyNow(c: Context, type: Int) {
        if (!canNotify(c)) return
        createChannel(c)
        val text = if (type == TYPE_STREAK) "Don't break your streak! Add today's update 🔥"
        else listOf(
            "Time to study! One small step today 🐻",
            "Your next level is waiting 🌟",
            "Tiny wins count – log today's progress ✏️"
        ).random()
        val open = PendingIntent.getActivity(
            c, 0, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Focus")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setColor(0xFF9A6038.toInt())
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(c).notify(1000 + type, n) } catch (e: SecurityException) { }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getIntExtra("type", Reminders.TYPE_STUDY)
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val on = if (type == Reminders.TYPE_STUDY) Reminders.studyEnabled(context) else Reminders.streakEnabled(context)
                if (on) {
                    Reminders.schedule(context, type)   // line up tomorrow's reminder
                    val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    val loggedToday = AppDatabase.get(context).dao().updatesSince(startOfDay) > 0
                    if (!loggedToday) Reminders.notifyNow(context, type)   // no nagging if you already studied
                }
            } finally {
                result.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.rescheduleAll(context)   // alarms are lost on reboot / app update
    }
}