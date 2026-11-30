import 'package:flutter/material.dart';
import '../models/nour_widget_config.dart';
import '../services/nour_widget_service.dart';
import '../widgets/nour_widget_art_painter.dart';
import '../widgets/nour_widget_preview_card.dart';

class NourWidgetCustomizerScreen extends StatefulWidget {
  const NourWidgetCustomizerScreen({
    super.key,
    this.contentData,
  });

  final NourWidgetContentData? contentData;

  @override
  State<NourWidgetCustomizerScreen> createState() => _NourWidgetCustomizerScreenState();
}

class _NourWidgetCustomizerScreenState extends State<NourWidgetCustomizerScreen> {
  NourWidgetConfig _config = const NourWidgetConfig();
  bool _loading = true;
  bool _saving = false;
  NourPreviewSky? _previewSky; // null = حسب وقت الجهاز

  static const List<Color> _bgSwatches = [
    Color(0xFF0D2129),
    Color(0xFF11162B),
    Color(0xFF06241D),
    Color(0xFF090D16),
    Color(0xFF1F1B2E),
    Color(0xFFECFDF5),
  ];

  @override
  void initState() {
    super.initState();
    _loadInitial();
  }

  Future<void> _loadInitial() async {
    final loaded = await NourWidgetService.loadConfig();
    if (!mounted) return;
    setState(() {
      _config = loaded;
      _loading = false;
    });
  }

  Future<void> _applyChanges() async {
    setState(() => _saving = true);
    await NourWidgetService.saveAndApplyConfig(_config);
    if (widget.contentData != null) {
      await NourWidgetService.syncWidgetContent(widget.contentData!);
    }
    if (!mounted) return;
    setState(() => _saving = false);
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('تم حفظ المظهر وتحديث جميع ودجيتات نور الهداية'),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final previewData = widget.contentData ?? NourWidgetContentData.sample();

    return Directionality(
      textDirection: TextDirection.rtl,
      child: Scaffold(
        backgroundColor: const Color(0xFF090D16),
        appBar: AppBar(
          backgroundColor: const Color(0xFF0F1623),
          foregroundColor: Colors.white,
          title: const Text('تخصيص ودجيتات نور الهداية'),
          actions: [
            TextButton(
              onPressed: _saving ? null : _applyChanges,
              child: Text(
                _saving ? 'جارٍ الحفظ...' : 'تطبيق على الشاشة',
                style: const TextStyle(color: Color(0xFF34D399), fontWeight: FontWeight.bold),
              ),
            ),
          ],
        ),
        body: _loading
            ? const Center(child: CircularProgressIndicator())
            : ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  // منطقة المعاينة فوق خلفية داكنة
                  Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(24),
                      gradient: const LinearGradient(
                        begin: Alignment.topRight,
                        end: Alignment.bottomLeft,
                        colors: [Color(0xFF0F292E), Color(0xFF101935)],
                      ),
                    ),
                    child: Column(
                      children: [
                        NourWidgetPreviewCard(
                          config: _config,
                          data: previewData,
                          sky: _previewSky,
                        ),
                        const SizedBox(height: 14),
                        SizedBox(
                          width: 150,
                          child: NourPrayerRingPreview(
                            config: _config,
                            data: previewData,
                            sky: _previewSky,
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 20),

                  const Text(
                    'الثيم البصري',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 10),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: NourWidgetTheme.values.map((theme) {
                      final selected = _config.theme == theme;
                      return ChoiceChip(
                        label: Text(theme.labelAr),
                        selected: selected,
                        selectedColor: theme.accentColor.withValues(alpha: 0.25),
                        backgroundColor: const Color(0xFF131B2B),
                        labelStyle: TextStyle(
                          color: selected ? Colors.white : const Color(0xFFCBD5E1),
                        ),
                        onSelected: (_) {
                          setState(() {
                            _config = _config.copyWith(
                              theme: theme,
                              bgTintHex: NourWidgetConfig.colorToHex(theme.defaultTint),
                              glassOpacity: theme.defaultOpacity,
                            );
                          });
                        },
                      );
                    }).toList(),
                  ),
                  if (_config.theme == NourWidgetTheme.dynamicSky) ...[
                    const SizedBox(height: 12),
                    const Text(
                      'معاينة مراحل السماء',
                      style: TextStyle(color: Color(0xFFE2E8F0), fontSize: 13),
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      children: [
                        _skyChip('تلقائي', null),
                        _skyChip('الفجر', NourPreviewSky.dawn),
                        _skyChip('النهار', NourPreviewSky.day),
                        _skyChip('العصر', NourPreviewSky.golden),
                        _skyChip('المغرب', NourPreviewSky.sunset),
                        _skyChip('الليل', NourPreviewSky.night),
                      ],
                    ),
                  ],
                  const SizedBox(height: 20),

                  const Text(
                    'لون الخلفية الزجاجية',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: _bgSwatches.map((color) {
                      final hex = NourWidgetConfig.colorToHex(color);
                      final selected = _config.bgTintHex.toUpperCase() == hex;
                      return GestureDetector(
                        onTap: () => setState(() {
                          _config = _config.copyWith(bgTintHex: hex);
                        }),
                        child: Container(
                          width: 36,
                          height: 36,
                          margin: const EdgeInsets.only(left: 10),
                          decoration: BoxDecoration(
                            color: color,
                            shape: BoxShape.circle,
                            border: Border.all(
                              color: selected ? const Color(0xFF34D399) : Colors.white24,
                              width: selected ? 2.5 : 1,
                            ),
                          ),
                        ),
                      );
                    }).toList(),
                  ),
                  const SizedBox(height: 20),

                  _buildSliderTile(
                    label: 'مستوى الزجاج (شفاف ← معتم) — على طريقة iOS 27',
                    valueLabel: '${(_config.glassOpacity * 100).round()}%',
                    value: _config.glassOpacity,
                    min: 0.15,
                    max: 0.95,
                    onChanged: (v) => setState(() => _config = _config.copyWith(glassOpacity: v)),
                  ),
                  _buildSliderTile(
                    label: 'استدارة الزوايا',
                    valueLabel: '${_config.cornerRadius.round()} dp',
                    value: _config.cornerRadius,
                    min: 8,
                    max: 36,
                    onChanged: (v) => setState(() => _config = _config.copyWith(cornerRadius: v)),
                  ),
                  _buildSliderTile(
                    label: 'حجم خط الآية',
                    valueLabel: '${_config.ayahFontSize.round()} sp',
                    value: _config.ayahFontSize,
                    min: 14,
                    max: 28,
                    onChanged: (v) => setState(() => _config = _config.copyWith(ayahFontSize: v)),
                  ),
                  const SizedBox(height: 12),

                  const Text(
                    'نمط الخط العربي',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),
                  SegmentedButton<NourWidgetFontStyle>(
                    segments: NourWidgetFontStyle.values
                        .map((f) => ButtonSegment(value: f, label: Text(f.labelAr)))
                        .toList(),
                    selected: {_config.fontStyle},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(fontStyle: set.first));
                    },
                  ),
                  const SizedBox(height: 16),

                  const Text(
                    'صيغة الوقت في ودجت الساعة',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),
                  SegmentedButton<NourTimeFormat>(
                    segments: NourTimeFormat.values
                        .map((t) => ButtonSegment(value: t, label: Text(t.labelAr)))
                        .toList(),
                    selected: {_config.timeFormat},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(timeFormat: set.first));
                    },
                  ),
                  const SizedBox(height: 16),

