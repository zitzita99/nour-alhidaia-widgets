import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../models/nour_widget_config.dart';
import 'nour_widget_art_painter.dart';

Color _primaryText(NourWidgetConfig c) {
  final light = c.theme == NourWidgetTheme.minimalFrosted ||
      ((c.theme == NourWidgetTheme.liquidGlass || c.theme == NourWidgetTheme.tinted) &&
          c.bgTintColor.computeLuminance() > 0.55);
  return light ? const Color(0xFF0F172A) : Colors.white;
}

Color _secondaryText(NourWidgetConfig c) {
  final light = _primaryText(c) == const Color(0xFF0F172A);
  return light ? const Color(0xFF334155) : const Color(0xFFD5DEEC);
}

Color _accent(NourWidgetConfig c, NourPreviewSky sky) {
  if (c.theme == NourWidgetTheme.dynamicSky) {
    switch (sky) {
      case NourPreviewSky.dawn:
        return const Color(0xFFFFC8A2);
      case NourPreviewSky.day:
        return const Color(0xFFFFF1B8);
      case NourPreviewSky.golden:
        return const Color(0xFFFFE3A3);
      case NourPreviewSky.sunset:
        return const Color(0xFFFFC19A);
      case NourPreviewSky.night:
        return const Color(0xFFBFD4FF);
    }
  }
  return c.theme.accentColor;
}

/// معاينة ودجت «الآية والذكر» داخل التطبيق، مطابقة لرسم الودجت الأصلي.
class NourWidgetPreviewCard extends StatelessWidget {
  const NourWidgetPreviewCard({
    super.key,
    required this.config,
    required this.data,
    this.sky,
  });

  final NourWidgetConfig config;
  final NourWidgetContentData data;

  /// اتركه null ليتبع وقت الجهاز الحالي، أو مرّر مرحلة محددة لمعاينتها.
  final NourPreviewSky? sky;

