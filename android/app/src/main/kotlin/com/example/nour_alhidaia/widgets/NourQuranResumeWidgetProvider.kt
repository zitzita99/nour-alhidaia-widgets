package com.example.nour_alhidaia.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import com.example.nour_alhidaia.R
import es.antonborri.home_widget.HomeWidgetPlugin

class NourQuranResumeWidgetProvider : NourBaseWidgetProvider() {

    override fun render(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = HomeWidgetPlugin.getData(context)
            val snapshot = NourTimeEngine.snapshot(prefs)
            val palette = NourWidgetThemeRenderer.resolvePalette(prefs, snapshot.sky)
            val views = RemoteViews(context.packageName, R.layout.widget_nour_quran_resume)
            val (widthDp, heightDp) = NourWidgetThemeRenderer.widgetSizeDp(appWidgetManager, appWidgetId, 360, 175)

            NourWidgetThemeRenderer.applyArtBackground(
                context, views, R.id.widget_glass_bg, palette, snapshot, widthDp, heightDp
            )

            val surahName = prefs.getSafeString(NourWidgetKeys.QURAN_SURAH, "سورة الكهف")
            val surahNumber = prefs.getSafeInt(NourWidgetKeys.QURAN_SURAH_NUMBER, 18)
            val ayahNumber = prefs.getSafeInt(NourWidgetKeys.QURAN_AYAH, 46)
            val pageNumber = prefs.getSafeInt(NourWidgetKeys.QURAN_PAGE, 299)
            val juzNumber = prefs.getSafeInt(NourWidgetKeys.QURAN_JUZ, 15)
            val wirdProgress = prefs.getSafeInt(NourWidgetKeys.WIRD_PROGRESS, 68).coerceIn(0, 100)
            val wirdLabel = prefs.getSafeString(NourWidgetKeys.WIRD_LABEL, "الورد اليومي · 14 / 20 صفحة")
            val eastern = palette.digitsEastern

            views.setTextColor(R.id.tv_quran_kicker, palette.accentColor)
            views.setTextColor(R.id.tv_surah_title, palette.primaryTextColor)
            views.setTextColor(R.id.tv_quran_position_meta, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_wird_label, palette.secondaryTextColor)
            views.setTextColor(R.id.tv_wird_percent, palette.accentColor)
            views.setTextColor(R.id.btn_resume_quran, palette.primaryTextColor)

            views.setTextViewText(R.id.tv_surah_title, NourWidgetThemeRenderer.formatStyledText(surahName, palette.fontStyle))
            views.setTextViewText(
                R.id.tv_quran_position_meta,
                NourTimeEngine.localizeDigits("آية $ayahNumber · صفحة $pageNumber · الجزء $juzNumber", eastern)
            )
            views.setTextViewText(R.id.tv_wird_label, NourTimeEngine.localizeDigits(wirdLabel, eastern))
            views.setTextViewText(R.id.tv_wird_percent, NourTimeEngine.localizeDigits("$wirdProgress%", eastern))
            views.setProgressBar(R.id.progress_wird, 100, wirdProgress, false)

            val resumeUri = "${NourWidgetKeys.URI_QURAN_RESUME}?surah=$surahNumber&ayah=$ayahNumber"
            views.setOnClickPendingIntent(
                R.id.widget_root,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, resumeUri, 401)
            )
            views.setOnClickPendingIntent(
                R.id.btn_resume_quran,
                NourWidgetThemeRenderer.createDeepLinkPendingIntent(context, resumeUri, 402)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
