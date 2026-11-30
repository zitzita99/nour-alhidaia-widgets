import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../models/nour_widget_config.dart';

enum NourPreviewSky { night, dawn, day, golden, sunset }

NourPreviewSky nourSkyForHour(int hour) {
  if (hour >= 4 && hour <= 5) return NourPreviewSky.dawn;
  if (hour >= 6 && hour <= 14) return NourPreviewSky.day;
  if (hour >= 15 && hour <= 17) return NourPreviewSky.golden;
  if (hour == 18 || hour == 19) return NourPreviewSky.sunset;
  return NourPreviewSky.night;
}

/// يرسم في Flutter نفس خلفيات الودجت الأصلية (Kotlin: NourWidgetArt) كي تطابق المعاينة ما يظهر على الشاشة.
class NourWidgetArtPainter extends CustomPainter {
  NourWidgetArtPainter({
    required this.config,
    required this.sky,
    required this.minuteOfDay,
  });

  final NourWidgetConfig config;
  final NourPreviewSky sky;
  final int minuteOfDay;

  static const _siri = [Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFF472B6), Color(0xFF34D399)];

  bool get _light {
    if (config.theme == NourWidgetTheme.minimalFrosted) return true;
    final adaptive = config.theme == NourWidgetTheme.liquidGlass || config.theme == NourWidgetTheme.tinted;
    return adaptive && config.bgTintColor.computeLuminance() > 0.55;
  }

  @override
  void paint(Canvas canvas, Size size) {
    final rect = Offset.zero & size;
    final rrect = RRect.fromRectAndRadius(rect.deflate(1.5), Radius.circular(config.cornerRadius));
    final o = config.glassOpacity;

    canvas.save();
    canvas.clipRRect(rrect);

    switch (config.theme) {
      case NourWidgetTheme.dynamicSky:
        _sky(canvas, rect, o);
        if (config.showPattern) _pattern(canvas, rect, 54, Colors.white, 0.06);
        _skyline(canvas, rect);
        break;
      case NourWidgetTheme.siriGlow:
        _base(canvas, rect, config.bgTintColor, o, 6);
        _siriBlobs(canvas, rect, 0.35 + (1 - o) * 0.5);
        if (config.showPattern) _pattern(canvas, rect, 56, Colors.white, 0.05);
        break;
      case NourWidgetTheme.emeraldRoyal:
        _base(canvas, rect, config.bgTintColor, o, 10);
        _blob(canvas, Offset(rect.right - rect.width * .12, rect.top + rect.height * .1), rect.width * .55,
            const Color(0xFF10B981), .27);
        _blob(canvas, Offset(rect.left + rect.width * .1, rect.bottom), rect.width * .45,
            const Color(0xFFFBBF24), .16);
        if (config.showPattern) _pattern(canvas, rect, 52, const Color(0xFFFBBF24), .12);
        break;
      case NourWidgetTheme.nightGlass:
        _base(canvas, rect, config.bgTintColor, o, 4);
        _stars(canvas, rect, 11, 26, .6);
        _crescent(canvas, Offset(rect.right - rect.width * .14, rect.top + rect.height * .2),
            math.min(rect.width, rect.height) * .07, const Color(0xFFE2E8F0));
        if (config.showPattern) _pattern(canvas, rect, 56, const Color(0xFF60A5FA), .055);
        break;
      case NourWidgetTheme.minimalFrosted:
        _base(canvas, rect, config.bgTintColor, o, 0);
        if (config.showPattern) _pattern(canvas, rect, 56, const Color(0xFF047857), .08);
        break;
      case NourWidgetTheme.clearGlass:
        _base(canvas, rect, config.bgTintColor, (o * .55).clamp(.10, .5), 14);
        _blob(canvas, Offset(rect.left + rect.width * .2, rect.top), rect.width * .6, Colors.white, .15);
        if (config.showPattern) _pattern(canvas, rect, 58, Colors.white, .05);
        break;
      case NourWidgetTheme.tinted:
        _base(canvas, rect, config.bgTintColor, (.55 + o * .4).clamp(.55, .95), 0);
        _blob(canvas, rect.topLeft, rect.width * .7, config.theme.accentColor, .18);
        if (config.showPattern) _pattern(canvas, rect, 56, config.theme.accentColor, .10);
        break;
      case NourWidgetTheme.liquidGlass:
        _base(canvas, rect, config.bgTintColor, o, 12);
        _blob(canvas, Offset(rect.left + rect.width * .15, rect.top + rect.height * .1), rect.width * .55,
            config.theme.accentColor, .25);
        _blob(canvas, rect.bottomRight, rect.width * .5, const Color(0xFF38BDF8), .17);
        if (config.showPattern) _pattern(canvas, rect, 56, Colors.white, .055);
        break;
    }

    // قشرة تباين للزجاج الشفاف (مقروئية أفضل)
    final scrimBase = ((0.5 - o) * 0.55).clamp(0.0, 0.30);
    final scrim = switch (config.theme) {
      NourWidgetTheme.clearGlass => math.max(scrimBase, 0.18),
      NourWidgetTheme.dynamicSky => math.max(scrimBase, 0.13),
      _ => scrimBase,
    };
    if (scrim > 0) {
      final c = _light ? Colors.white : Colors.black;
      canvas.drawRect(
        rect,
        Paint()
          ..shader = LinearGradient(
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
            colors: [c.withValues(alpha: scrim * .55), c.withValues(alpha: scrim)],
          ).createShader(rect),
      );
    }

    // لمسة الزجاج: لمعة علوية + كاوستيك + ظل داخلي
    canvas.drawRect(
      rect,
      Paint()
        ..shader = LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.center,
          colors: [Colors.white.withValues(alpha: _light ? .31 : .2), Colors.transparent],
        ).createShader(rect),
    );
    canvas.drawRect(
      rect,
      Paint()
        ..shader = RadialGradient(
          center: const Alignment(-0.85, -1.0),
          radius: 0.9,
          colors: [Colors.white.withValues(alpha: _light ? .27 : .16), Colors.transparent],
        ).createShader(rect),
    );
    canvas.drawRect(
      rect,
      Paint()
        ..shader = LinearGradient(
          begin: const Alignment(0, .4),
          end: Alignment.bottomCenter,
          colors: [Colors.transparent, Colors.black.withValues(alpha: _light ? .09 : .22)],
        ).createShader(rect),
    );
    canvas.restore();

    _rim(canvas, rrect, rect);
  }

  void _base(Canvas c, Rect r, Color tint, double o, int lift) {
    int ch(double v, int d) => ((v * 255).round() + d).clamp(0, 255);
    Color adj(Color k, int d, double a) => Color.fromARGB(
          (a * 255).round().clamp(0, 255),
          ch(k.r, d),
          ch(k.g, d),
          ch(k.b, d),
        );
    c.drawRect(
      r,
      Paint()
        ..shader = LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [adj(tint, lift, (o * 1.06).clamp(0, 1)), adj(tint, -5, (o * .9).clamp(0, 1))],
        ).createShader(r),
    );
  }

  void _blob(Canvas c, Offset center, double radius, Color color, double alpha) {
    c.drawCircle(
      center,
      radius,
      Paint()
        ..shader = RadialGradient(colors: [
          color.withValues(alpha: alpha),
          color.withValues(alpha: alpha / 3),
          Colors.transparent,
        ], stops: const [0, .55, 1])
            .createShader(Rect.fromCircle(center: center, radius: radius)),
    );
  }

  void _siriBlobs(Canvas c, Rect r, double alphaScale) {
    final base = math.min(r.width, r.height);
    final theta = (minuteOfDay % 180) / 180 * 2 * math.pi;
    for (var i = 0; i < _siri.length; i++) {
      final a = theta + i * math.pi / 2;
      final p = Offset(r.center.dx + r.width * .46 * math.cos(a), r.center.dy + r.height * .46 * math.sin(a));
      c.drawCircle(
        p,
        base * .34,
        Paint()
          ..color = _siri[i].withValues(alpha: (alphaScale * .55).clamp(.12, .78))
          ..maskFilter = MaskFilter.blur(BlurStyle.normal, base * .19),
      );
    }
  }

  List<Color> _skyColors() {
    switch (sky) {
      case NourPreviewSky.night:
        return const [Color(0xFF070B1F), Color(0xFF111A3A), Color(0xFF1B2550)];
      case NourPreviewSky.dawn:
        return const [Color(0xFF1C2447), Color(0xFF5B4B8A), Color(0xFFE8946F)];
      case NourPreviewSky.day:
        return const [Color(0xFF1B5FB0), Color(0xFF2F86D0), Color(0xFF6DB6E4)];
      case NourPreviewSky.golden:
        return const [Color(0xFF2B5596), Color(0xFFB98150), Color(0xFFE3AC6C)];
      case NourPreviewSky.sunset:
        return const [Color(0xFF181D4A), Color(0xFF6E3573), Color(0xFFE4633F)];
    }
  }

  void _sky(Canvas c, Rect r, double o) {
    final a = (0.59 + o * .41).clamp(.59, 1.0);
    c.drawRect(
      r,
      Paint()
        ..shader = LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: _skyColors().map((e) => e.withValues(alpha: a)).toList(),
          stops: const [0, .55, 1],
        ).createShader(r),
    );
    switch (sky) {
      case NourPreviewSky.night:
        _stars(c, r, 7, 34, .75);
        _crescent(c, Offset(r.left + r.width * .82, r.top + r.height * .22), math.min(r.width, r.height) * .085,
            const Color(0xFFF1F5F9));
        break;
      case NourPreviewSky.dawn:
        _stars(c, r, 5, 12, .43);
        _sun(c, r, .03, const Color(0xFFFFD2A1), .55);
        break;
      case NourPreviewSky.day:
        _sun(c, r, .5, const Color(0xFFFFF3C4), .75);
        break;
      case NourPreviewSky.golden:
        _sun(c, r, .78, const Color(0xFFFFD27F), .9);
        break;
      case NourPreviewSky.sunset:
        _sun(c, r, .97, const Color(0xFFFFB27A), 1);
        break;
    }
  }

  void _sun(Canvas c, Rect r, double progress, Color color, double glow) {
    final horizon = r.bottom - r.height * .2;
    final x = r.right - r.width * (.12 + .76 * progress);
    final y = horizon - r.height * .5 * math.sin(progress * math.pi);
    final rad = math.min(r.width, r.height) * .07;
    _blob(c, Offset(x, y), rad * 5.2, color, .35 * glow);
    c.drawCircle(Offset(x, y), rad, Paint()..color = color);
  }

  void _stars(Canvas c, Rect r, int seed, int count, double alpha) {
    var s = seed * 9301 + 49297;
    double next() {
      s = (s * 9301 + 49297) % 233280;
      return s / 233280;
    }

    for (var i = 0; i < count; i++) {
      final fx = next(), fy = next(), fr = next();
      c.drawCircle(
        Offset(r.left + r.width * fx, r.top + r.height * .8 * fy),
        .6 + fr * 1.3,
        Paint()..color = Colors.white.withValues(alpha: (alpha * (.35 + .65 * fr)).clamp(.08, 1)),
      );
    }
  }

  void _crescent(Canvas c, Offset center, double r, Color color) {
    c.saveLayer(Rect.fromCircle(center: center, radius: r * 2), Paint());
    c.drawCircle(center, r, Paint()..color = color.withValues(alpha: .92));
    c.drawCircle(center.translate(r * .42, -r * .18), r * .86, Paint()..blendMode = BlendMode.clear);
    c.restore();
    _blob(c, center.translate(-r * .2, 0), r * 2.4, color, .15);
  }

  void _skyline(Canvas c, Rect r) {
    final w = r.width;
    final h = math.min(r.height * .34, w * .34);
    final base = r.bottom;
    final night = sky == NourPreviewSky.night || sky == NourPreviewSky.sunset;
    final p = Paint()..color = night ? const Color(0xB9040714) : const Color(0x960A1C34);
    final ground = base - h * .16;
    c.drawRect(Rect.fromLTRB(r.left, ground, r.right, base), p);

    final cx = r.center.dx + w * .16;
    final rad = w * .115;
    c.drawRect(Rect.fromLTRB(cx - rad * 1.25, ground - h * .30, cx + rad * 1.25, ground), p);
    final dome = Path()
      ..moveTo(cx - rad, ground - h * .30)
      ..cubicTo(cx - rad, ground - h * .30 - rad * 1.45, cx + rad, ground - h * .30 - rad * 1.45, cx + rad,
          ground - h * .30)
      ..close();
    c.drawPath(dome, p);
    c.drawCircle(Offset(cx, ground - h * .30 - rad * 1.12 - h * .12), 2.2, p);

    for (final side in [-1, 1]) {
      final sx = cx + side * rad * 1.9;
      final sr = rad * .5;
      c.drawRect(Rect.fromLTRB(sx - sr, ground - h * .18, sx + sr, ground), p);
      final small = Path()
        ..moveTo(sx - sr, ground - h * .18)
        ..cubicTo(sx - sr, ground - h * .18 - sr * 1.4, sx + sr, ground - h * .18 - sr * 1.4, sx + sr,
            ground - h * .18)
        ..close();
      c.drawPath(small, p);

      final mx = cx + side * rad * 3.15;
      final mw = w * .026;
      final mTop = base - h + h * .02;
      c.drawRect(Rect.fromLTRB(mx - mw, mTop + h * .2, mx + mw, ground), p);
      c.drawRect(Rect.fromLTRB(mx - mw * 1.7, mTop + h * .2, mx + mw * 1.7, mTop + h * .26), p);
      final cap = Path()
        ..moveTo(mx - mw * 1.25, mTop + h * .2)
        ..lineTo(mx, mTop)
        ..lineTo(mx + mw * 1.25, mTop + h * .2)
        ..close();
      c.drawPath(cap, p);
    }
  }

  void _pattern(Canvas c, Rect r, double tile, Color color, double alpha) {
    final paint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = .9
      ..color = color.withValues(alpha: alpha);
    final rad = tile * .42;
    final path = Path();
    var row = 0;
    for (var y = r.top; y < r.bottom + tile; y += tile / 2) {
      for (var x = r.left + (row.isEven ? 0 : tile / 2); x < r.right + tile; x += tile) {
        for (final rot in [0, 45]) {
          final base = (rot + 45) * math.pi / 180;
          for (var k = 0; k < 4; k++) {
            final a = base + k * math.pi / 2;
            final pt = Offset(x + rad * math.cos(a), y + rad * math.sin(a));
            if (k == 0) {
              path.moveTo(pt.dx, pt.dy);
            } else {
              path.lineTo(pt.dx, pt.dy);
            }
          }
          path.close();
        }
      }
      row++;
    }
    c.drawPath(path, paint);
  }

  void _rim(Canvas c, RRect rrect, Rect r) {
    if (config.theme == NourWidgetTheme.siriGlow) {
      final theta = (minuteOfDay % 180) / 180 * 2 * math.pi;
      final shader = SweepGradient(
        colors: [..._siri, _siri.first],
        transform: GradientRotation(theta),
      ).createShader(r);
      for (final cfg in const [(11.0, .27, 9.0), (5.0, .5, 4.0), (1.8, .92, 0.0)]) {
        c.drawRRect(
          rrect,
          Paint()
            ..style = PaintingStyle.stroke
            ..strokeWidth = cfg.$1
            ..shader = shader
            ..colorFilter = ColorFilter.mode(Colors.white.withValues(alpha: cfg.$2), BlendMode.modulate)
            ..maskFilter = cfg.$3 > 0 ? MaskFilter.blur(BlurStyle.normal, cfg.$3) : null,
        );
      }
      return;
    }
    if (config.theme == NourWidgetTheme.emeraldRoyal) {
      c.drawRRect(
        rrect,
        Paint()
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.6
          ..shader = const LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xE6FBBF24), Color(0x6610B981), Color(0x33FFFFFF)],
          ).createShader(r),
      );
      return;
    }
    final strong = _light ? .78 : .59;
    c.drawRRect(
      rrect,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.5
        ..shader = LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [
            Colors.white.withValues(alpha: (strong + .2).clamp(0, 1)),
            Colors.white.withValues(alpha: .1),
            Colors.white.withValues(alpha: .1),
            Colors.white.withValues(alpha: strong / 2),
          ],
          stops: const [0, .38, .62, 1],
        ).createShader(r),
    );
    c.drawRRect(
      rrect.deflate(1.8),
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = .8
        ..color = Colors.white.withValues(alpha: _light ? .27 : .13),
    );
  }

  @override
  bool shouldRepaint(covariant NourWidgetArtPainter old) =>
      old.config != config || old.sky != sky || old.minuteOfDay != minuteOfDay;
}