  @override
  Widget build(BuildContext context) {
    final now = DateTime.now();
    final currentSky = sky ?? nourSkyForHour(now.hour);
    final primary = _primaryText(config);
    final secondary = _secondaryText(config);
    final accent = _accent(config, currentSky);
    final chip = Colors.white.withValues(alpha: primary == Colors.white ? 0.14 : 0.55);

    return Directionality(
      textDirection: TextDirection.rtl,
      child: CustomPaint(
        painter: NourWidgetArtPainter(
          config: config,
          sky: currentSky,
          minuteOfDay: now.hour * 60 + now.minute,
        ),
        child: Padding(
          padding: const EdgeInsets.all(18),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            mainAxisSize: MainAxisSize.min,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  if (config.showHijri)
                    Text(data.hijriDate, style: TextStyle(color: secondary, fontSize: 11))
                  else
                    const SizedBox.shrink(),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 3),
                    decoration: BoxDecoration(color: chip, borderRadius: BorderRadius.circular(10)),
                    child: Text(
                      '${data.ayahSurah} · آية ${data.ayahNumber}',
                      style: TextStyle(color: accent, fontSize: 11, fontWeight: FontWeight.w700),
                    ),
                  ),
                ],
              ),
              if (config.showAyah) ...[
                const SizedBox(height: 10),
                Text(
                  data.ayahText,
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    color: primary,
                    fontSize: config.ayahFontSize,
                    height: 1.55,
                    fontFamily: config.fontStyle == NourWidgetFontStyle.amiri ? 'AmiriQuran' : null,
                    shadows: const [Shadow(color: Color(0x44000000), blurRadius: 3, offset: Offset(0, 1))],
                  ),
                ),
              ],
              if (config.showAyah && config.showDhikr) ...[
                const SizedBox(height: 8),
                _Ornament(color: accent),
              ],
              if (config.showDhikr) ...[
                const SizedBox(height: 8),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
                  decoration: BoxDecoration(
                    color: Colors.black.withValues(alpha: primary == Colors.white ? 0.22 : 0.06),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        data.dhikrCategory,
                        style: TextStyle(color: accent, fontSize: 10, fontWeight: FontWeight.bold),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        data.dhikrText,
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                        style: TextStyle(color: secondary, fontSize: 13, fontFamily: 'Amiri'),
                      ),
                    ],
                  ),
                ),
              ],
              if (config.showLastRead) ...[
                const SizedBox(height: 8),
                Text(data.lastReadLabel, style: TextStyle(color: secondary, fontSize: 11)),
              ],
              if (config.showQuickButtons) ...[
                const SizedBox(height: 10),
                Row(
                  children: [
                    Expanded(child: _PreviewButton(label: 'متابعة القراءة', color: chip, text: primary)),
                    const SizedBox(width: 8),
                    Expanded(child: _PreviewButton(label: 'الأذكار', color: chip, text: primary)),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

/// معاينة ودجت «حلقة الصلاة» (2×2).
class NourPrayerRingPreview extends StatelessWidget {
  const NourPrayerRingPreview({
    super.key,
    required this.config,
    required this.data,
    this.progress = 0.42,
    this.sky,
  });

  final NourWidgetConfig config;
  final NourWidgetContentData data;
  final double progress;
  final NourPreviewSky? sky;

  @override
  Widget build(BuildContext context) {
    final now = DateTime.now();
    final currentSky = sky ?? nourSkyForHour(now.hour);
    final primary = _primaryText(config);
    final secondary = _secondaryText(config);
    final accent = _accent(config, currentSky);

    return Directionality(
      textDirection: TextDirection.rtl,
      child: AspectRatio(
        aspectRatio: 1,
        child: CustomPaint(
          painter: NourWidgetArtPainter(
            config: config,
            sky: currentSky,
            minuteOfDay: now.hour * 60 + now.minute,
          ),
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: CustomPaint(
              painter: _RingPainter(progress: progress, accent: accent, light: primary != Colors.white),
              child: Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      data.nextPrayerName,
                      style: TextStyle(color: primary, fontSize: 20, fontWeight: FontWeight.bold, fontFamily: 'Amiri'),
                    ),
                    Text(
                      data.nextPrayerRemaining.replaceFirst('متبقي ', ''),
                      style: TextStyle(color: accent, fontSize: 15, fontWeight: FontWeight.bold),
                    ),
                    Text(data.nextPrayerTime, style: TextStyle(color: secondary, fontSize: 11)),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _RingPainter extends CustomPainter {
  _RingPainter({required this.progress, required this.accent, required this.light});

  final double progress;
  final Color accent;
  final bool light;

  @override
  void paint(Canvas canvas, Size size) {
    final side = size.shortestSide;
    final stroke = side * 0.085;
    final rect = Rect.fromCenter(center: size.center(Offset.zero), width: side - stroke * 2.4, height: side - stroke * 2.4);
    canvas.drawArc(
      rect,
      0,
      2 * math.pi,
      false,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = stroke
        ..strokeCap = StrokeCap.round
        ..color = light ? const Color(0x220F172A) : const Color(0x2EFFFFFF),
    );
    final sweep = SweepGradient(
      colors: [const Color(0xFF38BDF8), accent, const Color(0xFF38BDF8)],
      stops: const [0, .5, 1],
      transform: const GradientRotation(-math.pi / 2),
    ).createShader(rect);
    final sweepAngle = 2 * math.pi * progress.clamp(0.0, 1.0);
    canvas.drawArc(
      rect,
      -math.pi / 2,
      sweepAngle,
      false,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = stroke * 1.5
        ..strokeCap = StrokeCap.round
        ..shader = sweep
        ..maskFilter = MaskFilter.blur(BlurStyle.normal, stroke * .5)
        ..colorFilter = const ColorFilter.mode(Color(0x70FFFFFF), BlendMode.modulate),
    );
    canvas.drawArc(
      rect,
      -math.pi / 2,
      sweepAngle,
      false,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = stroke
        ..strokeCap = StrokeCap.round
        ..shader = sweep,
    );
  }

  @override
  bool shouldRepaint(covariant _RingPainter old) =>
      old.progress != progress || old.accent != accent || old.light != light;
}

class _Ornament extends StatelessWidget {
  const _Ornament({required this.color});

  final Color color;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 14,
      child: CustomPaint(painter: _OrnamentPainter(color), size: const Size(double.infinity, 14)),
    );
  }
}

class _OrnamentPainter extends CustomPainter {
  _OrnamentPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final cx = size.width / 2;
    final cy = size.height / 2;
    final r = size.height * 0.38;
    final line = Paint()
      ..strokeWidth = 1
      ..style = PaintingStyle.stroke;
    line.shader = LinearGradient(colors: [Colors.transparent, color.withValues(alpha: .8)])
        .createShader(Rect.fromLTRB(0, 0, cx - r * 1.6, 1));
    canvas.drawLine(Offset(0, cy), Offset(cx - r * 1.6, cy), line);
    final line2 = Paint()
      ..strokeWidth = 1
      ..style = PaintingStyle.stroke
      ..shader = LinearGradient(colors: [color.withValues(alpha: .8), Colors.transparent])
          .createShader(Rect.fromLTRB(cx + r * 1.6, 0, size.width, 1));
    canvas.drawLine(Offset(cx + r * 1.6, cy), Offset(size.width, cy), line2);

    final star = Path();
    for (final rot in [0, 45]) {
      for (var k = 0; k < 4; k++) {
        final a = (rot + 45) * math.pi / 180 + k * math.pi / 2;
        final x = cx + r * math.cos(a);
        final y = cy + r * math.sin(a);
        if (k == 0) {
          star.moveTo(x, y);
        } else {
          star.lineTo(x, y);
        }
      }
      star.close();
    }
    canvas.drawPath(
      star,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.1
        ..color = color,
    );
    canvas.drawCircle(Offset(cx, cy), r * .16, Paint()..color = color);
  }

  @override
  bool shouldRepaint(covariant _OrnamentPainter old) => old.color != color;
}

class _PreviewButton extends StatelessWidget {
  const _PreviewButton({required this.label, required this.color, required this.text});

  final String label;
  final Color color;
  final Color text;

  @override
  Widget build(BuildContext context) {
    return Container(
      height: 34,
      alignment: Alignment.center,
      decoration: BoxDecoration(color: color, borderRadius: BorderRadius.circular(11)),
      child: Text(label, style: TextStyle(color: text, fontSize: 12, fontWeight: FontWeight.w600)),
    );
  }
}
