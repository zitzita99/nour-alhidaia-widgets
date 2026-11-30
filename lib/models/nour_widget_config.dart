import 'dart:convert';
import 'package:flutter/material.dart';

/// مفاتيح SharedPreferences المشتركة مع كود Kotlin (NourWidgetKeys.kt).
class NourWidgetPrefKeys {
  NourWidgetPrefKeys._();

  // التخصيص والثيم
  static const String themeId = 'nour_theme_id';
  static const String bgTint = 'nour_bg_tint';
  static const String glassOpacity = 'nour_glass_opacity';
  static const String cornerRadius = 'nour_corner_radius';
  static const String ayahFontSize = 'nour_ayah_font_size';
  static const String fontStyle = 'nour_font_style';

  // إظهار وإخفاء العناصر
  static const String showAyah = 'nour_show_ayah';
  static const String showDhikr = 'nour_show_dhikr';
  static const String showHijri = 'nour_show_hijri';
  static const String showLastRead = 'nour_show_last_read';
  static const String showQuickButtons = 'nour_show_quick_buttons';
  static const String timeFormat = 'nour_time_format';
  static const String showClockDate = 'nour_show_clock_date';
  static const String showClockHijri = 'nour_show_clock_hijri';
  static const String showClockNextPrayer = 'nour_show_clock_next_prayer';
  static const String clockStyle = 'nour_clock_style';
  static const String clockGlassLevel = 'nour_clock_glass_level';
  static const String clockStretch = 'nour_clock_stretch';
  static const String clockWeight = 'nour_clock_weight';
  static const String clockCardless = 'nour_clock_cardless';

  // الجيل الجديد: تصميم iOS 27 / رسم حي / تحديث ذاتي
  static const String showPattern = 'nour_show_pattern';
  static const String digitsStyle = 'nour_digits_style';
  static const String monthStyle = 'nour_month_style';
  static const String hijriAdjust = 'nour_hijri_adjust';
  static const String hijriAfterMaghrib = 'nour_hijri_after_maghrib';
  static const String autoContent = 'nour_auto_content';
  static const String accentOverride = 'nour_accent_override';

  // بيانات JSON ذاتية التحديث (تعمل الودجيتات بها دون فتح التطبيق)
  static const String prayerScheduleJson = 'nour_prayer_schedule_json';
  static const String ayahPoolJson = 'nour_ayah_pool_json';
  static const String dhikrPoolJson = 'nour_dhikr_pool_json';
  static const String syncStamp = 'nour_sync_stamp';

  // بيانات الآية والذكر اليومي
  static const String ayahText = 'nour_ayah_text';
  static const String ayahSurah = 'nour_ayah_surah';
  static const String ayahNumber = 'nour_ayah_number';
  static const String dhikrText = 'nour_dhikr_text';
  static const String dhikrCategory = 'nour_dhikr_category';
  static const String hijriDate = 'nour_hijri_date';
  static const String gregorianDate = 'nour_gregorian_date';
  static const String dayName = 'nour_day_name';
  static const String lastReadLabel = 'nour_last_read_label';

  // بيانات مواقيت الصلاة
  static const String nextPrayerName = 'nour_next_prayer_name';
  static const String nextPrayerTime = 'nour_next_prayer_time';
  static const String nextPrayerRemaining = 'nour_next_prayer_remaining';
  static const String prayerLocation = 'nour_prayer_location';
  static const String prayerFajr = 'nour_prayer_fajr';
  static const String prayerDhuhr = 'nour_prayer_dhuhr';
  static const String prayerAsr = 'nour_prayer_asr';
  static const String prayerMaghrib = 'nour_prayer_maghrib';
  static const String prayerIsha = 'nour_prayer_isha';

  // بيانات متابعة المصحف والورد اليومي
  static const String quranSurah = 'nour_quran_surah';
  static const String quranSurahNumber = 'nour_quran_surah_number';
  static const String quranAyah = 'nour_quran_ayah';
  static const String quranPage = 'nour_quran_page';
  static const String quranJuz = 'nour_quran_juz';
  static const String wirdProgress = 'nour_wird_progress';
  static const String wirdLabel = 'nour_wird_label';

