package com.marutiinfosoft.halalfoodchecker.core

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
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.MainActivity
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.content.HealthTips
import java.time.LocalDate
import java.util.Calendar

/** Posts one health tip per day (around 10:00) while the user keeps the setting enabled. */
object TipNotifications {
    private const val CHANNEL = "health_tips"
    private const val REQUEST = 4101
    const val EXTRA_TIP_ID = "tip_id"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL, context.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = context.getString(R.string.notif_channel_desc)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun alarmIntent(context: Context) = PendingIntent.getBroadcast(
        context, REQUEST, Intent(context, TipReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Schedules or cancels the daily alarm to match the setting. */
    fun sync(context: Context, enabled: Boolean) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = alarmIntent(context)
        alarm.cancel(pending)
        if (!enabled) return
        val first = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        // Inexact repeating alarms need no special permission and are battery friendly.
        alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, first.timeInMillis, AlarmManager.INTERVAL_DAY, pending)
    }

    fun postTipOfTheDay(base: Context) {
        if (!canPost(base)) return
        // Receivers run with the device language; use the language chosen in the app.
        val language = (base.applicationContext as HalalApp).prefs.language
        val context = LocaleHelper.wrap(base, language)
        com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.setLanguage(LocaleHelper.current(language))
        createChannel(context)
        val tips = HealthTips.all()
        if (tips.isEmpty()) return
        val tip = tips[(LocalDate.now().toEpochDay() % tips.size).toInt()]
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_TIP_ID, tip.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${tip.emoji} ${tip.title}")
            .setContentText(tip.body.substringBefore("\n"))
            .setStyle(NotificationCompat.BigTextStyle().bigText(tip.body.substringBefore("\n\n")))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(REQUEST, notification)
        } catch (e: SecurityException) {
            // Permission was revoked between the check and the call; nothing to do.
        }
    }
}

class TipReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as HalalApp
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED ->
                TipNotifications.sync(context, app.prefs.tipNotifications.value)
            else -> if (app.prefs.tipNotifications.value) TipNotifications.postTipOfTheDay(context)
        }
    }
}
