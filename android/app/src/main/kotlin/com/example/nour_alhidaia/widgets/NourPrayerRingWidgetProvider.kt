package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Build
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin
import kotlin.math.min

/** ودجت مربع صغير (2×2): حلقة تقدم نحو الصلاة القادمة + عدّ تنازلي حي. */
class NourPrayerRingWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val now = System.currentTimeMillis()
            val snapshot = NourTimeEngine.snapshot(prefs, now)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_prayer_ring)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 160, 160)

            NourWidgetThemeRenderer.applyArtBackground(
                context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
            )

            val use24h = when (prefs.getSafeString(NourWidgetKeys.TIME_FORMAT, "24h")) {
                "24h" -> true
                "12h" -> false
                else -> DateFormat.is24HourFormat(context)
            }
            val next = snapshot.nextPrayer
            val live = snapshot.hasSchedule && next != null

            val ringSize = (min(widthDp, heightDp) - 20).coerceIn(90, 220)
            val progress = if (live) snapshot.progressToNext else 0.0f
            views.setImageViewBitmap(R.id.iv_ring, NourWidgetArt.renderRing(context, ringSize, progress, palette, beads = 0))

            val name: String
            val time: String
            if (live && next != null) {
                name = next.key.nameAr
                time = NourTimeEngine.formatClock(next.millis, use24h, palette.digitsEastern)
            } else {
                name = prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_NAME, "العصر")
                time = prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_TIME, "03:18 م")
            }

            views.setTextColor(R.id.tv_ring_prayer_name, palette.primaryTextColor)
            views.setTextColor(R.id.chr_ring_countdown, palette.accentColor)
            views.setTextColor(R.id.tv_ring_static_remaining, palette.accentColor)
            views.setTextColor(R.id.tv_ring_time, palette.secondaryTextColor)
            views.setTextViewText(R.id.tv_ring_prayer_name, name)
            views.setTextViewText(R.id.tv_ring_time, time)

            if (live && next != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                views.setViewVisibility(R.id.chr_ring_countdown, View.VISIBLE)
                views.setViewVisibility(R.id.tv_ring_static_remaining, View.GONE)
                views.setChronometerCountDown(R.id.chr_ring_countdown, true)
                views.setChronometer(R.id.chr_ring_countdown, NourTimeEngine.chronometerBase(next.millis, now), null, true)
            } else {
                views.setViewVisibility(R.id.chr_ring_countdown, View.GONE)
                views.setViewVisibility(R.id.tv_ring_static_remaining, View.VISIBLE)
                views.setTextViewText(
                    R.id.tv_ring_static_remaining,
                    if (live && next != null) NourTimeEngine.remainingText(next.millis, now, palette.digitsEastern)
                    else prefs.getSafeString(NourWidgetKeys.NEXT_PRAYER_REMAINING, "متبقي 01:24")
                )
            }

            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_PRAYERS, 601)
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