  // بيانات المسبحة السريعة
  static const String tasbihDhikr = 'nour_tasbih_dhikr';
  static const String tasbihCount = 'nour_tasbih_count';
  static const String tasbihTarget = 'nour_tasbih_target';
}

enum NourWidgetTheme {
  liquidGlass('liquid_glass', 'الزجاج السائل', Color(0xFF0D2129), 0.48, Color(0xFF34D399)),
  siriGlow('siri_glow', 'توهج سيري', Color(0xFF11162B), 0.54, Color(0xFFA78BFA)),
  emeraldRoyal('emerald_royal', 'الزمرد الملكي', Color(0xFF06241D), 0.68, Color(0xFFFBBF24)),
  nightGlass('night_glass', 'الزجاج الليلي', Color(0xFF090D16), 0.80, Color(0xFF60A5FA)),
  minimalFrosted('minimal_frosted', 'الضبابي الفاتح', Color(0xFFECFDF5), 0.72, Color(0xFF047857)),
  dynamicSky('dynamic_sky', 'السماء الحية', Color(0xFF101A3A), 0.62, Color(0xFFFFD27F)),
  clearGlass('clear_glass', 'زجاج شفاف (Clear)', Color(0xFF14202B), 0.22, Color(0xFF7CE9C2)),
  tinted('tinted_mono', 'زجاج ملوّن (Tinted)', Color(0xFF0F3D33), 0.70, Color(0xFF6EE7B7));

  const NourWidgetTheme(
    this.id,
    this.labelAr,
    this.defaultTint,
    this.defaultOpacity,
    this.accentColor,
  );

  final String id;
  final String labelAr;
  final Color defaultTint;
  final double defaultOpacity;
  final Color accentColor;

  static NourWidgetTheme fromId(String? id) {
    return NourWidgetTheme.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourWidgetTheme.liquidGlass,
    );
  }
}

enum NourWidgetFontStyle {
  amiri('amiri', 'خط أميري قرآني'),
  clearArabic('clear_arabic', 'عربي واضح'),
  modern('modern', 'خط عصري');

  const NourWidgetFontStyle(this.id, this.labelAr);

  final String id;
  final String labelAr;

  static NourWidgetFontStyle fromId(String? id) {
    return NourWidgetFontStyle.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourWidgetFontStyle.amiri,
    );
  }
}

enum NourTimeFormat {
  h12('12h', '12 ساعة'),
  h24('24h', '24 ساعة'),
  system('system', 'حسب النظام');

  const NourTimeFormat(this.id, this.labelAr);

  final String id;
  final String labelAr;

  static NourTimeFormat fromId(String? id) {
    return NourTimeFormat.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourTimeFormat.h12,
    );
  }
}

enum NourDigitsStyle {
  western('western', 'أرقام غربية 123'),
  eastern('eastern', 'أرقام هندية ١٢٣');

  const NourDigitsStyle(this.id, this.labelAr);

  final String id;
  final String labelAr;

  static NourDigitsStyle fromId(String? id) {
    return NourDigitsStyle.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourDigitsStyle.western,
    );
  }
}

enum NourMonthStyle {
  mashriq('mashriq', 'يناير · فبراير'),
  maghreb('maghreb', 'جانفي · فيفري');

  const NourMonthStyle(this.id, this.labelAr);

  final String id;
  final String labelAr;

  static NourMonthStyle fromId(String? id) {
    return NourMonthStyle.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourMonthStyle.mashriq,
    );
  }
}

enum NourClockDisplayStyle {
  liquidStretched('liquid_stretched', 'زجاج طولي ممدّد'),
  glassCard('glass_card', 'بطاقة زجاجية');

  const NourClockDisplayStyle(this.id, this.labelAr);

  final String id;
  final String labelAr;

  static NourClockDisplayStyle fromId(String? id) {
    return NourClockDisplayStyle.values.firstWhere(
      (e) => e.id == id,
      orElse: () => NourClockDisplayStyle.liquidStretched,
    );
  }
}

