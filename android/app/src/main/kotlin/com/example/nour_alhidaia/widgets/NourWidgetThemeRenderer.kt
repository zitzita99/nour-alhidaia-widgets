package com.example.nour_alhidaia.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.text.SpannableString
import android.text.Spanned
import android.text.style.TypefaceSpan
import android.util.TypedValue
import android.widget.RemoteViews
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class NourThemePalette(
    val themeId: String,
    val primaryTextColor: Int,
    val secondaryTextColor: Int,
    val accentColor: Int,
    val chipBgColor: Int,
    val isLightSurface: Boolean,
    val baseTintColor: Int,
    val glassOpacity: Float,
    val cornerRadiusDp: Float,
    val ayahFontSizeSp: Float,
    val fontStyle: String,
    val showPattern: Boolean,
    /** قشرة تباين تُرسم فوق الخلفية لحماية النص عندما يكون الزجاج شفافًا (0..255). */
    val scrimAlpha: Int,
    /** 0 = قشرة داكنة، 255 = قشرة فاتحة. */
    val scrimRgb: Int,
    val digitsEastern: Boolean
)

object NourWidgetThemeRenderer {

    private const val HOME_WIDGET_LAUNCH_ACTION = "es.antonborri.home_widget.action.LAUNCH"

    // ------------------------------------------------------------------
    // الألوان والثيمات
    // ------------------------------------------------------------------

    fun resolvePalette(prefs: SharedPreferences, sky: NourSky = NourSky.NIGHT): NourThemePalette {
        val themeId = prefs.getSafeString(NourWidgetKeys.THEME_ID, NourWidgetKeys.THEME_LIQUID_GLASS)
        val rawTint = prefs.getSafeString(NourWidgetKeys.BG_TINT, defaultTintForTheme(themeId))
        val parsedTint = runCatching { Color.parseColor(rawTint) }.getOrElse { Color.parseColor("#0D2129") }
        val opacity = prefs.getSafeDouble(NourWidgetKeys.GLASS_OPACITY, 0.48).toFloat().coerceIn(0.15f, 0.95f)
        val cornerRadius = prefs.getSafeDouble(NourWidgetKeys.CORNER_RADIUS, 24.0).toFloat().coerceIn(8f, 36f)
        val ayahFontSize = prefs.getSafeDouble(NourWidgetKeys.AYAH_FONT_SIZE, 18.0).toFloat().coerceIn(14f, 28f)
        val fontStyle = prefs.getSafeString(NourWidgetKeys.FONT_STYLE, "amiri")
        val showPattern = prefs.getSafeBool(NourWidgetKeys.SHOW_PATTERN, true)
        val eastern = prefs.getSafeString(NourWidgetKeys.DIGITS_STYLE, "western") == "eastern"
        val accentOverride = prefs.getSafeString(NourWidgetKeys.ACCENT_OVERRIDE, "")
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { Color.parseColor(it) }.getOrNull() }

        val forcedDark = themeId == NourWidgetKeys.THEME_DYNAMIC_SKY ||
            themeId == NourWidgetKeys.THEME_CLEAR_GLASS ||
            themeId == NourWidgetKeys.THEME_SIRI_GLOW ||
            themeId == NourWidgetKeys.THEME_NIGHT_GLASS
        val isLight = when {
            themeId == NourWidgetKeys.THEME_MINIMAL_FROSTED -> true
            forcedDark -> false
            else -> isColorLight(parsedTint)
        }

        // قشرة التباين: كلما قلّت العتامة زادت (مقروئية أفضل على الخلفيات المزدحمة)
        val scrimBase = ((0.5f - opacity) * 0.55f * 255f).roundToInt().coerceIn(0, 78)
        val scrim = when (themeId) {
            NourWidgetKeys.THEME_CLEAR_GLASS -> max(scrimBase, 46)
            NourWidgetKeys.THEME_DYNAMIC_SKY -> max(scrimBase, 34)
            else -> scrimBase
        }
        val scrimRgb = if (isLight) 255 else 0

