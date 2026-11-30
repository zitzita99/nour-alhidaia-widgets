package com.example.nour_alhidaia.widgets

import android.content.SharedPreferences

/**
 * ثوابت المفاتيح المشتركة بين Flutter (home_widget) و Android AppWidgetProviders.
 * يجب أن تطابق هذه المفاتيح ملف lib/models/nour_widget_config.dart بدقة.
 */
object NourWidgetKeys {
    // مفاتيح التخصيص والمظهر
    const val THEME_ID = "nour_theme_id"
    const val BG_TINT = "nour_bg_tint"
    const val GLASS_OPACITY = "nour_glass_opacity"
    const val CORNER_RADIUS = "nour_corner_radius"
    const val AYAH_FONT_SIZE = "nour_ayah_font_size"
    const val FONT_STYLE = "nour_font_style"

    // مفاتيح إظهار وإخفاء العناصر
    const val SHOW_AYAH = "nour_show_ayah"
    const val SHOW_DHIKR = "nour_show_dhikr"
    const val SHOW_HIJRI = "nour_show_hijri"
    const val SHOW_LAST_READ = "nour_show_last_read"
    const val SHOW_QUICK_BUTTONS = "nour_show_quick_buttons"
    const val TIME_FORMAT = "nour_time_format"
    const val SHOW_CLOCK_DATE = "nour_show_clock_date"
    const val SHOW_CLOCK_HIJRI = "nour_show_clock_hijri"
    const val SHOW_CLOCK_NEXT_PRAYER = "nour_show_clock_next_prayer"
    const val CLOCK_STYLE = "nour_clock_style"
    const val CLOCK_GLASS_LEVEL = "nour_clock_glass_level"
    const val CLOCK_STRETCH = "nour_clock_stretch"
    const val CLOCK_WEIGHT = "nour_clock_weight"
    const val CLOCK_CARDLESS = "nour_clock_cardless"

    // خيارات الجيل الجديد (تصميم iOS 27 / الرسم الحي / التحديث الذاتي)
    const val SHOW_PATTERN = "nour_show_pattern"            // زخرفة هندسية إسلامية خفيفة
    const val DIGITS_STYLE = "nour_digits_style"            // western | eastern
    const val MONTH_STYLE = "nour_month_style"              // mashriq | maghreb
    const val HIJRI_ADJUST = "nour_hijri_adjust"            // -2..+2 يوم (رؤية الهلال)
    const val HIJRI_AFTER_MAGHRIB = "nour_hijri_after_maghrib"
    const val AUTO_CONTENT = "nour_auto_content"            // تدوير الآية/الذكر تلقائيًا من المخزون
    const val ACCENT_OVERRIDE = "nour_accent_override"      // لون تمييز اختياري (#RRGGBB) أو فارغ

    // بيانات ودجت الآية والذكر اليومي
    const val AYAH_TEXT = "nour_ayah_text"
    const val AYAH_SURAH = "nour_ayah_surah"
    const val AYAH_NUMBER = "nour_ayah_number"
    const val DHIKR_TEXT = "nour_dhikr_text"
    const val DHIKR_CATEGORY = "nour_dhikr_category"
    const val HIJRI_DATE = "nour_hijri_date"
    const val GREGORIAN_DATE = "nour_gregorian_date"
    const val DAY_NAME = "nour_day_name"
    const val LAST_READ_LABEL = "nour_last_read_label"

    // بيانات ذاتية التحديث (JSON) — يملؤها Flutter مرة وتعمل الودجيتات بدون فتح التطبيق
    const val PRAYER_SCHEDULE_JSON = "nour_prayer_schedule_json"
    const val AYAH_POOL_JSON = "nour_ayah_pool_json"
    const val DHIKR_POOL_JSON = "nour_dhikr_pool_json"
    const val SYNC_STAMP = "nour_sync_stamp"