class NourWidgetConfig {
  const NourWidgetConfig({
    this.theme = NourWidgetTheme.liquidGlass,
    this.bgTintHex = '#0D2129',
    this.glassOpacity = 0.48,
    this.cornerRadius = 24.0,
    this.ayahFontSize = 18.0,
    this.fontStyle = NourWidgetFontStyle.amiri,
    this.showAyah = true,
    this.showDhikr = true,
    this.showHijri = true,
    this.showLastRead = true,
    this.showQuickButtons = true,
    this.timeFormat = NourTimeFormat.h12,
    this.showClockDate = true,
    this.showClockHijri = true,
    this.showClockNextPrayer = true,
    this.clockStyle = NourClockDisplayStyle.liquidStretched,
    this.clockGlassLevel = 0.24,
    this.clockStretch = 1.9,
    this.clockWeight = 2,
    this.clockCardless = true,
    this.showPattern = true,
    this.digitsStyle = NourDigitsStyle.western,
    this.monthStyle = NourMonthStyle.mashriq,
    this.hijriAdjust = 0,
    this.hijriAfterMaghrib = false,
    this.autoContent = true,
  });

  final NourWidgetTheme theme;
  final String bgTintHex;
  final double glassOpacity;
  final double cornerRadius;
  final double ayahFontSize;
  final NourWidgetFontStyle fontStyle;
  final bool showAyah;
  final bool showDhikr;
  final bool showHijri;
  final bool showLastRead;
  final bool showQuickButtons;
  final NourTimeFormat timeFormat;
  final bool showClockDate;
  final bool showClockHijri;
  final bool showClockNextPrayer;
  final NourClockDisplayStyle clockStyle;
  final double clockGlassLevel;
  final double clockStretch;
  final int clockWeight;
  final bool clockCardless;
  final bool showPattern;
  final NourDigitsStyle digitsStyle;
  final NourMonthStyle monthStyle;
  final int hijriAdjust;
  final bool hijriAfterMaghrib;
  final bool autoContent;

  Color get bgTintColor => _parseHexColor(bgTintHex, theme.defaultTint);

  NourWidgetConfig copyWith({
    NourWidgetTheme? theme,
    String? bgTintHex,
    double? glassOpacity,
    double? cornerRadius,
    double? ayahFontSize,
    NourWidgetFontStyle? fontStyle,
    bool? showAyah,
    bool? showDhikr,
    bool? showHijri,
    bool? showLastRead,
    bool? showQuickButtons,
    NourTimeFormat? timeFormat,
    bool? showClockDate,
    bool? showClockHijri,
    bool? showClockNextPrayer,
    NourClockDisplayStyle? clockStyle,
    double? clockGlassLevel,
    double? clockStretch,
    int? clockWeight,
    bool? clockCardless,
    bool? showPattern,
    NourDigitsStyle? digitsStyle,
    NourMonthStyle? monthStyle,
    int? hijriAdjust,
    bool? hijriAfterMaghrib,
    bool? autoContent,
  }) {
    return NourWidgetConfig(
      theme: theme ?? this.theme,
      bgTintHex: bgTintHex ?? this.bgTintHex,
      glassOpacity: (glassOpacity ?? this.glassOpacity).clamp(0.15, 0.95),
      cornerRadius: (cornerRadius ?? this.cornerRadius).clamp(8.0, 36.0),
      ayahFontSize: (ayahFontSize ?? this.ayahFontSize).clamp(14.0, 28.0),
      fontStyle: fontStyle ?? this.fontStyle,
      showAyah: showAyah ?? this.showAyah,
      showDhikr: showDhikr ?? this.showDhikr,
      showHijri: showHijri ?? this.showHijri,
      showLastRead: showLastRead ?? this.showLastRead,
      showQuickButtons: showQuickButtons ?? this.showQuickButtons,
      timeFormat: timeFormat ?? this.timeFormat,
      showClockDate: showClockDate ?? this.showClockDate,
      showClockHijri: showClockHijri ?? this.showClockHijri,
      showClockNextPrayer: showClockNextPrayer ?? this.showClockNextPrayer,
      clockStyle: clockStyle ?? this.clockStyle,
      clockGlassLevel: (clockGlassLevel ?? this.clockGlassLevel).clamp(0.0, 1.0),
      clockStretch: (clockStretch ?? this.clockStretch).clamp(1.3, 2.3),
      clockWeight: (clockWeight ?? this.clockWeight).clamp(1, 4),
      clockCardless: clockCardless ?? this.clockCardless,
      showPattern: showPattern ?? this.showPattern,
      digitsStyle: digitsStyle ?? this.digitsStyle,
      monthStyle: monthStyle ?? this.monthStyle,
      hijriAdjust: (hijriAdjust ?? this.hijriAdjust).clamp(-2, 2),
      hijriAfterMaghrib: hijriAfterMaghrib ?? this.hijriAfterMaghrib,
      autoContent: autoContent ?? this.autoContent,
    );
  }

