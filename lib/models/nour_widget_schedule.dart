import 'dart:convert';

/// مواقيت يوم واحد. تُمرَّر كلها كـ DateTime محلي ثم تُحوَّل إلى millisSinceEpoch
/// فلا تتأثر الودجيتات بالمنطقة الزمنية ولا بتغيير التوقيت الصيفي.
class NourPrayerDay {
  const NourPrayerDay({
    required this.fajr,
    required this.sunrise,
    required this.dhuhr,
    required this.asr,
    required this.maghrib,
    required this.isha,
  });

  final DateTime fajr;
  final DateTime sunrise;
  final DateTime dhuhr;
  final DateTime asr;
  final DateTime maghrib;
  final DateTime isha;

  Map<String, dynamic> toJson() => {
        'fajr': fajr.millisecondsSinceEpoch,
        'sunrise': sunrise.millisecondsSinceEpoch,
        'dhuhr': dhuhr.millisecondsSinceEpoch,
        'asr': asr.millisecondsSinceEpoch,
        'maghrib': maghrib.millisecondsSinceEpoch,
        'isha': isha.millisecondsSinceEpoch,
      };
}

class NourScheduleCodec {
  NourScheduleCodec._();

  /// يرمّز قائمة أيام إلى JSON تقرؤه الودجيتات مباشرة.
  /// الأفضل إرسال: الأمس + اليوم + 7 أيام قادمة على الأقل.
  static String encode(List<NourPrayerDay> days) {
    return jsonEncode({
      'v': 1,
      'days': days.map((d) => d.toJson()).toList(),
    });
  }
}

/// آية في مخزون التدوير اليومي.
class NourAyahItem {
  const NourAyahItem({required this.text, required this.surah, required this.ayah});

  final String text;
  final String surah;
  final int ayah;

  Map<String, dynamic> toJson() => {'text': text, 'surah': surah, 'ayah': ayah};
}

/// ذكر في مخزون التدوير. slot: morning | evening | sleep | general
class NourDhikrItem {
  const NourDhikrItem({
    required this.text,
    required this.slot,
    this.category,
    this.repeat = 1,
  });

  final String text;
  final String slot;
  final String? category;
  final int repeat;

  Map<String, dynamic> toJson() => {
        'text': text,
        'slot': slot,
        if (category != null) 'category': category,
        'repeat': repeat,
      };
}
