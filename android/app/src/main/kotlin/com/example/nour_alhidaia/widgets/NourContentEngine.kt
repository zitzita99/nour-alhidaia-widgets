package com.example.nour_alhidaia.widgets

import android.content.SharedPreferences
import org.json.JSONArray
import java.util.Calendar

data class NourAyah(val text: String, val surah: String, val number: Int)

data class NourDhikr(val text: String, val category: String, val repeat: Int)

/**
 * يختار الآية والذكر تلقائيًا داخل الودجت نفسه:
 *  - الآية: تتغير كل يوم (حسب ترتيب اليوم في السنة) من مخزون JSON يرسله Flutter.
 *  - الذكر: يتبدل حسب وقت اليوم (صباح / مساء / نوم / عام) ويتدوّر كل 3 ساعات.
 * إذا لم يُرسل التطبيق مخزونًا، تُستعمل القيم الثابتة القديمة كما هي (توافق رجعي).
 */
object NourContentEngine {

    private const val ROTATE_MS = 3L * 60L * 60L * 1000L

    fun pickAyah(prefs: SharedPreferences, now: Long): NourAyah {
        val fallback = NourAyah(
            text = prefs.getSafeString(
                NourWidgetKeys.AYAH_TEXT,
                "﴿اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ ۚ مَثَلُ نُورِهِ كَمِشْكَاةٍ فِيهَا مِصْبَاحٌ﴾"
            ),
            surah = prefs.getSafeString(NourWidgetKeys.AYAH_SURAH, "سورة النور"),
            number = prefs.getSafeInt(NourWidgetKeys.AYAH_NUMBER, 35)
        )
        if (!prefs.getSafeBool(NourWidgetKeys.AUTO_CONTENT, true)) return fallback

        val pool = readArray(prefs.getSafeString(NourWidgetKeys.AYAH_POOL_JSON, ""))
        if (pool == null || pool.length() == 0) return fallback

        val c = Calendar.getInstance().apply { timeInMillis = now }
        val dayIndex = c.get(Calendar.YEAR) * 366 + c.get(Calendar.DAY_OF_YEAR)
        val item = pool.optJSONObject(posMod(dayIndex, pool.length())) ?: return fallback
        val text = item.optString("text", "")
        if (text.isBlank()) return fallback
        return NourAyah(
            text = text,
            surah = item.optString("surah", fallback.surah),
            number = item.optInt("ayah", fallback.number)
        )
    }

    fun pickDhikr(prefs: SharedPreferences, snapshot: NourSnapshot): NourDhikr {
        val fallback = NourDhikr(
            text = prefs.getSafeString(
                NourWidgetKeys.DHIKR_TEXT,
                "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ"
            ),
            category = prefs.getSafeString(NourWidgetKeys.DHIKR_CATEGORY, "أذكار الصباح"),
            repeat = 1
        )
        if (!prefs.getSafeBool(NourWidgetKeys.AUTO_CONTENT, true)) return fallback

        val pool = readArray(prefs.getSafeString(NourWidgetKeys.DHIKR_POOL_JSON, ""))
        if (pool == null || pool.length() == 0) return fallback

        val slot = currentSlot(snapshot)
        val matching = ArrayList<org.json.JSONObject>()
        for (i in 0 until pool.length()) {
            val o = pool.optJSONObject(i) ?: continue
            if (o.optString("slot", "general") == slot && o.optString("text", "").isNotBlank()) matching.add(o)
        }
        val source: List<org.json.JSONObject> = if (matching.isNotEmpty()) matching else {
            val all = ArrayList<org.json.JSONObject>()
            for (i in 0 until pool.length()) pool.optJSONObject(i)?.let { all.add(it) }
            all
        }
        if (source.isEmpty()) return fallback

        val bucket = (snapshot.now / ROTATE_MS).toInt()
        val item = source[posMod(bucket, source.size)]
        return NourDhikr(
            text = item.optString("text", fallback.text),
            category = item.optString("category", categoryFor(slot)),
            repeat = item.optInt("repeat", 1).coerceAtLeast(1)
        )
    }

    /** يحدد خانة الذكر الحالية اعتمادًا على آخر حدث (فجر/عصر/عشاء...) أو على الساعة عند غياب الجدول. */
    fun currentSlot(snapshot: NourSnapshot): String {
        val last = snapshot.lastEvent
        if (snapshot.hasSchedule && last != null) {
            return when (last.key) {
                NourEventKey.FAJR, NourEventKey.SUNRISE -> "morning"
                NourEventKey.DHUHR -> "general"
                NourEventKey.ASR, NourEventKey.MAGHRIB -> "evening"
                NourEventKey.ISHA -> "sleep"
            }
        }
        val hour = Calendar.getInstance().apply { timeInMillis = snapshot.now }.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..10 -> "morning"
            in 11..14 -> "general"
            in 15..20 -> "evening"
            else -> "sleep"
        }
    }

    fun categoryFor(slot: String): String = when (slot) {
        "morning" -> "أذكار الصباح"
        "evening" -> "أذكار المساء"
        "sleep" -> "أذكار النوم"
        else -> "ذكر"
    }

    // Math.floorMod يتطلب API 24؛ هذه النسخة تعمل على كل الإصدارات
    private fun posMod(a: Int, n: Int): Int = ((a % n) + n) % n

    private fun readArray(raw: String): JSONArray? {
        if (raw.isBlank()) return null
        return try {
            JSONArray(raw)
        } catch (_: Exception) {
            null
        }
    }
}
