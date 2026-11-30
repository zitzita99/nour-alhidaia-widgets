import 'dart:async';
import 'package:flutter/foundation.dart';
import 'package:home_widget/home_widget.dart';

/// الروابط العميقة المطابقة لكود Kotlin (NourWidgetKeys.URI_*).
class NourWidgetDeepLinks {
  NourWidgetDeepLinks._();

  static const String scheme = 'nouralhidaia';
  static const String home = 'nouralhidaia://home';
  static const String quranResume = 'nouralhidaia://quran/resume';
  static const String adhkar = 'nouralhidaia://adhkar';
  static const String prayers = 'nouralhidaia://prayers';
  static const String qibla = 'nouralhidaia://qibla';
  static const String tasbih = 'nouralhidaia://tasbih';
}

enum NourWidgetTargetScreen {
  home,
  quranResume,
  adhkar,
  prayers,
  qibla,
  tasbih,
}

class NourWidgetNavigationEvent {
  const NourWidgetNavigationEvent({
    required this.screen,
    required this.rawUri,
    this.surahNumber,
    this.ayahNumber,
  });

  final NourWidgetTargetScreen screen;
  final Uri rawUri;
  final int? surahNumber;
  final int? ayahNumber;
}

class NourWidgetDeepLinkHandler {
  NourWidgetDeepLinkHandler._();

  static StreamSubscription<Uri?>? _subscription;

  static NourWidgetNavigationEvent? parseUri(Uri? uri) {
    if (uri == null || uri.scheme != NourWidgetDeepLinks.scheme) return null;

    final host = uri.host;
    final path = uri.path;

    if (host == 'quran' && path.startsWith('/resume')) {
      return NourWidgetNavigationEvent(
        screen: NourWidgetTargetScreen.quranResume,
        rawUri: uri,
        surahNumber: int.tryParse(uri.queryParameters['surah'] ?? ''),
        ayahNumber: int.tryParse(uri.queryParameters['ayah'] ?? ''),
      );
    }

    switch (host) {
      case 'adhkar':
        return NourWidgetNavigationEvent(screen: NourWidgetTargetScreen.adhkar, rawUri: uri);
      case 'prayers':
        return NourWidgetNavigationEvent(screen: NourWidgetTargetScreen.prayers, rawUri: uri);
      case 'qibla':
        return NourWidgetNavigationEvent(screen: NourWidgetTargetScreen.qibla, rawUri: uri);
      case 'tasbih':
        return NourWidgetNavigationEvent(screen: NourWidgetTargetScreen.tasbih, rawUri: uri);
      case 'home':
      default:
        return NourWidgetNavigationEvent(screen: NourWidgetTargetScreen.home, rawUri: uri);
    }
  }

  static Future<void> initialize(
    void Function(NourWidgetNavigationEvent event) onNavigate,
  ) async {
    try {
      final initialUri = await HomeWidget.initiallyLaunchedFromHomeWidget();
      final initialEvent = parseUri(initialUri);
      if (initialEvent != null) {
        onNavigate(initialEvent);
      }

      await _subscription?.cancel();
      _subscription = HomeWidget.widgetClicked.listen((Uri? uri) {
        final event = parseUri(uri);
        if (event != null) {
          onNavigate(event);
        }
      });
    } catch (e) {
      debugPrint('NourWidgetDeepLinkHandler error: $e');
    }
  }

  static Future<void> dispose() async {
    await _subscription?.cancel();
    _subscription = null;
  }
}
