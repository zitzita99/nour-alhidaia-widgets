package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.util.Log

/**
 * قاعدة مشتركة لكل الودجيتات:
 *  - تعيد الرسم عند تغيير الحجم (الخلفية تُرسم بحجم الودجت الحقيقي).
 *  - تعيد جدولة التحديث الذاتي عند الإضافة/الحذف/التحديث.
 *  - أي خطأ في الرسم لا يُسقط التطبيق (نسجّله فقط).
 */
abstract class NourBaseWidgetProvider : AppWidgetProvider() {

    protected abstract fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) safeRender(context, appWidgetManager, id)
        NourWidgetScheduler.scheduleNext(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        safeRender(context, appWidgetManager, appWidgetId)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        NourWidgetScheduler.scheduleNext(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        NourWidgetScheduler.scheduleNext(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        NourWidgetScheduler.scheduleNext(context)
    }

    private fun safeRender(context: Context, manager: AppWidgetManager, id: Int) {
        try {
            render(context, manager, id)
        } catch (t: Throwable) {
            Log.e("NourWidget", "render failed for ${javaClass.simpleName}", t)
        }
    }
}

/** سجل بكل الودجيتات ليتمكن المجدول من تحديثها كلها دفعة واحدة. */
object NourWidgetRegistry {

    class Entry(
        val providerClass: Class<*>,
        val update: (Context, AppWidgetManager, Int) -> Unit
    )

    val entries: List<Entry> = listOf(
        Entry(NourDailyAyahDhikrWidgetProvider::class.java) { c, m, i -> NourDailyAyahDhikrWidgetProvider.updateWidget(c, m, i) },
        Entry(NourTallGlassClockWidgetProvider::class.java) { c, m, i -> NourTallGlassClockWidgetProvider.updateWidget(c, m, i) },
        Entry(NourPrayerTimesWidgetProvider::class.java) { c, m, i -> NourPrayerTimesWidgetProvider.updateWidget(c, m, i) },
        Entry(NourPrayerRingWidgetProvider::class.java) { c, m, i -> NourPrayerRingWidgetProvider.updateWidget(c, m, i) },
        Entry(NourQuranResumeWidgetProvider::class.java) { c, m, i -> NourQuranResumeWidgetProvider.updateWidget(c, m, i) },
        Entry(NourTasbihQuickWidgetProvider::class.java) { c, m, i -> NourTasbihQuickWidgetProvider.updateWidget(c, m, i) }
    )

    fun idsOf(context: Context, cls: Class<*>): IntArray {
        return AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, cls))
    }

    fun hasInstances(context: Context, cls: Class<*>): Boolean = idsOf(context, cls).isNotEmpty()

    fun hasAnyInstances(context: Context): Boolean = entries.any { hasInstances(context, it.providerClass) }

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (entry in entries) {
            for (id in manager.getAppWidgetIds(ComponentName(context, entry.providerClass))) {
                try {
                    entry.update(context, manager, id)
                } catch (t: Throwable) {
                    Log.e("NourWidget", "update failed for ${entry.providerClass.simpleName}", t)
                }
            }
        }
    }
}
