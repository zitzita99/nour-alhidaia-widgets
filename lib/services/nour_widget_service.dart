import 'package:home_widget/home_widget.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'dart:convert';
import '../data/nour_widget_seed_content.dart';
import '../models/nour_widget_config.dart';
import '../models/nour_widget_schedule.dart';

class NourWidgetService {
  NourWidgetService._();

  static const String _localConfigCacheKey = 'nour_widget_config_json_v1';

  /// أسماء مزودي أندرويد الكاملة (FQCN) في حزمة com.example.nour_alhidaia.widgets
  static const List<String> androidWidgetProviders = [
    'com.example.nour_alhidaia.widgets.NourDailyAyahDhikrWidgetProvider',
    'com.example.nour_alhidaia.widgets.NourTallGlassClockWidgetProvider',
    'com.example.nour_alhidaia.widgets.NourPrayerTimesWidgetProvider',
    'com.example.nour_alhidaia.widgets.NourPrayerRingWidgetProvider',
    'com.example.nour_alhidaia.widgets.NourQuranResumeWidgetProvider',
    'com.example.nour_alhidaia.widgets.NourTasbihQuickWidgetProvider',
  ];

  /// تحميل إعدادات التخصيص المحفوظة محلياً
  static Future<NourWidgetConfig> loadConfig() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_localConfigCacheKey);
    if (raw != null && raw.isNotEmpty) {
      try {
        return NourWidgetConfig.decode(raw);
      } catch (_) {
        return const NourWidgetConfig();
      }
    }
    return const NourWidgetConfig();
  }

  /// حفظ وتطبيق التخصيص على جميع ودجيتات الشاشة الرئيسية فوراً
  static Future<void> saveAndApplyConfig(NourWidgetConfig config) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_localConfigCacheKey, config.encode());

    await Future.wait([
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.themeId, config.theme.id),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.bgTint, config.bgTintHex),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.glassOpacity,
        config.glassOpacity.toStringAsFixed(2),
      ),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.cornerRadius,
        config.cornerRadius.toStringAsFixed(1),
      ),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.ayahFontSize,
        config.ayahFontSize.toStringAsFixed(1),
      ),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.fontStyle, config.fontStyle.id),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showAyah, config.showAyah),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showDhikr, config.showDhikr),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showHijri, config.showHijri),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showLastRead, config.showLastRead),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showQuickButtons, config.showQuickButtons),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.timeFormat, config.timeFormat.id),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showClockDate, config.showClockDate),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showClockHijri, config.showClockHijri),
      HomeWidget.saveWidgetData<bool>(
        NourWidgetPrefKeys.showClockNextPrayer,
        config.showClockNextPrayer,
      ),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.clockStyle, config.clockStyle.id),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.clockGlassLevel,
        config.clockGlassLevel.toStringAsFixed(2),
      ),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.clockStretch,
        config.clockStretch.toStringAsFixed(2),
      ),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.clockWeight, config.clockWeight),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.clockCardless, config.clockCardless),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.showPattern, config.showPattern),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.digitsStyle, config.digitsStyle.id),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.monthStyle, config.monthStyle.id),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.hijriAdjust, config.hijriAdjust),
      HomeWidget.saveWidgetData<bool>(
        NourWidgetPrefKeys.hijriAfterMaghrib,
        config.hijriAfterMaghrib,
      ),
      HomeWidget.saveWidgetData<bool>(NourWidgetPrefKeys.autoContent, config.autoContent),
    ]);

    await refreshAllWidgets();
  }

  /// تحديث محتوى جميع الودجيتات (الآية، الأذكار، المواقيت، آخر قراءة، المسبحة)
  static Future<void> syncWidgetContent(NourWidgetContentData data) async {
    await Future.wait([
      // ودجت الآية والذكر اليومي
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.ayahText, data.ayahText),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.ayahSurah, data.ayahSurah),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.ayahNumber, data.ayahNumber),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.dhikrText, data.dhikrText),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.dhikrCategory, data.dhikrCategory),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.hijriDate, data.hijriDate),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.gregorianDate, data.gregorianDate),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.dayName, data.dayName),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.lastReadLabel, data.lastReadLabel),

      // ودجت مواقيت الصلاة
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.nextPrayerName, data.nextPrayerName),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.nextPrayerTime, data.nextPrayerTime),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.nextPrayerRemaining,
        data.nextPrayerRemaining,
      ),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerLocation, data.prayerLocation),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerFajr, data.fajr),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerDhuhr, data.dhuhr),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerAsr, data.asr),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerMaghrib, data.maghrib),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.prayerIsha, data.isha),

      // ودجت متابعة المصحف
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.quranSurah, data.quranSurah),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.quranSurahNumber, data.quranSurahNumber),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.quranAyah, data.quranAyah),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.quranPage, data.quranPage),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.quranJuz, data.quranJuz),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.wirdProgress, data.wirdProgress),
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.wirdLabel, data.wirdLabel),

      // ودجت المسبحة
      HomeWidget.saveWidgetData<String>(NourWidgetPrefKeys.tasbihDhikr, data.tasbihDhikr),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.tasbihCount, data.tasbihCount),
      HomeWidget.saveWidgetData<int>(NourWidgetPrefKeys.tasbihTarget, data.tasbihTarget),
    ]);

    await refreshAllWidgets();
  }

  /// يرسل جدول المواقيت (الأمس + اليوم + 7 أيام على الأقل) ليعمل كل شيء داخل الودجت بدون فتح التطبيق:
  /// العدّ التنازلي، تبديل الصلاة القادمة، السماء الحية، التاريخ الهجري، وتدوير الذكر.
  static Future<void> syncPrayerSchedule(List<NourPrayerDay> days) async {
    if (days.isEmpty) return;
    await HomeWidget.saveWidgetData<String>(
      NourWidgetPrefKeys.prayerScheduleJson,
      NourScheduleCodec.encode(days),
    );
    await HomeWidget.saveWidgetData<String>(
      NourWidgetPrefKeys.syncStamp,
      DateTime.now().toIso8601String(),
    );
    await refreshAllWidgets();
  }

  /// يرسل مخزون الآيات والأذكار للتدوير الذاتي (آية جديدة كل يوم، وذكر حسب الوقت).
  /// مرّر قوائمك من قاعدة بيانات المصحف/الأذكار؛ وإن تركتها فارغة يُستعمل المخزون الأولي.
  static Future<void> syncContentPools({
    List<NourAyahItem>? ayahs,
    List<NourDhikrItem>? adhkar,
  }) async {
    final ayahList = (ayahs == null || ayahs.isEmpty) ? NourWidgetSeedContent.ayahs : ayahs;
    final dhikrList = (adhkar == null || adhkar.isEmpty) ? NourWidgetSeedContent.adhkar : adhkar;
    await Future.wait([
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.ayahPoolJson,
        jsonEncode(ayahList.map((e) => e.toJson()).toList()),
      ),
      HomeWidget.saveWidgetData<String>(
        NourWidgetPrefKeys.dhikrPoolJson,
        jsonEncode(dhikrList.map((e) => e.toJson()).toList()),
      ),
    ]);
    await refreshAllWidgets();
  }

  /// قراءة عداد المسبحة الحالي من الودجت (في حال تم التسبيح من الشاشة الرئيسية)
  static Future<int> readNativeTasbihCount({int fallback = 0}) async {
    final count = await HomeWidget.getWidgetData<int>(
      NourWidgetPrefKeys.tasbihCount,
      defaultValue: fallback,
    );
    return count ?? fallback;
  }

  /// إرسال إشارة التحديث لجميع الودجيتات الخمسة
  static Future<void> refreshAllWidgets() async {
    for (final provider in androidWidgetProviders) {
      await HomeWidget.updateWidget(qualifiedAndroidName: provider);
    }
  }
}