                  const Text(
                    'نمط الساعة الطولية (Liquid Glass Digits)',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),
                  SegmentedButton<NourClockDisplayStyle>(
                    segments: NourClockDisplayStyle.values
                        .map((s) => ButtonSegment(value: s, label: Text(s.labelAr)))
                        .toList(),
                    selected: {_config.clockStyle},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(clockStyle: set.first));
                    },
                  ),
                  const SizedBox(height: 12),

                  _buildSliderTile(
                    label: 'شفافية أرقام الساعة (Glass ↔ Solid)',
                    valueLabel: '${(_config.clockGlassLevel * 100).round()}%',
                    value: _config.clockGlassLevel,
                    min: 0.0,
                    max: 1.0,
                    onChanged: (v) => setState(() => _config = _config.copyWith(clockGlassLevel: v)),
                  ),
                  _buildSliderTile(
                    label: 'التمدد الطولي لأرقام الساعة',
                    valueLabel: '${_config.clockStretch.toStringAsFixed(2)}x',
                    value: _config.clockStretch,
                    min: 1.4,
                    max: 2.3,
                    onChanged: (v) => setState(() => _config = _config.copyWith(clockStretch: v)),
                  ),

                  const Text(
                    'سُمك حواف الزجاج في الساعة',
                    style: TextStyle(color: Colors.white, fontSize: 14, fontWeight: FontWeight.w600),
                  ),
                  const SizedBox(height: 8),
                  SegmentedButton<int>(
                    segments: const [1, 2, 3, 4]
                        .map((w) => ButtonSegment(value: w, label: Text('$w')))
                        .toList(),
                    selected: {_config.clockWeight},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(clockWeight: set.first));
                    },
                  ),
                  const SizedBox(height: 12),

                  const Text(
                    'الأرقام والتواريخ',
                    style: TextStyle(color: Colors.white, fontSize: 15, fontWeight: FontWeight.bold),
                  ),
                  const SizedBox(height: 8),
                  SegmentedButton<NourDigitsStyle>(
                    segments: NourDigitsStyle.values
                        .map((d) => ButtonSegment(value: d, label: Text(d.labelAr)))
                        .toList(),
                    selected: {_config.digitsStyle},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(digitsStyle: set.first));
                    },
                  ),
                  const SizedBox(height: 10),
                  SegmentedButton<NourMonthStyle>(
                    segments: NourMonthStyle.values
                        .map((m) => ButtonSegment(value: m, label: Text(m.labelAr)))
                        .toList(),
                    selected: {_config.monthStyle},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(monthStyle: set.first));
                    },
                  ),
                  const SizedBox(height: 14),
                  const Text(
                    'تعديل التاريخ الهجري (رؤية الهلال)',
                    style: TextStyle(color: Color(0xFFE2E8F0), fontSize: 13),
                  ),
                  const SizedBox(height: 6),
                  SegmentedButton<int>(
                    segments: const [-2, -1, 0, 1, 2]
                        .map((v) => ButtonSegment(value: v, label: Text(v > 0 ? '+$v' : '$v')))
                        .toList(),
                    selected: {_config.hijriAdjust},
                    onSelectionChanged: (set) {
                      setState(() => _config = _config.copyWith(hijriAdjust: set.first));
                    },
                  ),
                  const SizedBox(height: 8),
                  _buildSwitch('بدء اليوم الهجري عند المغرب', _config.hijriAfterMaghrib,
                      (v) => setState(() => _config = _config.copyWith(hijriAfterMaghrib: v))),
                  _buildSwitch('زخرفة هندسية إسلامية على الخلفية', _config.showPattern,
                      (v) => setState(() => _config = _config.copyWith(showPattern: v))),
                  _buildSwitch('تدوير تلقائي للآية والذكر (يتغير وحده)', _config.autoContent,
                      (v) => setState(() => _config = _config.copyWith(autoContent: v))),
                  const SizedBox(height: 8),

                  _buildSwitch('ساعة عائمة بدون إطار خلفي (Cardless)', _config.clockCardless,
                      (v) => setState(() => _config = _config.copyWith(clockCardless: v))),
                  _buildSwitch('إظهار الآية اليومية', _config.showAyah,
                      (v) => setState(() => _config = _config.copyWith(showAyah: v))),
                  _buildSwitch('إظهار الذكر اليومي', _config.showDhikr,
                      (v) => setState(() => _config = _config.copyWith(showDhikr: v))),
                  _buildSwitch('إظهار التاريخ الهجري', _config.showHijri,
                      (v) => setState(() => _config = _config.copyWith(showHijri: v))),
                  _buildSwitch('إظهار مؤشر آخر قراءة', _config.showLastRead,
                      (v) => setState(() => _config = _config.copyWith(showLastRead: v))),
                  _buildSwitch('إظهار أزرار الوصول السريع', _config.showQuickButtons,
                      (v) => setState(() => _config = _config.copyWith(showQuickButtons: v))),
                  _buildSwitch('إظهار التاريخ في ودجت الساعة', _config.showClockDate,
                      (v) => setState(() => _config = _config.copyWith(showClockDate: v))),
                  _buildSwitch('إظهار الهجري في ودجت الساعة', _config.showClockHijri,
                      (v) => setState(() => _config = _config.copyWith(showClockHijri: v))),
                  _buildSwitch('إظهار الصلاة القادمة في الساعة', _config.showClockNextPrayer,
                      (v) => setState(() => _config = _config.copyWith(showClockNextPrayer: v))),
                  const SizedBox(height: 24),

                  ElevatedButton(
                    onPressed: _saving ? null : _applyChanges,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: const Color(0xFF10B981),
                      foregroundColor: Colors.white,
                      minimumSize: const Size.fromHeight(48),
                    ),
                    child: const Text('حفظ وتحديث الودجيتات الآن'),
                  ),
                ],
              ),
      ),
    );
  }

  Widget _skyChip(String label, NourPreviewSky? value) {
    final selected = _previewSky == value;
    return ChoiceChip(
      label: Text(label),
      selected: selected,
      selectedColor: const Color(0xFFFFD27F).withValues(alpha: 0.3),
      backgroundColor: const Color(0xFF131B2B),
      labelStyle: TextStyle(color: selected ? Colors.white : const Color(0xFFCBD5E1)),
      onSelected: (_) => setState(() => _previewSky = value),
    );
  }

  Widget _buildSliderTile({
    required String label,
    required String valueLabel,
    required double value,
    required double min,
    required double max,
    required ValueChanged<double> onChanged,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(label, style: const TextStyle(color: Color(0xFFE2E8F0), fontSize: 13)),
            Text(valueLabel, style: const TextStyle(color: Color(0xFF34D399), fontSize: 13)),
          ],
        ),
        Slider(
          value: value.clamp(min, max),
          min: min,
          max: max,
          activeColor: const Color(0xFF34D399),
          onChanged: onChanged,
        ),
      ],
    );
  }

  Widget _buildSwitch(String title, bool value, ValueChanged<bool> onChanged) {
    return SwitchListTile(
      contentPadding: EdgeInsets.zero,
      title: Text(title, style: const TextStyle(color: Color(0xFFE2E8F0), fontSize: 14)),
      value: value,
      activeThumbColor: const Color(0xFF34D399),
      onChanged: onChanged,
    );
  }
}
