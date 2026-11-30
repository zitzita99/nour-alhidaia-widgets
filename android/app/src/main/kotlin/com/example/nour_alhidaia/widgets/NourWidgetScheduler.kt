package com.example.nour_alhidaia.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import es.antonborri.home_widget.HomeWidgetPlugin

/**
 * التحديث الذاتي: يوقظ الودجيتات بنفسها (بدون فتح التطبيق) في هذه اللحظات:
 *  1) لحظة كل صلاة/شروق بالضبط (لتبديل «الصلاة القادمة» والسماء الحية).
 *  2) منتصف الليل (تغيير اليوم والتاريخ الهجري والآية).
 *  3) كل دقيقة إن كانت الساعة الطولية موجودة، وكل 10 دقائق لحلقات التقدم.
 * العدّ التنازلي نفسه يعمل بـ Chronometer أصلي فلا يحتاج أي تحديث.
 */
object NourWidgetScheduler {

    const val ACTION_REFRESH = "com.example.nour_alhidaia.ACTION_WIDGETS_REFRESH"
    private const val REQUEST_CODE = 7001
    private const val MINUTE_MS = 60_000L

    fun scheduleNext(context: Context) {
        val appContext = context.applicationContext
        val am = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = pendingIntent(appContext)

        if (!NourWidgetRegistry.hasAnyInstances(appContext)) {
            am.cancel(pending)
            return
        }

        val prefs = HomeWidgetPlugin.getData(appContext)
        val now = System.currentTimeMillis()

        var trigger = NourTimeEngine.nextMidnight(now) + 4_000L
        var isBoundary = true

        NourTimeEngine.nextBoundary(prefs, now)?.let { boundary ->
            val t = boundary + 1_200L
            if (t < trigger) trigger = t
        }

        val clockStretched = prefs.getSafeString(NourWidgetKeys.CLOCK_STYLE, "liquid_stretched") == "liquid_stretched"
        if (clockStretched && NourWidgetRegistry.hasInstances(appContext, NourTallGlassClockWidgetProvider::class.java)) {
            val nextMinute = (now / MINUTE_MS + 1L) * MINUTE_MS + 300L
            if (nextMinute < trigger) {
                trigger = nextMinute
                isBoundary = false
            }
        }

        val hasProgress = NourWidgetRegistry.hasInstances(appContext, NourPrayerTimesWidgetProvider::class.java) ||
            NourWidgetRegistry.hasInstances(appContext, NourPrayerRingWidgetProvider::class.java)
        if (hasProgress) {
            val t = now + 10L * MINUTE_MS
            if (t < trigger) {
                trigger = t
                isBoundary = false
            }
        }

        setAlarm(am, trigger, pending, exactPreferred = isBoundary)
    }

    private fun setAlarm(am: AlarmManager, triggerAt: Long, pending: PendingIntent, exactPreferred: Boolean) {
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            when {
                exactPreferred && canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ->
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pending)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ->
                    am.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pending)
                else -> am.set(AlarmManager.RTC, triggerAt, pending)
            }
        } catch (se: SecurityException) {
            // لا صلاحية للمنبّه الدقيق: نرجع للمنبّه غير الدقيق
            Log.w("NourWidget", "exact alarm denied, falling back", se)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pending)
            } else {
                am.set(AlarmManager.RTC, triggerAt, pending)
            }
        }
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, NourWidgetTickReceiver::class.java).apply { action = ACTION_REFRESH }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/**
 * يستقبل: منبّه التحديث، إعادة تشغيل الجهاز، تحديث التطبيق، تغيير الوقت/المنطقة الزمنية/التاريخ.
 */
class NourWidgetTickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            NourWidgetRegistry.updateAll(context)
        } catch (t: Throwable) {
            Log.e("NourWidget", "tick update failed", t)
        } finally {
            NourWidgetScheduler.scheduleNext(context)
        }
    }
}
