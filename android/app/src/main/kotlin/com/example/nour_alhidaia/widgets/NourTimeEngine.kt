package com.example.nour_alhidaia.widgets

import android.content.SharedPreferences
import android.os.Build
import android.os.SystemClock
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

/** مراحل السماء المرتبطة بأوقات الصلاة (تُستخدم لرسم الخلفية الحية). */
enum class NourSky { NIGHT, DAWN, DAY, GOLDEN, SUNSET }

enum class NourEventKey(val nameAr: String, val isPrayer: Boolean) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true)
}

data class NourEvent(val key: NourEventKey, val millis: Long)

data class NourSnapshot(
    val now: Long,
    /** true عندما يوجد جدول مواقيت صالح يغطي الوقت الحالي (يعمل بدون فتح التطبيق). */
    val hasSchedule: Boolean,
    val lastEvent: NourEvent?,
    val previousPrayer: NourEvent?,
    val nextPrayer: NourEvent?,
    val sky: NourSky,
    /** موضع الشمس 0..1 بين الشروق والمغرب (للرسم فقط). */
    val sunProgress: Float,
    /** نسبة الوقت المنقضي بين الصلاة السابقة والقادمة 0..1. */
    val progressToNext: Float,
    /** صلوات اليوم الحالي (الفجر..العشاء) إن وُجدت. */
    val todayPrayers: Map<NourEventKey, Long>
)

data class NourHijri(val year: Int, val month: Int, val day: Int)

data class NourDateStrings(
    val dayName: String,
    val gregorian: String,
    val hijri: String
)

object NourTimeEngine {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private val DAY_NAMES = arrayOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