        fun make(primary: Int, secondary: Int, accent: Int, chip: Int) = NourThemePalette(
            themeId = themeId,
            primaryTextColor = primary,
            secondaryTextColor = secondary,
            accentColor = accentOverride ?: accent,
            chipBgColor = chip,
            isLightSurface = isLight,
            baseTintColor = parsedTint,
            glassOpacity = opacity,
            cornerRadiusDp = cornerRadius,
            ayahFontSizeSp = ayahFontSize,
            fontStyle = fontStyle,
            showPattern = showPattern,
            scrimAlpha = scrim,
            scrimRgb = scrimRgb,
            digitsEastern = eastern
        )

        return when (themeId) {
            NourWidgetKeys.THEME_SIRI_GLOW -> make(
                if (isLight) Color.parseColor("#0F172A") else Color.WHITE,
                if (isLight) Color.parseColor("#334155") else Color.parseColor("#D8E1FF"),
                Color.parseColor("#C4B5FD"),
                if (isLight) Color.argb(38, 15, 23, 42) else Color.argb(45, 255, 255, 255)
            )
            NourWidgetKeys.THEME_EMERALD_ROYAL -> make(
                if (isLight) Color.parseColor("#06241D") else Color.parseColor("#F0FDF4"),
                if (isLight) Color.parseColor("#065F46") else Color.parseColor("#A7F3D0"),
                Color.parseColor("#FBBF24"),
                Color.argb(42, 251, 191, 36)
            )
            NourWidgetKeys.THEME_NIGHT_GLASS -> make(
                Color.parseColor("#F1F5F9"), Color.parseColor("#94A3B8"),
                Color.parseColor("#60A5FA"), Color.argb(36, 148, 163, 184)
            )
            NourWidgetKeys.THEME_MINIMAL_FROSTED -> make(
                Color.parseColor("#0F172A"), Color.parseColor("#334155"),
                Color.parseColor("#047857"), Color.argb(32, 4, 120, 87)
            )
            NourWidgetKeys.THEME_DYNAMIC_SKY -> make(
                Color.WHITE, Color.parseColor("#EAF1FF"), skyAccent(sky), Color.argb(52, 255, 255, 255)
            )
            NourWidgetKeys.THEME_CLEAR_GLASS -> make(
                Color.WHITE, Color.parseColor("#E5ECF6"),
                Color.parseColor("#7CE9C2"), Color.argb(44, 255, 255, 255)
            )
            NourWidgetKeys.THEME_TINTED -> make(
                if (isLight) Color.parseColor("#0F172A") else Color.WHITE,
                if (isLight) Color.parseColor("#334155") else Color.parseColor("#E2E8F0"),
                if (isLight) Color.parseColor("#047857") else Color.parseColor("#6EE7B7"),
                if (isLight) Color.argb(34, 15, 23, 42) else Color.argb(48, 255, 255, 255)
            )
            else -> make(
                if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#F8FAFC"),
                if (isLight) Color.parseColor("#334155") else Color.parseColor("#CBD5E1"),
                if (isLight) Color.parseColor("#047857") else Color.parseColor("#34D399"),
                if (isLight) Color.argb(32, 15, 23, 42) else Color.argb(40, 255, 255, 255)
            )
        }
    }

    private fun skyAccent(sky: NourSky): Int = when (sky) {
        NourSky.DAWN -> Color.parseColor("#FFC8A2")
        NourSky.DAY -> Color.parseColor("#FFF1B8")
        NourSky.GOLDEN -> Color.parseColor("#FFE3A3")
        NourSky.SUNSET -> Color.parseColor("#FFC19A")
        NourSky.NIGHT -> Color.parseColor("#BFD4FF")
    }

    // ------------------------------------------------------------------
    // الأحجام والخلفية
    // ------------------------------------------------------------------

    /** الحجم الفعلي للودجت بوحدة dp (يتغير عند تغيير حجمه من المشغّل). */
    fun widgetSizeDp(manager: AppWidgetManager, id: Int, defaultW: Int, defaultH: Int): Pair<Int, Int> {
        val options = manager.getAppWidgetOptions(id)
        val w = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0
        val h = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0) ?: 0
        return Pair(if (w > 60) w else defaultW, if (h > 60) h else defaultH)
    }

    fun applyArtBackground(
        context: Context,
        views: RemoteViews,
        bgImageViewId: Int,
        palette: NourThemePalette,
        snapshot: NourSnapshot,
        widthDp: Int,
        heightDp: Int
    ) {
        val bitmap = NourWidgetArt.renderBackground(context, widthDp, heightDp, palette, snapshot)
        views.setImageViewBitmap(bgImageViewId, bitmap)
    }

    // ------------------------------------------------------------------
    // النصوص
    // ------------------------------------------------------------------

    /**
     * الخط القرآني (أميري) مُطبَّق من ملف الـ XML عبر android:fontFamily.
     * عند اختيار نمط آخر نغطيه بخط النظام عبر TypefaceSpan.
     */
    fun formatStyledText(text: String, fontStyle: String): CharSequence {
        val family = when (fontStyle) {
            "modern" -> "sans-serif-medium"
            "clear_arabic" -> "sans-serif"
            else -> return text
        }
        return SpannableString(text).apply {
            setSpan(TypefaceSpan(family), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    fun applyAyahTextSize(views: RemoteViews, viewId: Int, sizeSp: Float) {
        views.setTextViewTextSize(viewId, TypedValue.COMPLEX_UNIT_SP, sizeSp)
    }

    // ------------------------------------------------------------------
    // الساعة الطولية (Liquid Glass Digits)
    // ------------------------------------------------------------------

    fun renderTallGlassClockBitmap(
        context: Context,
        timeText: String,
        palette: NourThemePalette,
        glassLevel: Float,
        stretchFactor: Float,
        weightPreset: Int,
        areaWidthDp: Int,
        areaHeightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1f, 3f)
        var wPx = areaWidthDp * density
        var hPx = areaHeightDp * density
        val scaleDown = min(1f, 700f / max(wPx, hPx))
        wPx *= scaleDown
        hPx *= scaleDown
        val d = density * scaleDown
        val widthPx = wPx.roundToInt().coerceAtLeast(240)
        val heightPx = hPx.roundToInt().coerceAtLeast(240)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val clampedGlass = glassLevel.coerceIn(0f, 1f)
        val clampedStretch = stretchFactor.coerceIn(1.3f, 2.4f)
        val strokePx = (1.4f + (weightPreset.coerceIn(1, 4) - 1) * 0.75f) * d

        val typeface = if (palette.digitsEastern) {
            NourWidgetArt.fontDigits(context)
        } else {
            android.graphics.Typeface.create(
                "sans-serif-condensed",
                if (weightPreset >= 3) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
            )
        }

        val measurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 96f * d
            letterSpacing = -0.04f
        }
        val rawWidth = measurePaint.measureText(timeText).coerceAtLeast(1f)
        val targetWidth = widthPx * 0.9f
        val scaleX = (targetWidth / rawWidth).coerceIn(0.4f, 1.5f)
        val scaleY = scaleX * clampedStretch

        val fm = measurePaint.fontMetrics
        val centerYOffset = -(fm.ascent + fm.descent) / 2f

        // لا نسمح للأرقام بتجاوز ارتفاع الصورة
        val glyphHeight = (fm.descent - fm.ascent) * scaleY
        val fit = if (glyphHeight > heightPx * 0.94f) (heightPx * 0.94f) / glyphHeight else 1f

        canvas.save()
        canvas.translate(widthPx / 2f, heightPx / 2f)
        canvas.scale(scaleX * fit, scaleY * fit)

        val shadowPaint = Paint(measurePaint).apply {
            style = Paint.Style.FILL
            color = Color.argb(if (palette.isLightSurface) 35 else 85, 0, 0, 0)
            setShadowLayer(8f * d, 0f, 3f * d, Color.argb(100, 0, 0, 0))
        }
        canvas.drawText(timeText, -rawWidth / 2f, centerYOffset, shadowPaint)

        val fillAlpha = (24 + clampedGlass * 204).roundToInt().coerceIn(18, 232)
        val fillColors: IntArray = when {
            palette.themeId == NourWidgetKeys.THEME_SIRI_GLOW -> intArrayOf(
                Color.argb(fillAlpha, 244, 114, 182),
                Color.argb((fillAlpha * 0.85f).roundToInt(), 167, 139, 250),
                Color.argb(fillAlpha, 56, 189, 248)
            )
            palette.themeId == NourWidgetKeys.THEME_DYNAMIC_SKY -> intArrayOf(
                Color.argb(fillAlpha, 255, 245, 214),
                Color.argb((fillAlpha * 0.7f).roundToInt(), 255, 214, 150)
            )
            palette.isLightSurface -> intArrayOf(
                Color.argb(fillAlpha, 15, 23, 42),
                Color.argb((fillAlpha * 0.82f).roundToInt(), 30, 41, 59)
            )
            else -> intArrayOf(
                Color.argb((fillAlpha * 1.05f).roundToInt().coerceAtMost(245), 255, 255, 255),
                Color.argb((fillAlpha * 0.65f).roundToInt(), 210, 235, 245)
            )
        }
        val fillPaint = Paint(measurePaint).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(0f, fm.ascent, 0f, fm.descent, fillColors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawText(timeText, -rawWidth / 2f, centerYOffset, fillPaint)

        val rimAlpha = (210 - clampedGlass * 70).roundToInt().coerceIn(110, 235)
        val rimPaint = Paint(measurePaint).apply {
            style = Paint.Style.STROKE
            strokeWidth = (strokePx / scaleX).coerceAtLeast(1.2f)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            shader = when (palette.themeId) {
                NourWidgetKeys.THEME_SIRI_GLOW -> LinearGradient(
                    -rawWidth / 2f, fm.ascent, rawWidth / 2f, fm.descent,
                    intArrayOf(Color.argb(240, 244, 114, 182), Color.argb(240, 167, 139, 250), Color.argb(240, 56, 189, 248)),
                    null, Shader.TileMode.CLAMP
                )
                NourWidgetKeys.THEME_EMERALD_ROYAL -> LinearGradient(
                    0f, fm.ascent, 0f, fm.descent,
                    intArrayOf(Color.argb(235, 251, 191, 36), Color.argb(200, 167, 243, 208)),
                    null, Shader.TileMode.CLAMP
                )
                else -> LinearGradient(
                    0f, fm.ascent, 0f, fm.descent,
                    intArrayOf(
                        Color.argb(rimAlpha, 255, 255, 255),
                        Color.argb((rimAlpha * 0.45f).roundToInt(), 255, 255, 255),
                        Color.argb((rimAlpha * 0.85f).roundToInt(), 220, 245, 255)
                    ),
                    null, Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawText(timeText, -rawWidth / 2f, centerYOffset, rimPaint)
        canvas.restore()
        return bitmap
    }

    // ------------------------------------------------------------------
    // الروابط العميقة
    // ------------------------------------------------------------------

    fun createDeepLinkPendingIntent(context: Context, uriString: String, requestCode: Int): PendingIntent {
        // نأخذ نشاط الإطلاق الفعلي بدل افتراض اسم الحزمة (أكثر أمانًا عند تغيير applicationId)
        val launchComponent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
        val intent = Intent(HOME_WIDGET_LAUNCH_ACTION, Uri.parse(uriString)).apply {
            if (launchComponent != null) component = launchComponent else setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun defaultTintForTheme(themeId: String): String = when (themeId) {
        NourWidgetKeys.THEME_SIRI_GLOW -> "#11162B"
        NourWidgetKeys.THEME_EMERALD_ROYAL -> "#06241D"
        NourWidgetKeys.THEME_NIGHT_GLASS -> "#090D16"
        NourWidgetKeys.THEME_MINIMAL_FROSTED -> "#ECFDF5"
        NourWidgetKeys.THEME_DYNAMIC_SKY -> "#101A3A"
        NourWidgetKeys.THEME_CLEAR_GLASS -> "#14202B"
        NourWidgetKeys.THEME_TINTED -> "#0F3D33"
        else -> "#0D2129"
    }

    private fun isColorLight(color: Int): Boolean {
        val darkness = 1.0 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0
        return darkness < 0.42
    }
}
