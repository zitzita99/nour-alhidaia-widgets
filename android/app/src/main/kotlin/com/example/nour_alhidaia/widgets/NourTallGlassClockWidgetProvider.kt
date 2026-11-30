package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin
import java.util.Calendar
import java.util.Locale

/**
 * الساعة الطولية الزجاجية. التحديث كل دقيقة يتولاه NourWidgetScheduler (لا منبّه خاص هنا).
 * في نمط «بطاقة زجاجية» تعمل TextClock الأصلية بدقة كاملة بدون أي منبّه.
 */
class NourTallGlassClockWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val now = System.currentTimeMillis()
            val snapshot = NourTimeEngine.snapshot(prefs, now)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_tall_glass_clock)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 150, 240)

            val clockStyle = prefs.getSafeString(NourWidgetKeys.CLOCK_STYLE, "liquid_stretched")
            val glassLevel = prefs.getSafeDouble(NourWidgetKeys.CLOCK_GLASS_LEVEL, 0.24).toFloat()
            val stretchFactor = prefs.getSafeDouble(NourWidgetKeys.CLOCK_STRETCH, 1.9).toFloat()
            val weightPreset = prefs.getSafeInt(NourWidgetKeys.CLOCK_WEIGHT, 2)
            val cardless = prefs.getSafeBool(NourWidgetKeys.CLOCK_CARDLESS, true)

            if (clockStyle == "liquid_stretched" && cardless) {
                views.setViewVisibility(R.id.widget_glass_bg, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_glass_bg, View.VISIBLE)
                NourWidgetThemeRenderer.applyArtBackground(
                    context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
                )
            }

            val timeFormat = prefs.getSafeString(NourWidgetKeys.TIME_FORMAT, "12h")
            val use24h = when (timeFormat) {
                "24h" -> true
                "12h" -> false
                else -> DateFormat.is24HourFormat(context)
            }
            val dates = NourTimeEngine.dateStrings(prefs, snapshot)
            val auto = prefs.getSafeBool(NourWidgetKeys.AUTO_CONTENT, true)
            val dayName = if (auto) dates.dayName else prefs.getSafeString(NourWidgetKeys.DAY_NAME, dates.dayName)
            val gregorianDate = if (auto) dates.gregorian else prefs.getSafeString(NourWidgetKeys.GREGORIAN_DATE, dates.gregorian)
            val hijriDate = if (auto) dates.hijri else prefs.getSafeString(NourWidgetKeys.HIJRI_DATE, dates.hijri)

            val next = snapshot.nextPrayer
            val nextSummary = if (snapshot.hasSchedule && next != null) {
                "${next.key.nameAr} · ${NourTimeEngine.formatClock(next.millis, use24h, palette.digitsEastern)}"
            } else {
                "${prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_NAME, "العصر")} · " +
                    prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_TIME, "03:18 م")
            }

            val showClockDate = prefs.getSafeBool(NourWidgetKeys.SHOW_CLOCK_DATE, true)
            val showClockHijri = prefs.getSafeBool(NourWidgetKeys.SHOW_CLOCK_HIJRI, true)
            val showClockNextPrayer = prefs.getSafeBool(NourWidgetKeys.SHOW_CLOCK_NEXT_PRAYER, true)

            if (clockStyle == "liquid_stretched") {
                val cal = Calendar.getInstance().apply { timeInMillis = now }
                val h24 = cal.get(Calendar.HOUR_OF_DAY)
                val minute = cal.get(Calendar.MINUTE)
                val hour = if (use24h) h24 else (if (h24 % 12 == 0) 12 else h24 % 12)
                val raw = String.format(Locale.US, "%02d:%02d", hour, minute)
                val timeText = NourTimeEngine.localizeDigits(raw, palette.digitsEastern)

                val bitmap = NourWidgetThemeRenderer.renderTallGlassClockBitmap(
                    context = context,
                    timeText = timeText,
                    palette = palette,
                    glassLevel = glassLevel,
                    stretchFactor = stretchFactor,
                    weightPreset = weightPreset,
                    areaWidthDp = (widthDp - 24).coerceAtLeast(100),
                    areaHeightDp = (heightDp - 120).coerceAtLeast(110)
                )
                views.setImageViewBitmap(R.id.iv_tall_glass_clock, bitmap)
                views.setViewVisibility(R.id.iv_tall_glass_clock, View.VISIBLE)
                views.setViewVisibility(R.id.native_clock_container, View.GONE)
            } else {
                views.setViewVisibility(R.id.iv_tall_glass_clock, View.GONE)
                views.setViewVisibility(R.id.native_clock_container, View.VISIBLE)
                when (timeFormat) {
                    "24h" -> {
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat12Hour", "HH:mm")
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat24Hour", "HH:mm")
                        views.setViewVisibility(R.id.clock_period, View.GONE)
                    }
                    "12h" -> {
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat12Hour", "hh:mm")
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat24Hour", "hh:mm")
                        views.setCharSequence(R.id.clock_period, "setFormat12Hour", "a")
                        views.setCharSequence(R.id.clock_period, "setFormat24Hour", "a")
                        views.setViewVisibility(R.id.clock_period, View.VISIBLE)
                    }
                    else -> {
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat12Hour", "hh:mm")
                        views.setCharSequence(R.id.clock_hours_minutes, "setFormat24Hour", "HH:mm")
                        views.setViewVisibility(R.id.clock_period, View.GONE)
                    }
                }
            }

            views.setTextColor(R.id.tv_brand_label, palette.accentColor)
            views.setTextColor(R.id.clock_hours_minutes, palette.primaryTextColor)
            views.setTextColor(R.id.clock_period, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_day_name, palette.primaryTextColor)
            views.setTextColor(R.id.tv_gregorian_date, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_hijri_date, palette.accentColor)
            views.setTextColor(R.id.tv_next_prayer_summary, palette.primaryTextColor)

            views.setTextViewText(R.id.tv_day_name, "$dayName · $gregorianDate")
            views.setTextViewText(R.id.tv_gregorian_date, gregorianDate)
            views.setTextViewText(R.id.tv_hijri_date, hijriDate)
            views.setTextViewText(R.id.tv_next_prayer_summary, nextSummary)

            views.setViewVisibility(R.id.date_group, if (showClockDate) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.tv_hijri_date, if (showClockHijri) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.tv_next_prayer_summary, if (showClockNextPrayer) View.VISIBLE else View.GONE)

            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_HOME, 201)
            )
            views.setOnClickPendingIntent(
                R.id.tv_next_prayer_summary,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_PRAYERS, 202)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
