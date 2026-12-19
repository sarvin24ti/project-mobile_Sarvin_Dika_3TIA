package com.example.sarvin_tia

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.sarvin_tia.data.api.Auth
import com.example.sarvin_tia.data.api.Profile
import java.time.LocalTime
import java.time.ZonedDateTime

fun nextReminder(now: ZonedDateTime, time: LocalTime): ZonedDateTime {
    val today = now.toLocalDate().atTime(time).atZone(now.zone)
    return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
}

object DailyReminder {
    private const val CHANNEL = "latihan_harian"
    const val ACTION = "com.example.sarvin_tia.DAILY_WORKOUT"
    const val OPEN = "com.example.sarvin_tia.OPEN_TRAINING"
    private const val ID = 471
    private const val KEY = "daily_at"
    private const val NEXT = "daily_epoch"

    private fun pending(c:Context, epoch:Long) = PendingIntent.getBroadcast(
        c, ID, Intent(c, ReminderReceiver::class.java).setAction(ACTION).putExtra(NEXT,epoch),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun allowed(c:Context):Boolean {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL,"Pengingat latihan",NotificationManager.IMPORTANCE_HIGH))
        return nm.areNotificationsEnabled() && nm.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun exact(c:Context) = Build.VERSION.SDK_INT < 31 || c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun cancel(c:Context) {
        c.getSystemService(AlarmManager::class.java).cancel(pending(c,0))
        c.getSystemService(NotificationManager::class.java).cancel(ID)
        Auth.prefs.edit().remove(KEY).remove(NEXT).apply()
    }

    fun apply(c:Context, uid:String?, p:Profile?) {
        if (uid == null || uid != Auth.prefs.getString("uid",null)) return
        if (p?.pengingat != true) { cancel(c); return }
        Auth.prefs.edit().putString(KEY,p.jam_pengingat.take(5)).putInt("daily_minutes",p.menit).apply()
        schedule(c)
    }

    fun schedule(c:Context) {
        if (!Auth.prefs.getBoolean("isLogin",false)) return
        val time = Auth.prefs.getString(KEY,null) ?: return
        val epoch = nextReminder(ZonedDateTime.now(),LocalTime.parse(time)).toInstant().toEpochMilli()
        Auth.prefs.edit().putLong(NEXT,epoch).apply()
        val op = pending(c,epoch)
        val alarm = c.getSystemService(AlarmManager::class.java)
        if (exact(c)) {
            try {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,epoch,op)
                return
            } catch (_:SecurityException) { /* Access may have changed. */ }
        }
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,epoch,op)
    }

    fun deliver(c:Context, intent:Intent) {
        val prefs = Auth.prefs
        if (!prefs.getBoolean("isLogin",false) || !prefs.contains(KEY) ||
            intent.getLongExtra(NEXT,-1) != prefs.getLong(NEXT,0)) return
        schedule(c)
        if (!allowed(c)) return
        val minutes = prefs.getInt("daily_minutes",15)
        val open = PendingIntent.getActivity(c,ID,Intent(c,MainActivity::class.java)
            .setAction(OPEN).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(c,CHANNEL)
            .setSmallIcon(R.drawable.ic_flame)
            .setColor(c.getColor(R.color.primary_blue))
            .setContentTitle("Saatnya latihan!")
            .setContentText("Target hari ini $minutes menit. Ketuk untuk memilih gerakan.")
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open).setAutoCancel(true).build()
        try { c.getSystemService(NotificationManager::class.java).notify(ID,notification) }
        catch (_:SecurityException) { /* User revoked notification permission. */ }
    }
}

class ReminderReceiver: BroadcastReceiver() {
    override fun onReceive(context:Context, intent:Intent) {
        if (intent.action == DailyReminder.ACTION) DailyReminder.deliver(context,intent)
        else DailyReminder.schedule(context)
    }
}
