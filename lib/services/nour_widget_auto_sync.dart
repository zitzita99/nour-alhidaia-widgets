import 'dart:async';
import 'package:flutter/widgets.dart';
import '../models/nour_widget_config.dart';
import '../models/nour_widget_schedule.dart';
import 'nour_widget_service.dart';

/// يضمن بقاء الودجيتات حيّة: يرسل جدول المواقيت والمخزون عند فتح التطبيق وعند العودة إليه
/// وكل 6 ساعات أثناء بقائه في الذاكرة. الودجيتات نفسها تكمل بعد ذلك بدون التطبيق
/// (المواقيت تكفي عدة أيام، والتاريخ الهجري والآية تُحسب داخل الودجت).
class NourWidgetAutoSync with WidgetsBindingObserver {
  NourWidgetAutoSync._();

  static final NourWidgetAutoSync instance = NourWidgetAutoSync._();

  Future<List<NourPrayerDay>> Function()? _scheduleBuilder;
  Future<NourWidgetContentData> Function()? _contentBuilder;
  Timer? _timer;
  bool _started = false;

  /// [scheduleBuilder]: ارجع من نظام المواقيت لديك: الأمس + اليوم + 7 أيام (يُفضَّل 10).
  /// [contentBuilder]: اختياري، لمزامنة الموقع/آخر قراءة/المسبحة/الورد.
  Future<void> start({
    required Future<List<NourPrayerDay>> Function() scheduleBuilder,
    Future<NourWidgetContentData> Function()? contentBuilder,
  }) async {
    _scheduleBuilder = scheduleBuilder;
    _contentBuilder = contentBuilder;
    if (!_started) {
      _started = true;
      WidgetsBinding.instance.addObserver(this);
      _timer = Timer.periodic(const Duration(hours: 6), (_) => runOnce());
    }
    await runOnce();
  }

  Future<void> stop() async {
    if (!_started) return;
    _started = false;
    WidgetsBinding.instance.removeObserver(this);
    _timer?.cancel();
    _timer = null;
  }

  /// قابلة للاستدعاء أيضًا من مهمة خلفية (مثلًا workmanager) لتجديد الجدول يوميًا.
  Future<void> runOnce() async {
    try {
      final contentBuilder = _contentBuilder;
      if (contentBuilder != null) {
        await NourWidgetService.syncWidgetContent(await contentBuilder());
      }
      await NourWidgetService.syncContentPools();
      final builder = _scheduleBuilder;
      if (builder != null) {
        await NourWidgetService.syncPrayerSchedule(await builder());
      }
      final config = await NourWidgetService.loadConfig();
      await NourWidgetService.saveAndApplyConfig(config);
    } catch (e) {
      debugPrint('NourWidgetAutoSync error: $e');
    }
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      runOnce();
    }
  }
}
