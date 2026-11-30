package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin

class NourDailyAyahDhikrWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val now = System.currentTimeMillis()
            val snapshot = NourTimeEngine.snapshot(prefs, now)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_daily_ayah_dhikr)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 360, 230)

            NourWidgetThemeRenderer.applyArtBackground(
                context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
            )
            views.setImageViewBitmap(
                R.id.iv_ornament,
                NourWidgetArt.renderOrnament(context, (widthDp - 36).coerceAtLeast(120), 14, palette.accentColor)
            )

            // المحتوى: تلقائي من المخزون (آية اليوم + ذكر حسب الوقت) أو القيم الثابتة
            val auto = prefs.getSafeBool(NourWidgetKeys.AUTO_CONTENT, true)
            val ayah = NourContentEngine.pickAyah(prefs, now)
            val dhikr = NourContentEngine.pickDhikr(prefs, snapshot)
            val hijriDate = if (auto) {
                NourTimeEngine.dateStrings(prefs, snapshot).hijri
            } else {
                prefs.getSafeString(NourWidgetKeys.HIJRI_DATE, NourTimeEngine.dateStrings(prefs, snapshot).hijri)
            }
            val lastRead = prefs.getSafeString(NourWidgetKeys.LAST_READ_LABEL, "آخر قراءة: سورة الكهف · آية ٤٦")
            val eastern = palette.digitsEastern

            val showAyah = prefs.getSafeBool(NourWidgetKeys.SHOW_AYAH, true)
            val showDhikr = prefs.getSafeBool(NourWidgetKeys.SHOW_DHIKR, true)
            val showHijri = prefs.getSafeBool(NourWidgetKeys.SHOW_HIJRI, true)
            val showLastRead = prefs.getSafeBool(NourWidgetKeys.SHOW_LAST_READ, true)
            val showQuickButtons = prefs.getSafeBool(NourWidgetKeys.SHOW_QUICK_BUTTONS, true)

            views.setTextColor(R.id.tv_hijri_date, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_surah_badge, palette.accentColor)
            views.setTextColor(R.id.tv_ayah_text, palette.primaryTextColor)
            views.setTextColor(R.id.tv_dhikr_category, palette.accentColor)
            views.setTextColor(R.id.tv_dhikr_text, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_last_read, palette.secondaryTextColor)
            views.setTextColor(R.id.btn_continue_reading, palette.primaryTextColor)
            views.setTextColor(R.id.btn_open_adhkar, palette.primaryTextColor)

            views.setTextViewText(R.id.tv_hijri_date, hijriDate)
            views.setTextViewText(
                R.id.tv_surah_badge,
                NourTimeEngine.localizeDigits("${ayah.surah} · آية ${ayah.number}", eastern)
            )
            views.setTextViewText(R.id.tv_ayah_text, NourWidgetThemeRenderer.formatStyledText(ayah.text, palette.fontStyle))
            NourWidgetThemeRenderer.applyAyahTextSize(views, R.id.tv_ayah_text, palette.ayahFontSizeSp)
            val category = if (dhikr.repeat > 1) {
                NourTimeEngine.localizeDigits("${dhikr.category} · ×${dhikr.repeat}", eastern)
            } else dhikr.category
            views.setTextViewText(R.id.tv_dhikr_category, category)
            views.setTextViewText(R.id.tv_dhikr_text, NourWidgetThemeRenderer.formatStyledText(dhikr.text, palette.fontStyle))
            views.setTextViewText(R.id.tv_last_read, lastRead)

            views.setViewVisibility(R.id.tv_hijri_date, if (showHijri) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.ayah_container, if (showAyah) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.iv_ornament, if (showAyah && showDhikr) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.dhikr_container, if (showDhikr) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.tv_last_read, if (showLastRead) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.quick_actions_row, if (showQuickButtons) View.VISIBLE else View.GONE)

            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_HOME, 101)
            )
            views.setOnClickPendingIntent(
                R.id.btn_continue_reading,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_QURAN_RESUME, 102)
            )
            views.setOnClickPendingIntent(
                R.id.btn_open_adhkar,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, NourWidgetKeys.URI_ADHKAR, 103)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