  Map<String, dynamic> toJson() => {
        'themeId': theme.id,
        'bgTintHex': bgTintHex,
        'glassOpacity': glassOpacity,
        'cornerRadius': cornerRadius,
        'ayahFontSize': ayahFontSize,
        'fontStyle': fontStyle.id,
        'showAyah': showAyah,
        'showDhikr': showDhikr,
        'showHijri': showHijri,
        'showLastRead': showLastRead,
        'showQuickButtons': showQuickButtons,
        'timeFormat': timeFormat.id,
        'showClockDate': showClockDate,
        'showClockHijri': showClockHijri,
        'showClockNextPrayer': showClockNextPrayer,
        'clockStyle': clockStyle.id,
        'clockGlassLevel': clockGlassLevel,
        'clockStretch': clockStretch,
        'clockWeight': clockWeight,
        'clockCardless': clockCardless,
        'showPattern': showPattern,
        'digitsStyle': digitsStyle.id,
        'monthStyle': monthStyle.id,
        'hijriAdjust': hijriAdjust,
        'hijriAfterMaghrib': hijriAfterMaghrib,
        'autoContent': autoContent,
      };

  factory NourWidgetConfig.fromJson(Map<String, dynamic> json) {
    return NourWidgetConfig(
      theme: NourWidgetTheme.fromId(json['themeId'] as String?),
      bgTintHex: (json['bgTintHex'] as String?) ?? '#0D2129',
      glassOpacity: (json['glassOpacity'] as num?)?.toDouble() ?? 0.48,
      cornerRadius: (json['cornerRadius'] as num?)?.toDouble() ?? 24.0,
      ayahFontSize: (json['ayahFontSize'] as num?)?.toDouble() ?? 18.0,
      fontStyle: NourWidgetFontStyle.fromId(json['fontStyle'] as String?),
      showAyah: (json['showAyah'] as bool?) ?? true,
      showDhikr: (json['showDhikr'] as bool?) ?? true,
      showHijri: (json['showHijri'] as bool?) ?? true,
      showLastRead: (json['showLastRead'] as bool?) ?? true,
      showQuickButtons: (json['showQuickButtons'] as bool?) ?? true,
      timeFormat: NourTimeFormat.fromId(json['timeFormat'] as String?),
      showClockDate: (json['showClockDate'] as bool?) ?? true,
      showClockHijri: (json['showClockHijri'] as bool?) ?? true,
      showClockNextPrayer: (json['showClockNextPrayer'] as bool?) ?? true,
      clockStyle: NourClockDisplayStyle.fromId(json['clockStyle'] as String?),
      clockGlassLevel: (json['clockGlassLevel'] as num?)?.toDouble() ?? 0.24,
      clockStretch: (json['clockStretch'] as num?)?.toDouble() ?? 1.9,
      clockWeight: (json['clockWeight'] as num?)?.toInt() ?? 2,
      clockCardless: (json['clockCardless'] as bool?) ?? true,
      showPattern: (json['showPattern'] as bool?) ?? true,
      digitsStyle: NourDigitsStyle.fromId(json['digitsStyle'] as String?),
      monthStyle: NourMonthStyle.fromId(json['monthStyle'] as String?),
      hijriAdjust: ((json['hijriAdjust'] as num?)?.toInt() ?? 0).clamp(-2, 2),
      hijriAfterMaghrib: (json['hijriAfterMaghrib'] as bool?) ?? false,
      autoContent: (json['autoContent'] as bool?) ?? true,
    );
  }

