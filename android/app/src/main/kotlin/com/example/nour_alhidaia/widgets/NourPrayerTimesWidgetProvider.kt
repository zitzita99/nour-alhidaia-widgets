package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Build
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin

/**
 * مواقيت الصلاة: العدّ التنازلي بـ Chronometer أصلي (يتحرك كل ثانية دون أي تحديث)،
 * والمواقيت تتبدل وحدها عند كل صلاة اعتمادًا على جدول JSON الذي يرسله التطبيق.
 */
class NourPrayerTimesWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val now = System.currentTimeMillis()
            val snapshot = NourTimeEngine.snapshot(prefs, now)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_prayer_times)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 360, 210)

            NourWidgetThemeRenderer.applyArtBackground(
                context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
            )

            val use24h = when (prefs.getSafeString(NourWidgetKeys.TIME_FORMAT, "24h")) {
                "24h" -> true
                "12h" -> false
                else -> DateFormat.is24HourFormat(context)
            }
            val eastern = palette.digitsEastern
            val next = snapshot.nextPrayer
            val live = snapshot.hasSchedule && next != null

            val location = prefs.getSafeString(NourWidgetKeys.PRAYER_LOCATION, "مكة المكرمة")
            val nextName: String
            val nextTime: String
            if (live && next != null) {
                nextName = next.key.nameAr
                nextTime = NourTimeEngine.formatClock(next.millis, use24h, eastern)
            } else {
                nextName = prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_NAME, "العصر")
                nextTime = prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_TIME, "03:18 م")
            }

            fun timeFor(key: NourEventKey, prefKey: String, fallback: String): String {
                val ms = snapshot.todayPrayers[key]
                return if (live && ms != null) NourTimeEngine.formatClock(ms, use24h, eastern)
                else prefs.getSafeString(prefKey, fallback)
            }

            val fajr = timeFor(NourEventKey.FAJR, NourWidgetKeys.PRAYER_FAJR, "05:12")
            val dhuhr = timeFor(NourEventKey.DHUHR, NourWidgetKeys.PRAYER_DHUHR, "12:14")
            val asr = timeFor(NourEventKey.ASR, NourWidgetKeys.PRAYER_ASR, "15:18")
            val maghrib = timeFor(NourEventKey.MAGHRIB, NourWidgetKeys.PRAYER_MAGHRIB, "17:39")
            val isha = timeFor(NourEventKey.ISHA, NourWidgetKeys.PRAYER_ISHA, "19:09")
            val showQuickButtons = prefs.getSafeBool(NourWidgetKeys.SHOW_QUICK_BUTTONS, true)

            views.setTextColor(R.id.tv_next_prayer_title, palette.primaryTextColor)
            views.setTextColor(R.id.tv_next_prayer_remaining, palette.accentColor)
            views.setTextColor(R.id.chr_next_prayer, palette.accentColor)
            views.setTextColor(R.id.tv_remaining_label, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_prayer_location, palette.secondaryTextColor)

            views.setTextViewText(R.id.tv_next_prayer_title, "الصلاة القادمة: $nextName ($nextTime)")
            views.setTextViewText(R.id.tv_prayer_location, location)

            // العدّ التنازلي الحي
            if (live && next != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                views.setViewVisibility(R.id.chr_next_prayer, View.VISIBLE)
                views.setViewVisibility(R.id.tv_remaining_label, View.VISIBLE)
                views.setViewVisibility(R.id.tv_next_prayer_remaining, View.GONE)
                views.setChronometerCountDown(R.id.chr_next_prayer, true)
                views.setChronometer(R.id.chr_next_prayer, NourTimeEngine.chronometerBase(next.millis, now), null, true)
            } else {
                views.setViewVisibility(R.id.chr_next_prayer, View.GONE)
                views.setViewVisibility(R.id.tv_remaining_label, View.GONE)
                views.setViewVisibility(R.id.tv_next_prayer_remaining, View.VISIBLE)
                val staticRemaining = if (live && next != null) {
                    NourTimeEngine.remainingText(next.millis, now, eastern)
                } else {
                    prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_REMAINING, "متبقي 01:24")
                }
                views.setTextViewText(R.id.tv_next_prayer_remaining, staticRemaining)
            }

            // شريط التقدم بين الصلاة السابقة والقادمة
            views.setProgressBar(R.id.progress_prayer, 1000, (snapshot.progressToNext * 1000f).toInt(), false)
            views.setViewVisibility(R.id.progress_prayer, if (live) View.VISIBLE else View.GONE)

            views.setTextViewText(R.id.tv_time_fajr, fajr)
            views.setTextViewText(R.id.tv_time_dhuhr, dhuhr)
            views.setTextViewText(R.id.tv_time_asr, asr)
            views.setTextViewText(R.id.tv_time_maghrib, maghrib)
            views.setTextViewText(R.id.tv_time_isha, isha)

            val prayerPairs = listOf(
                Triple("الفجر", R.id.tv_label_fajr, R.id.tv_time_fajr),
                Triple("الظهر", R.id.tv_label_dhuhr, R.id.tv_time_dhuhr),
                Triple("العصر", R.id.tv_label_asr, R.id.tv_time_asr),
                Triple("المغرب", R.id.tv_label_maghrib, R.id.tv_time_maghrib),
                Triple("العشاء", R.id.tv_label_isha, R.id.tv_time_isha)
            )
            for ((name, labelId, timeId) in prayerPairs) {
                val isNext = name == nextName
                views.setTextColor(labelId, if (isNext) palette.accentColor else palette.secondaryTextColor)
                views.setTextColor(timeId, if (isNext) palette.accentColor else palette.primaryTextColor)
            }

            views.setTextColor(R.id.btn_open_prayers, palette.primaryTextColor)
            views.setTextColor(R.id.btn_open_qibla, palette.primaryTextColor)
            views.setViewVisibility(R.id.prayer_actions_row, if (showQuickButtons) View.VISIBLE else View.GONE)

            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_PRAYERS, 301)
            )
            views.setOnClickPendingIntent(
                R.id.btn_open_prayers,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_PRAYERS, 302)
            )
            views.setOnClickPendingIntent(
                R.id.btn_open_qibla,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_QIBLA, 303)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
