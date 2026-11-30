package com.example.nour_alhidaia.widgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.nour_alhidaia.R
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * كل ما يُرسم بالكانفاس: خلفية الزجاج السائل (Liquid Glass)، توهج سيري، السماء الحية،
 * الزخرفة الهندسية، صورة المسجد، الحلقات، والفاصل الزخرفي.
 * النصوص العربية تبقى TextView حقيقية (تشكيل صحيح + سهولة وصول) ولا تُرسم هنا.
 */
object NourWidgetArt {

    // ------------------------------------------------------------------
    // الخطوط
    // ------------------------------------------------------------------

    fun fontDigits(context: Context): Typeface {
        return try {
            ResourcesCompat.getFont(context, R.font.nour_amiri_bold) ?: Typeface.DEFAULT_BOLD
        } catch (_: Throwable) {
            Typeface.DEFAULT_BOLD
        }
    }

    // ------------------------------------------------------------------
    // الخلفية الرئيسية
    // ------------------------------------------------------------------

    fun renderBackground(
        context: Context,
        widthDp: Int,
        heightDp: Int,
        palette: NourThemePalette,
        snapshot: NourSnapshot
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1f, 3f)
        // حد أقصى لذاكرة RemoteViews: نحدد البعد الأكبر بـ 760 بكسل ونحافظ على النسبة.
        var w = widthDp * density
        var h = heightDp * density
        val maxSide = 760f
        val scale = min(1f, maxSide / max(w, h))
        w *= scale
        h *= scale
        val d = density * scale
        val widthPx = w.toInt().coerceAtLeast(160)
        val heightPx = h.toInt().coerceAtLeast(120)

        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val inset = 1.5f * d
        val rect = RectF(inset, inset, widthPx - inset, heightPx - inset)
        val radius = (palette.cornerRadiusDp * d).coerceAtMost(min(rect.width(), rect.height()) / 2.1f)
        val clip = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clip)

        val minute = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
        val opacity = palette.glassOpacity

        when (palette.themeId) {
            NourWidgetKeys.THEME_DYNAMIC_SKY -> {
                drawSky(canvas, rect, snapshot.sky, snapshot.sunProgress, d, opacity)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 54f * d, Color.WHITE, 16, 0.9f * d)
                drawMosqueSkyline(canvas, rect, d, snapshot.sky)
            }
            NourWidgetKeys.THEME_SIRI_GLOW -> {
                drawBase(canvas, rect, palette.baseTintColor, opacity, lift = 6)
                drawSiriBlobs(canvas, rect, d, minute, alphaScale = 0.35f + (1f - opacity) * 0.5f)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 56f * d, Color.WHITE, 12, 0.9f * d)
            }
            NourWidgetKeys.THEME_EMERALD_ROYAL -> {
                drawBase(canvas, rect, palette.baseTintColor, opacity, lift = 10)
                drawSoftBlob(canvas, rect.right - rect.width() * 0.12f, rect.top + rect.height() * 0.1f,
                    rect.width() * 0.55f, Color.parseColor("#10B981"), 70, d)
                drawSoftBlob(canvas, rect.left + rect.width() * 0.1f, rect.bottom, rect.width() * 0.45f,
                    Color.parseColor("#FBBF24"), 40, d)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 52f * d, Color.parseColor("#FBBF24"), 30, 1f * d)
            }
            NourWidgetKeys.THEME_NIGHT_GLASS -> {
                drawBase(canvas, rect, palette.baseTintColor, opacity, lift = 4)
                drawStars(canvas, rect, d, seed = 11, count = 26, alpha = 150)
                drawCrescent(canvas, rect.right - rect.width() * 0.14f, rect.top + rect.height() * 0.2f,
                    min(rect.width(), rect.height()) * 0.07f, Color.parseColor("#E2E8F0"), 210)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 56f * d, Color.parseColor("#60A5FA"), 14, 0.9f * d)
            }
            NourWidgetKeys.THEME_MINIMAL_FROSTED -> {
                drawBase(canvas, rect, palette.baseTintColor, opacity, lift = 0)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 56f * d, Color.parseColor("#047857"), 20, 0.9f * d)
            }
            NourWidgetKeys.THEME_CLEAR_GLASS -> {
                // iOS 27 "Clear": شفافية عالية جدًا + قشرة تباين خفيفة تحمي القراءة
                val clearAlpha = (opacity * 0.55f).coerceIn(0.10f, 0.5f)
                drawBase(canvas, rect, palette.baseTintColor, clearAlpha, lift = 14)
                drawSoftBlob(canvas, rect.left + rect.width() * 0.2f, rect.top, rect.width() * 0.6f, Color.WHITE, 38, d)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 58f * d, Color.WHITE, 12, 0.8f * d)
            }
            NourWidgetKeys.THEME_TINTED -> {
                // iOS 27 "Tinted": لون أحادي أوضح وأكثر كثافة
                val tintAlpha = (0.55f + opacity * 0.4f).coerceIn(0.55f, 0.95f)
                drawBase(canvas, rect, palette.baseTintColor, tintAlpha, lift = 0)
                drawSoftBlob(canvas, rect.left, rect.top, rect.width() * 0.7f, palette.accentColor, 46, d)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 56f * d, palette.accentColor, 26, 1f * d)
            }
            else -> {
                // Liquid Glass الافتراضي: طبقات لونية تحاكي انكسار خلفية الشاشة
                drawBase(canvas, rect, palette.baseTintColor, opacity, lift = 12)
                drawSoftBlob(canvas, rect.left + rect.width() * 0.15f, rect.top + rect.height() * 0.1f,
                    rect.width() * 0.55f, palette.accentColor, 64, d)
                drawSoftBlob(canvas, rect.right, rect.bottom, rect.width() * 0.5f,
                    Color.parseColor("#38BDF8"), 44, d)
                if (palette.showPattern) drawGeometricPattern(canvas, rect, 56f * d, Color.WHITE, 14, 0.9f * d)
            }
        }

        // قشرة تباين: كلما زادت الشفافية زادت حماية النص (تحسين المقروئية كما في iOS 27)
        if (palette.scrimAlpha > 0) {
            val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    intArrayOf(
                        Color.argb((palette.scrimAlpha * 0.55f).toInt(), palette.scrimRgb, palette.scrimRgb, palette.scrimRgb),
                        Color.argb(palette.scrimAlpha, palette.scrimRgb, palette.scrimRgb, palette.scrimRgb)
                    ),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, scrim)
        }

        drawGlassFinish(canvas, rect, radius, d, palette, minute)
        canvas.restore()

        // الحدود (خارج القص ليظهر الإطار كاملًا)
        drawRim(canvas, rect, radius, d, palette, minute)
        return bmp
    }

    // ------------------------------------------------------------------
    // طبقات الأساس
    // ------------------------------------------------------------------

    private fun drawBase(canvas: Canvas, rect: RectF, tint: Int, opacity: Float, lift: Int) {
        val a = (opacity * 255f).toInt().coerceIn(20, 245)
        val r = Color.red(tint); val g = Color.green(tint); val b = Color.blue(tint)
        val top = Color.argb(
            (a * 1.06f).toInt().coerceIn(20, 250),
            (r + lift).coerceIn(0, 255), (g + lift + 2).coerceIn(0, 255), (b + lift + 4).coerceIn(0, 255)
        )
        val bottom = Color.argb(
            (a * 0.9f).toInt().coerceIn(20, 245),
            (r - 5).coerceIn(0, 255), (g - 4).coerceIn(0, 255), (b - 2).coerceIn(0, 255)
        )
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, top, bottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(rect, p)
    }

    private fun drawSoftBlob(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Int, d: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)),
                    Color.argb(alpha / 3, Color.red(color), Color.green(color), Color.blue(color)),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, p)
    }

    // ------------------------------------------------------------------
    // توهج سيري (Siri / Apple Intelligence)
    // ------------------------------------------------------------------

    private val SIRI_COLORS = intArrayOf(
        Color.parseColor("#38BDF8"), Color.parseColor("#A78BFA"),
        Color.parseColor("#F472B6"), Color.parseColor("#34D399")
    )

    private fun drawSiriBlobs(canvas: Canvas, rect: RectF, d: Float, minute: Int, alphaScale: Float) {
        val cx = rect.centerX(); val cy = rect.centerY()
        val rx = rect.width() * 0.46f; val ry = rect.height() * 0.46f
        val base = min(rect.width(), rect.height())
        val theta = (minute % 180) / 180.0 * 2.0 * PI   // تتحرك الكتل ببطء مع كل تحديث
        for (i in SIRI_COLORS.indices) {
            val a = theta + i * PI / 2.0
            val bx = cx + (rx * cos(a)).toFloat()
            val by = cy + (ry * sin(a)).toFloat()
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SIRI_COLORS[i]
                alpha = (255 * alphaScale * 0.55f).toInt().coerceIn(30, 200)
                maskFilter = BlurMaskFilter(base * 0.38f, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(bx, by, base * 0.34f, p)
        }
    }

    // ------------------------------------------------------------------
    // السماء الحية
    // ------------------------------------------------------------------

    private fun skyColors(sky: NourSky): IntArray = when (sky) {
        NourSky.NIGHT -> intArrayOf(Color.parseColor("#070B1F"), Color.parseColor("#111A3A"), Color.parseColor("#1B2550"))
        NourSky.DAWN -> intArrayOf(Color.parseColor("#1C2447"), Color.parseColor("#5B4B8A"), Color.parseColor("#E8946F"))
        NourSky.DAY -> intArrayOf(Color.parseColor("#1B5FB0"), Color.parseColor("#2F86D0"), Color.parseColor("#6DB6E4"))
        NourSky.GOLDEN -> intArrayOf(Color.parseColor("#2B5596"), Color.parseColor("#B98150"), Color.parseColor("#E3AC6C"))
        NourSky.SUNSET -> intArrayOf(Color.parseColor("#181D4A"), Color.parseColor("#6E3573"), Color.parseColor("#E4633F"))
    }

    private fun drawSky(canvas: Canvas, rect: RectF, sky: NourSky, sunProgress: Float, d: Float, opacity: Float) {
        val colors = skyColors(sky)
        val a = (150 + opacity * 105f).toInt().coerceIn(150, 255)
        val tinted = IntArray(colors.size) { Color.argb(a, Color.red(colors[it]), Color.green(colors[it]), Color.blue(colors[it])) }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, rect.top, 0f, rect.bottom, tinted, floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(rect, p)

        when (sky) {
            NourSky.NIGHT -> {
                drawStars(canvas, rect, d, seed = 7, count = 34, alpha = 190)
                drawCrescent(canvas, rect.left + rect.width() * 0.82f, rect.top + rect.height() * 0.22f,
                    min(rect.width(), rect.height()) * 0.085f, Color.parseColor("#F1F5F9"), 235)
            }
            NourSky.DAWN -> {
                drawStars(canvas, rect, d, seed = 5, count = 12, alpha = 110)
                drawSun(canvas, rect, sunProgress, d, Color.parseColor("#FFD2A1"), glow = 0.55f)
            }
            NourSky.DAY -> drawSun(canvas, rect, sunProgress, d, Color.parseColor("#FFF3C4"), glow = 0.75f)
            NourSky.GOLDEN -> drawSun(canvas, rect, sunProgress, d, Color.parseColor("#FFD27F"), glow = 0.9f)
            NourSky.SUNSET -> drawSun(canvas, rect, sunProgress, d, Color.parseColor("#FFB27A"), glow = 1f)
        }
    }

    private fun drawSun(canvas: Canvas, rect: RectF, progress: Float, d: Float, color: Int, glow: Float) {
        // قوس الشمس: يبدأ من اليمين (الشروق في الاتجاه RTL) ويعبر إلى اليسار
        val horizon = rect.bottom - rect.height() * 0.2f
        val x = rect.right - rect.width() * (0.12f + 0.76f * progress)
        val arc = sin(progress * PI).toFloat()
        val y = horizon - rect.height() * 0.5f * arc
        val r = min(rect.width(), rect.height()) * 0.07f
        drawSoftBlob(canvas, x, y, r * 5.2f, color, (90 * glow).toInt(), d)
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawCircle(x, y, r, sunPaint)
    }

    private fun drawStars(canvas: Canvas, rect: RectF, d: Float, seed: Int, count: Int, alpha: Int) {
        // مولّد عشوائي بسيط ثابت (Long لتفادي تجاوز Int) كي لا تقفز النجوم بين التحديثات
        var s = seed * 9301L + 49297L
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        for (i in 0 until count) {
            s = (s * 9301L + 49297L) % 233280L
            val fx = s / 233280f
            s = (s * 9301L + 49297L) % 233280L
            val fy = s / 233280f
            s = (s * 9301L + 49297L) % 233280L
            val fr = s / 233280f
            p.alpha = (alpha * (0.35f + 0.65f * fr)).toInt().coerceIn(20, 255)
            val x = rect.left + rect.width() * fx
            val y = rect.top + rect.height() * 0.8f * fy
            val r = (0.6f + fr * 1.3f) * d
            canvas.drawCircle(x, y, r, p)
        }
    }

    private fun drawCrescent(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int, alpha: Int) {
        // هلال: قرص مملوء ثم قرص مُزاح يُمحى منه
        val layer = canvas.saveLayer(cx - r * 2f, cy - r * 2f, cx + r * 2f, cy + r * 2f, null)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
        }
        canvas.drawCircle(cx, cy, r, body)
        val cut = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
        }
        canvas.drawCircle(cx + r * 0.42f, cy - r * 0.18f, r * 0.86f, cut)
        canvas.restoreToCount(layer)
        // توهج ناعم
        drawGlowDot(canvas, cx - r * 0.2f, cy, r * 2.4f, color, 38)
    }

    private fun drawGlowDot(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)),
                Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, p)
    }

    // ------------------------------------------------------------------
    // صورة المسجد (قبة + مئذنتان) أسفل الودجت
    // ------------------------------------------------------------------

    private fun drawMosqueSkyline(canvas: Canvas, rect: RectF, d: Float, sky: NourSky) {
        val w = rect.width()
        val h = min(rect.height() * 0.34f, w * 0.34f)
        val base = rect.bottom
        val top = base - h
        val night = sky == NourSky.NIGHT || sky == NourSky.SUNSET
        val body = if (night) Color.argb(185, 4, 7, 20) else Color.argb(150, 10, 28, 52)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = body }

        // الأرض
        canvas.drawRect(rect.left, base - h * 0.16f, rect.right, base, p)

        val cx = rect.centerX() + w * 0.16f
        val r = w * 0.115f
        val ground = base - h * 0.16f

        // الحرم + القبة الكبرى
        canvas.drawRect(cx - r * 1.25f, ground - h * 0.30f, cx + r * 1.25f, ground, p)
        val dome = Path().apply {
            moveTo(cx - r, ground - h * 0.30f)
            cubicTo(cx - r, ground - h * 0.30f - r * 1.45f, cx + r, ground - h * 0.30f - r * 1.45f, cx + r, ground - h * 0.30f)
            close()
        }
        canvas.drawPath(dome, p)
        // السنان + الهلال
        canvas.drawRect(cx - 0.7f * d, ground - h * 0.30f - r * 1.12f - h * 0.10f, cx + 0.7f * d, ground - h * 0.30f - r * 1.05f, p)
        canvas.drawCircle(cx, ground - h * 0.30f - r * 1.12f - h * 0.12f, 2.2f * d, p)

        // قباب جانبية صغيرة
        for (side in intArrayOf(-1, 1)) {
            val sx = cx + side * r * 1.9f
            val sr = r * 0.5f
            canvas.drawRect(sx - sr, ground - h * 0.18f, sx + sr, ground, p)
            val small = Path().apply {
                moveTo(sx - sr, ground - h * 0.18f)
                cubicTo(sx - sr, ground - h * 0.18f - sr * 1.4f, sx + sr, ground - h * 0.18f - sr * 1.4f, sx + sr, ground - h * 0.18f)
                close()
            }
            canvas.drawPath(small, p)
        }

        // مئذنتان
        for (side in intArrayOf(-1, 1)) {
            val mx = cx + side * r * 3.15f
            val mw = w * 0.026f
            val mTop = top + h * 0.02f
            canvas.drawRect(mx - mw, mTop + h * 0.2f, mx + mw, ground, p)
            canvas.drawRect(mx - mw * 1.7f, mTop + h * 0.2f, mx + mw * 1.7f, mTop + h * 0.26f, p) // الشرفة
            val cap = Path().apply {
                moveTo(mx - mw * 1.25f, mTop + h * 0.2f)
                lineTo(mx, mTop)
                lineTo(mx + mw * 1.25f, mTop + h * 0.2f)
                close()
            }
            canvas.drawPath(cap, p)
        }
    }

    // ------------------------------------------------------------------
    // الزخرفة الهندسية (نجمة ثمانية)
    // ------------------------------------------------------------------

    fun drawGeometricPattern(canvas: Canvas, rect: RectF, tile: Float, color: Int, alpha: Int, stroke: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            this.color = color
            this.alpha = alpha
            strokeJoin = Paint.Join.MITER
        }
        val r = tile * 0.42f
        val path = Path()
        var row = 0
        var y = rect.top
        while (y < rect.bottom + tile) {
            var x = rect.left + if (row % 2 == 0) 0f else tile / 2f
            while (x < rect.right + tile) {
                // مربعان متراكبان (0° و45°) يشكلان نجمة ثمانية
                for (rot in intArrayOf(0, 45)) {
                    val rad = Math.toRadians(rot.toDouble() + 45.0)
                    for (k in 0..3) {
                        val ang = rad + k * PI / 2.0
                        val px = x + (r * cos(ang)).toFloat()
                        val py = y + (r * sin(ang)).toFloat()
                        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                }
                x += tile
            }
            y += tile / 2f
            row++
        }
        canvas.drawPath(path, p)
    }

    // ------------------------------------------------------------------
    // لمسة الزجاج النهائية
    // ------------------------------------------------------------------

    private fun drawGlassFinish(canvas: Canvas, rect: RectF, radius: Float, d: Float, palette: NourThemePalette, minute: Int) {
        // لمعة علوية (Specular Sheen)
        val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, rect.top, 0f, rect.top + rect.height() * 0.5f,
                Color.argb(if (palette.isLightSurface) 80 else 52, 255, 255, 255), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, sheen)

        // انعكاس قطري ناعم (كاوستيك)
        val caustic = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                rect.left + rect.width() * 0.08f, rect.top, rect.width() * 0.75f,
                Color.argb(if (palette.isLightSurface) 70 else 42, 255, 255, 255), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, caustic)

        // ظل داخلي سفلي يعطي إحساس السماكة
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, rect.bottom - rect.height() * 0.3f, 0f, rect.bottom,
                Color.TRANSPARENT, Color.argb(if (palette.isLightSurface) 22 else 56, 0, 0, 0),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, inner)
    }

    private fun drawRim(canvas: Canvas, rect: RectF, radius: Float, d: Float, palette: NourThemePalette, minute: Int) {
        val strong = if (palette.isLightSurface) 200 else 150
        when (palette.themeId) {
            NourWidgetKeys.THEME_SIRI_GLOW -> {
                val theta = ((minute % 180) / 180f) * 360f
                val matrix = Matrix().apply { postRotate(theta, rect.centerX(), rect.centerY()) }
                val colors = intArrayOf(
                    Color.parseColor("#38BDF8"), Color.parseColor("#A78BFA"),
                    Color.parseColor("#F472B6"), Color.parseColor("#34D399"), Color.parseColor("#38BDF8")
                )
                val sweep = SweepGradient(rect.centerX(), rect.centerY(), colors, null).apply { setLocalMatrix(matrix) }
                // ثلاث طبقات: هالة واسعة + هالة متوسطة + خط حاد
                val widths = floatArrayOf(11f, 5f, 1.8f)
                val alphas = intArrayOf(70, 130, 235)
                val blurs = floatArrayOf(9f, 4f, 0f)
                for (i in widths.indices) {
                    val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = widths[i] * d
                        shader = sweep
                        alpha = alphas[i]
                        if (blurs[i] > 0f) maskFilter = BlurMaskFilter(blurs[i] * d, BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.drawRoundRect(rect, radius, radius, s)
                }
            }
            NourWidgetKeys.THEME_EMERALD_ROYAL -> {
                val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.6f * d
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        intArrayOf(Color.parseColor("#E6FBBF24"), Color.parseColor("#6610B981"), Color.parseColor("#33FFFFFF")),
                        null, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, s)
            }
            else -> {
                // حافة زجاجية: لمعة قوية من الأعلى-يسار وخفيفة من الأسفل-يمين
                val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f * d
                    shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        intArrayOf(
                            Color.argb(strong + 50, 255, 255, 255), Color.argb(26, 255, 255, 255),
                            Color.argb(26, 255, 255, 255), Color.argb(strong / 2, 255, 255, 255)
                        ),
                        floatArrayOf(0f, 0.38f, 0.62f, 1f), Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, s)
                // حافة داخلية ثانية للسماكة
                val inner = RectF(rect).apply { inset(1.8f * d, 1.8f * d) }
                val s2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 0.8f * d
                    color = Color.argb(if (palette.isLightSurface) 70 else 34, 255, 255, 255)
                }
                canvas.drawRoundRect(inner, max(radius - 1.8f * d, 2f), max(radius - 1.8f * d, 2f), s2)
            }
        }
    }

    // ------------------------------------------------------------------
    // فاصل زخرفي (خطان ونجمة مركزية)
    // ------------------------------------------------------------------

    fun renderOrnament(context: Context, widthDp: Int, heightDp: Int, color: Int): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1f, 3f)
        val w = (widthDp * density).toInt().coerceIn(120, 720)
        val h = (heightDp * density).toInt().coerceIn(16, 80)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = w / 2f
        val cy = h / 2f
        val r = h * 0.38f

        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, density * 0.9f)
            shader = LinearGradient(
                0f, 0f, cx - r * 1.6f, 0f,
                Color.TRANSPARENT, Color.argb(200, Color.red(color), Color.green(color), Color.blue(color)),
                Shader.TileMode.CLAMP
            )
        }
        c.drawLine(0f, cy, cx - r * 1.6f, cy, line)
        val line2 = Paint(line).apply {
            shader = LinearGradient(
                cx + r * 1.6f, 0f, w.toFloat(), 0f,
                Color.argb(200, Color.red(color), Color.green(color), Color.blue(color)), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        c.drawLine(cx + r * 1.6f, cy, w.toFloat(), cy, line2)

        val star = Path()
        for (rot in intArrayOf(0, 45)) {
            for (k in 0..3) {
                val ang = Math.toRadians(rot + 45.0) + k * PI / 2.0
                val px = cx + (r * cos(ang)).toFloat()
                val py = cy + (r * sin(ang)).toFloat()
                if (k == 0) star.moveTo(px, py) else star.lineTo(px, py)
            }
            star.close()
        }
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1.1f, density)
            this.color = color
        }
        c.drawPath(star, sp)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        c.drawCircle(cx, cy, r * 0.16f, dot)
        return bmp
    }

    // ------------------------------------------------------------------
    // حلقة التقدم (الصلاة القادمة / المسبحة)
    // ------------------------------------------------------------------

    /**
     * حلقة بدرجات لونية مع توهج، ونقاط خرزات اختيارية (للمسبحة).
     * @param progress 0..1
     * @param beads عدد النقاط الصغيرة على الحلقة (0 = بدون)
     */
    fun renderRing(
        context: Context,
        sizeDp: Int,
        progress: Float,
        palette: NourThemePalette,
        beads: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1f, 3f)
        val size = (sizeDp * density).toInt().coerceIn(120, 520)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val d = size / sizeDp.toFloat()
        val stroke = size * 0.085f
        val rect = RectF(stroke * 1.2f, stroke * 1.2f, size - stroke * 1.2f, size - stroke * 1.2f)
        val p = progress.coerceIn(0f, 1f)

        // مسار الحلقة
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(if (palette.isLightSurface) 40 else 46, 255, 255, 255)
            if (palette.isLightSurface) color = Color.argb(34, 15, 23, 42)
        }
        c.drawArc(rect, 0f, 360f, false, track)

        if (beads > 0) {
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(if (palette.isLightSurface) 90 else 80, 255, 255, 255)
                if (palette.isLightSurface) color = Color.argb(70, 15, 23, 42)
            }
            val rr = rect.width() / 2f
            for (i in 0 until beads) {
                val ang = -PI / 2.0 + i * 2.0 * PI / beads
                c.drawCircle(rect.centerX() + (rr * cos(ang)).toFloat(), rect.centerY() + (rr * sin(ang)).toFloat(), stroke * 0.12f, dotPaint)
            }
        }

        if (p > 0.001f) {
            val a1 = palette.accentColor
            val a2 = if (palette.themeId == NourWidgetKeys.THEME_SIRI_GLOW) Color.parseColor("#F472B6") else Color.parseColor("#38BDF8")
            val sweep = SweepGradient(rect.centerX(), rect.centerY(), intArrayOf(a2, a1, a2), floatArrayOf(0f, 0.5f, 1f))
            val m = Matrix().apply { postRotate(-90f, rect.centerX(), rect.centerY()) }
            sweep.setLocalMatrix(m)

            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke * 1.5f
                strokeCap = Paint.Cap.ROUND
                shader = sweep
                alpha = 110
                maskFilter = BlurMaskFilter(stroke * 0.8f, BlurMaskFilter.Blur.NORMAL)
            }
            c.drawArc(rect, -90f, 360f * p, false, glow)

            val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
                shader = sweep
            }
            c.drawArc(rect, -90f, 360f * p, false, arc)

            // نقطة لامعة في رأس القوس
            val ang = -PI / 2.0 + 2.0 * PI * p
            val hx = rect.centerX() + (rect.width() / 2f * cos(ang)).toFloat()
            val hy = rect.centerY() + (rect.height() / 2f * sin(ang)).toFloat()
            val head = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 255, 255, 255) }
            c.drawCircle(hx, hy, stroke * 0.28f, head)
        }
        return bmp
    }
}
