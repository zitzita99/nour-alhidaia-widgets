package com.example.nour_alhidaia.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin

class NourTasbihQuickWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TASBIH_INCREMENT -> {
                val prefs = HomeWidgetPlugin.getData(context)
                val current = prefs.getSafeInt(NourWidgetKeys.TASBIH_COUNT, 0)
                val target = prefs.getSafeInt(NourWidgetKeys.TASBIH_TARGET, 100).coerceAtLeast(1)
                val next = if (current >= target) 1 else current + 1
                prefs.edit().putInt(NourWidgetKeys.TASBIH_COUNT, next).apply()
                refreshAllWidgets(context)
            }
            ACTION_TASBIH_RESET -> {
                val prefs = HomeWidgetPlugin.getData(context)
                prefs.edit().putInt(NourWidgetKeys.TASBIH_COUNT, 0).apply()
                refreshAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_TASBIH_INCREMENT = "com.example.nour_alhidaia.ACTION_TASBIH_INCREMENT"
        const val ACTION_TASBIH_RESET = "com.example.nour_alhidaia.ACTION_TASBIH_RESET"

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, NourTasbihQuickWidgetProvider::class.java)
            for (id in manager.getAppWidgetIds(component)) updateWidget(context, manager, id)
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val snapshot = NourTimeEngine.snapshot(prefs)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_tasbih_quick)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 340, 175)

            NourWidgetThemeRenderer.applyArtBackground(
                context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
            )

            val dhikr = prefs.getSafeString(
                NourWidgetKeys.TASBIH_DHIKR,
                "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ"
            )
            val count = prefs.getSafeInt(NourWidgetKeys.TASBIH_COUNT, 33).coerceAtLeast(0)
            val target = prefs.getSafeInt(NourWidgetKeys.TASBIH_TARGET, 100).coerceAtLeast(1)
            val showQuickButtons = prefs.getSafeBool(NourWidgetKeys.SHOW_QUICK_BUTTONS, true)
            val eastern = palette.digitsEastern

            // حلقة المسبحة بخرزاتها
            val progress = (count.coerceAtMost(target).toFloat() / target.toFloat())
            val beads = if (target <= 40) target else 33
            views.setImageViewBitmap(R.id.iv_tasbih_ring, NourWidgetArt.renderRing(context, 92, progress, palette, beads))

            views.setTextColor(R.id.tv_tasbih_title, palette.accentColor)
            views.setTextColor(R.id.tv_tasbih_dhikr, palette.primaryTextColor)
            views.setTextColor(R.id.tv_tasbih_counter, palette.primaryTextColor)
            views.setTextColor(R.id.tv_tasbih_target, palette.secondaryTextColor)
            views.setTextColor(R.id.btn_tasbih_increment, palette.primaryTextColor)
            views.setTextColor(R.id.btn_tasbih_reset, palette.secondaryTextColor)
            views.setTextColor(R.id.btn_open_tasbih_app, palette.primaryTextColor)
            views.setTextColor(R.id.btn_open_adhkar_app, palette.primaryTextColor)

            views.setTextViewText(R.id.tv_tasbih_dhikr, NourWidgetThemeRenderer.formatStyledText(dhikr, palette.fontStyle))
            views.setTextViewText(R.id.tv_tasbih_counter, NourTimeEngine.localizeDigits(count.toString(), eastern))
            views.setTextViewText(R.id.tv_tasbih_target, NourTimeEngine.localizeDigits("/ $target", eastern))
            views.setViewVisibility(R.id.tasbih_nav_row, if (showQuickButtons) View.VISIBLE else View.GONE)

            val incIntent = Intent(context, NourTasbihQuickWidgetProvider::class.java).apply { action = ACTION_TASBIH_INCREMENT }
            val incPending = PendingIntent.getBroadcast(
                context, 501, incIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btn_tasbih_increment, incPending)
            // الضغط على الحلقة نفسها يزيد العداد أيضًا (تجربة أقرب لمسبحة حقيقية)
            views.setOnClickPendingIntent(R.id.iv_tasbih_ring, incPending)
            views.setOnClickPendingIntent(R.id.tv_tasbih_counter, incPending)

            val resetIntent = Intent(context, NourTasbihQuickWidgetProvider::class.java).apply { action = ACTION_TASBIH_RESET }
            val resetPending = PendingIntent.getBroadcast(
                context, 502, resetIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btn_tasbih_reset, resetPending)

            views.setOnClickPendingIntent(
                R.id.btn_open_tasbih_app,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_TASBIH, 503)
            )
            views.setOnClickPendingIntent(
                R.id.btn_open_adhkar_app,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_ADHKAR, 504)
            )
            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_TASBIH, 505)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