    private val HIJRI_MONTHS = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val MONTHS_MASHRIQ = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val MONTHS_MAGHREB = arrayOf(
        "جانفي", "فيفري", "مارس", "أفريل", "ماي", "جوان",
        "جويلية", "أوت", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    // ------------------------------------------------------------------
    // جدول المواقيت
    // ------------------------------------------------------------------

    private fun parseEvents(raw: String): List<NourEvent> {
        if (raw.isBlank()) return emptyList()
        return try {
            val days = JSONObject(raw).optJSONArray("days") ?: return emptyList()
            val out = ArrayList<NourEvent>(days.length() * 6)
            for (i in 0 until days.length()) {
                val day = days.optJSONObject(i) ?: continue
                for (key in NourEventKey.values()) {
                    val value = day.optLong(key.name.lowercase(Locale.ROOT), 0L)
                    if (value > 0L) out.add(NourEvent(key, value))
                }
            }
            out.sortBy { it.millis }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun snapshot(prefs: SharedPreferences, now: Long = System.currentTimeMillis()): NourSnapshot {
        val events = parseEvents(prefs.getSafeString(NourWidgetKeys.PRAYER_SCHEDULE_JSON, ""))
        val next = events.firstOrNull { it.key.isPrayer && it.millis > now }
        val last = events.lastOrNull { it.millis <= now }
        val prevPrayer = events.lastOrNull { it.key.isPrayer && it.millis <= now }
        val hasSchedule = next != null

        val sky = if (hasSchedule && last != null) {
            when (last.key) {
                NourEventKey.FAJR -> NourSky.DAWN
                NourEventKey.SUNRISE, NourEventKey.DHUHR -> NourSky.DAY
                NourEventKey.ASR -> NourSky.GOLDEN
                NourEventKey.MAGHRIB -> NourSky.SUNSET
                NourEventKey.ISHA -> NourSky.NIGHT
            }
        } else {
            skyFromHour(now)
        }

        val progress = if (next != null && prevPrayer != null && next.millis > prevPrayer.millis) {
            ((now - prevPrayer.millis).toFloat() / (next.millis - prevPrayer.millis).toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        val today = HashMap<NourEventKey, Long>()
        if (hasSchedule) {
            val dayStart = startOfDay(now)
            val dayEnd = dayStart + DAY_MS
            for (e in events) {
                if (e.millis in dayStart until dayEnd) today[e.key] = e.millis
            }
        }

        return NourSnapshot(
            now = now,
            hasSchedule = hasSchedule,
            lastEvent = last,
            previousPrayer = prevPrayer,
            nextPrayer = next,
            sky = sky,
            sunProgress = sunProgress(events, now, sky),
            progressToNext = progress,
            todayPrayers = today
        )
    }

    /** أقرب لحظة تتغير فيها الحالة (صلاة/شروق) — تستخدمها الجدولة لإيقاظ الودجيتات في الوقت بالضبط. */
    fun nextBoundary(prefs: SharedPreferences, now: Long = System.currentTimeMillis()): Long? {
        val events = parseEvents(prefs.getSafeString(NourWidgetKeys.PRAYER_SCHEDULE_JSON, ""))
        return events.firstOrNull { it.millis > now }?.millis
    }

    private fun sunProgress(events: List<NourEvent>, now: Long, sky: NourSky): Float {
        when (sky) {
            NourSky.DAWN -> return 0.03f
            NourSky.SUNSET -> return 0.97f
            NourSky.NIGHT -> return 0.5f
            else -> Unit
        }
        val sunrise = events.lastOrNull { it.key == NourEventKey.SUNRISE && it.millis <= now }
        val sunset = if (sunrise != null) {
            events.firstOrNull { it.key == NourEventKey.MAGHRIB && it.millis > sunrise.millis }
        } else null
        if (sunrise != null && sunset != null && sunset.millis > sunrise.millis) {
            return ((now - sunrise.millis).toFloat() / (sunset.millis - sunrise.millis).toFloat()).coerceIn(0.05f, 0.95f)
        }
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val hour = c.get(Calendar.HOUR_OF_DAY) + c.get(Calendar.MINUTE) / 60f
        return ((hour - 6f) / 12f).coerceIn(0.05f, 0.95f)
    }

    private fun skyFromHour(now: Long): NourSky {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        return when (c.get(Calendar.HOUR_OF_DAY)) {
            in 4..5 -> NourSky.DAWN
            in 6..14 -> NourSky.DAY
            in 15..17 -> NourSky.GOLDEN
            18, 19 -> NourSky.SUNSET
            else -> NourSky.NIGHT
        }
    }

    fun startOfDay(now: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }

    fun nextMidnight(now: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = startOfDay(now)
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    /** قاعدة Chronometer للعد التنازلي الحي (يتحرك كل ثانية بدون أي تحديث). */
    fun chronometerBase(targetMillis: Long, now: Long = System.currentTimeMillis()): Long {
        return SystemClock.elapsedRealtime() + (targetMillis - now).coerceAtLeast(0L)
    }

    fun remainingText(targetMillis: Long, now: Long, eastern: Boolean): String {
        val totalMin = ((targetMillis - now).coerceAtLeast(0L) / 60_000L).toInt()
        val s = "متبقي %02d:%02d".format(Locale.US, totalMin / 60, totalMin % 60)
        return if (eastern) toEastern(s) else s
    }

    // ------------------------------------------------------------------
    // التواريخ (هجري / ميلادي) — تُحسب داخل الودجت نفسه
    // ------------------------------------------------------------------

    fun dateStrings(prefs: SharedPreferences, snapshot: NourSnapshot): NourDateStrings {
        val now = snapshot.now
        val eastern = prefs.getSafeString(NourWidgetKeys.DIGITS_STYLE, "western") == "eastern"
        val monthStyle = prefs.getSafeString(NourWidgetKeys.MONTH_STYLE, "mashriq")
        val adjust = prefs.getSafeInt(NourWidgetKeys.HIJRI_ADJUST, 0).coerceIn(-2, 2)
        val afterMaghribOption = prefs.getSafeBool(NourWidgetKeys.HIJRI_AFTER_MAGHRIB, false)

        val c = Calendar.getInstance().apply { timeInMillis = now }
        val dayName = DAY_NAMES[c.get(Calendar.DAY_OF_WEEK) - 1]
        val months = if (monthStyle == "maghreb") MONTHS_MAGHREB else MONTHS_MASHRIQ
        val greg = "${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]} ${c.get(Calendar.YEAR)}"

        val maghribToday = snapshot.todayPrayers[NourEventKey.MAGHRIB]
        val passedMaghrib = afterMaghribOption && maghribToday != null && now >= maghribToday
        val h = hijri(now, adjust + if (passedMaghrib) 1 else 0)
        val hijriText = "${h.day} ${HIJRI_MONTHS[(h.month - 1).coerceIn(0, 11)]} ${h.year} هـ"

        return NourDateStrings(
            dayName = dayName,
            gregorian = localizeDigits(greg, eastern),
            hijri = localizeDigits(hijriText, eastern)
        )
    }

    fun hijri(now: Long, offsetDays: Int): NourHijri {
        val shifted = now + offsetDays * DAY_MS
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val cal = android.icu.util.IslamicCalendar()
                cal.setCalendarType(android.icu.util.IslamicCalendar.CalendarType.UMALQURA)
                cal.timeInMillis = shifted
                return NourHijri(
                    cal.get(android.icu.util.Calendar.YEAR),
                    cal.get(android.icu.util.Calendar.MONTH) + 1,
                    cal.get(android.icu.util.Calendar.DAY_OF_MONTH)
                )
            } catch (_: Throwable) {
                // نكمل إلى الخوارزمية الجدولية
            }
        }
        val c = Calendar.getInstance().apply { timeInMillis = shifted }
        return tabularHijri(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    /** خوارزمية الكويت (جدولية) — بديل للأجهزة الأقدم من API 24 (قد تختلف يومًا عن أم القرى). */
    private fun tabularHijri(y: Int, m: Int, d: Int): NourHijri {
        val a = (m - 14) / 12
        val jd = (1461 * (y + 4800 + a)) / 4 +
            (367 * (m - 2 - 12 * a)) / 12 -
            (3 * ((y + 4900 + a) / 100)) / 4 + d - 32075
        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * l) / 709
        val day = l - (709 * month) / 24
        val year = 30 * n + j - 30
        return NourHijri(year, month, day)
    }

    // ------------------------------------------------------------------
    // تنسيق الوقت والأرقام
    // ------------------------------------------------------------------

    fun formatClock(millis: Long, use24h: Boolean, eastern: Boolean): String {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        val h24 = c.get(Calendar.HOUR_OF_DAY)
        val min = c.get(Calendar.MINUTE)
        val text = if (use24h) {
            "%02d:%02d".format(Locale.US, h24, min)
        } else {
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            "%02d:%02d %s".format(Locale.US, h12, min, if (h24 < 12) "ص" else "م")
        }
        return localizeDigits(text, eastern)
    }

    fun localizeDigits(text: String, eastern: Boolean): String {
        return if (eastern) toEastern(text) else toWestern(text)
    }

    fun toEastern(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) sb.append(if (ch in '0'..'9') ('٠' + (ch - '0')) else ch)
        return sb.toString()
    }

    fun toWestern(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(
                when (ch) {
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    else -> ch
                }
            )
        }
        return sb.toString()
    }
}