  String encode() => jsonEncode(toJson());

  static NourWidgetConfig decode(String raw) =>
      NourWidgetConfig.fromJson(jsonDecode(raw) as Map<String, dynamic>);

  static String colorToHex(Color color) {
    final argb = color.toARGB32().toRadixString(16).padLeft(8, '0');
    return '#${argb.substring(2).toUpperCase()}';
  }

  static Color _parseHexColor(String hex, Color fallback) {
    final cleaned = hex.replaceAll('#', '').trim();
    if (cleaned.length != 6 && cleaned.length != 8) return fallback;
    final normalized = cleaned.length == 6 ? 'FF$cleaned' : cleaned;
    final parsed = int.tryParse(normalized, radix: 16);
    return parsed != null ? Color(parsed) : fallback;
  }
}

class NourWidgetContentData {
  const NourWidgetContentData({
    required this.ayahText,
    required this.ayahSurah,
    required this.ayahNumber,
    required this.dhikrText,
    required this.dhikrCategory,
    required this.hijriDate,
    required this.gregorianDate,
    required this.dayName,
    required this.lastReadLabel,
    required this.nextPrayerName,
    required this.nextPrayerTime,
    required this.nextPrayerRemaining,
    required this.prayerLocation,
    required this.fajr,
    required this.dhuhr,
    required this.asr,
    required this.maghrib,
    required this.isha,
    required this.quranSurah,
    required this.quranSurahNumber,
    required this.quranAyah,
    required this.quranPage,
    required this.quranJuz,
    required this.wirdProgress,
    required this.wirdLabel,
    required this.tasbihDhikr,
    required this.tasbihCount,
    required this.tasbihTarget,
  });

  final String ayahText;
  final String ayahSurah;
  final int ayahNumber;
  final String dhikrText;
  final String dhikrCategory;
  final String hijriDate;
  final String gregorianDate;
  final String dayName;
  final String lastReadLabel;
  final String nextPrayerName;
  final String nextPrayerTime;
  final String nextPrayerRemaining;
  final String prayerLocation;
  final String fajr;
  final String dhuhr;
  final String asr;
  final String maghrib;
  final String isha;
  final String quranSurah;
  final int quranSurahNumber;
  final int quranAyah;
  final int quranPage;
  final int quranJuz;
  final int wirdProgress;
  final String wirdLabel;
  final String tasbihDhikr;
  final int tasbihCount;
  final int tasbihTarget;

  factory NourWidgetContentData.sample() {
    return const NourWidgetContentData(
      ayahText: '﴿اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ ۚ مَثَلُ نُورِهِ كَمِشْكَاةٍ فِيهَا مِصْبَاحٌ﴾',
      ayahSurah: 'سورة النور',
      ayahNumber: 35,
      dhikrText: 'أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ',
      dhikrCategory: 'أذكار الصباح',
      hijriDate: '١٩ جمادى الآخرة ١٤٤٨ هـ',
      gregorianDate: '29 نوفمبر 2026',
      dayName: 'الأحد',
      lastReadLabel: 'آخر قراءة: سورة الكهف · آية ٤٦',
      nextPrayerName: 'العصر',
      nextPrayerTime: '03:18 م',
      nextPrayerRemaining: 'متبقي 01:24',
      prayerLocation: 'مكة المكرمة',
      fajr: '05:12',
      dhuhr: '12:14',
      asr: '15:18',
      maghrib: '17:39',
      isha: '19:09',
      quranSurah: 'سورة الكهف',
      quranSurahNumber: 18,
      quranAyah: 46,
      quranPage: 299,
      quranJuz: 15,
      wirdProgress: 68,
      wirdLabel: 'الورد اليومي · 14 / 20 صفحة',
      tasbihDhikr: 'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ',
      tasbihCount: 33,
      tasbihTarget: 100,
    );
  }
}