    // بيانات ودجت مواقيت الصلاة
    const val NEXT_PRAYER_NAME = "nour_next_prayer_name"
    const val NEXT_PRAYER_TIME = "nour_next_prayer_time"
    const val NEXT_PRAYER_REMAINING = "nour_next_prayer_remaining"
    const val PRAYER_LOCATION = "nour_prayer_location"
    const val PRAYER_FAJR = "nour_prayer_fajr"
    const val PRAYER_DHUHR = "nour_prayer_dhuhr"
    const val PRAYER_ASR = "nour_prayer_asr"
    const val PRAYER_MAGHRIB = "nour_prayer_maghrib"
    const val PRAYER_ISHA = "nour_prayer_isha"

    // بيانات ودجت متابعة المصحف والورد اليومي
    const val QURAN_SURAH = "nour_quran_surah"
    const val QURAN_SURAH_NUMBER = "nour_quran_surah_number"
    const val QURAN_AYAH = "nour_quran_ayah"
    const val QURAN_PAGE = "nour_quran_page"
    const val QURAN_JUZ = "nour_quran_juz"
    const val WIRD_PROGRESS = "nour_wird_progress"
    const val WIRD_LABEL = "nour_wird_label"

    // بيانات ودجت المسبحة السريعة
    const val TASBIH_DHIKR = "nour_tasbih_dhikr"
    const val TASBIH_COUNT = "nour_tasbih_count"
    const val TASBIH_TARGET = "nour_tasbih_target"

    // قيم الثيمات المدعومة
    const val THEME_LIQUID_GLASS = "liquid_glass"
    const val THEME_SIRI_GLOW = "siri_glow"
    const val THEME_EMERALD_ROYAL = "emerald_royal"
    const val THEME_NIGHT_GLASS = "night_glass"
    const val THEME_MINIMAL_FROSTED = "minimal_frosted"
    const val THEME_DYNAMIC_SKY = "dynamic_sky"    // سماء تتبدل مع الفجر/الظهر/العصر/المغرب/العشاء
    const val THEME_CLEAR_GLASS = "clear_glass"    // زجاج شفاف كامل (Clear)
    const val THEME_TINTED = "tinted_mono"         // زجاج ملوّن أحادي (Tinted)

    // الروابط العميقة (Deep Links)
    const val URI_HOME = "nouralhidaia://home"
    const val URI_QURAN_RESUME = "nouralhidaia://quran/resume"
    const val URI_ADHKAR = "nouralhidaia://adhkar"
    const val URI_PRAYERS = "nouralhidaia://prayers"
    const val URI_QIBLA = "nouralhidaia://qibla"
    const val URI_TASBIH = "nouralhidaia://tasbih"
}

fun SharedPreferences.getSafeString(key: String, defaultValue: String): String {
    val raw = all[key] ?: return defaultValue
    return raw.toString().ifBlank { defaultValue }
}

fun SharedPreferences.getSafeInt(key: String, defaultValue: Int): Int {
    val raw = all[key] ?: return defaultValue
    return when (raw) {
        is Int -> raw
        is Long -> raw.toInt()
        is Float -> raw.toInt()
        is Double -> raw.toInt()
        is String -> raw.toIntOrNull() ?: raw.toDoubleOrNull()?.toInt() ?: defaultValue
        else -> defaultValue
    }
}

fun SharedPreferences.getSafeDouble(key: String, defaultValue: Double): Double {
    val raw = all[key] ?: return defaultValue
    return when (raw) {
        is Double -> raw
        is Float -> raw.toDouble()
        is Int -> raw.toDouble()
        is Long -> {
            // home_widget قد يخزن Double كـ raw long bits
            val decoded = java.lang.Double.longBitsToDouble(raw)
            if (decoded.isNaN() || decoded.isInfinite() || decoded < -10000.0 || decoded > 10000.0) {
                raw.toDouble()
            } else {
                decoded
            }
        }
        is String -> raw.toDoubleOrNull() ?: defaultValue
        else -> defaultValue
    }
}

fun SharedPreferences.getSafeBool(key: String, defaultValue: Boolean): Boolean {
    val raw = all[key] ?: return defaultValue
    return when (raw) {
        is Boolean -> raw
        is Int -> raw != 0
        is String -> raw.equals("true", ignoreCase = true) || raw == "1"
        else -> defaultValue
    }
}
