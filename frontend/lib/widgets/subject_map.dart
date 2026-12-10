import 'dart:math' as math;
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_state.dart';
import '../core/app_theme.dart';
import '../models/app_user.dart';

class SubjectMapPage extends StatefulWidget {
  final bool showHeader;
  const SubjectMapPage({super.key, this.showHeader = false});
  static Color colorFor(String? value, int index) {
    if (value != null && value.isNotEmpty) {
      final hex = value.replaceAll('#', '');
      try { return Color(int.parse('FF$hex', radix: 16)); } catch (_) {}
    }
    const colors = [Color(0xFF75B843), Color(0xFFE3B52B), Color(0xFF2786D8), Color(0xFF965FCB), Color(0xFFC04F9E), Color(0xFFE87942), Color(0xFF1BA889), Color(0xFF6F8294)];
    return colors[index % colors.length];
  }
  @override State<SubjectMapPage> createState() => _SubjectMapPageState();
}
class _SubjectMapPageState extends State<SubjectMapPage> {
  String? selected;
  @override Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    final isAndroid = Theme.of(context).platform == TargetPlatform.android;
    return Scaffold(
      backgroundColor: AppColors.ink,
      appBar: widget.showHeader ? AppBar(backgroundColor: AppColors.ink, foregroundColor: Colors.white, title: const Text('Kinnu.'), actions: [
        IconButton(onPressed: () => _search(context), icon: const Icon(Icons.search, color: Colors.white)),
        IconButton(onPressed: () {}, icon: const Icon(Icons.favorite_border, color: Colors.white)),
      ]) : AppBar(backgroundColor: AppColors.ink, foregroundColor: Colors.white, title: const Text('Explore Knowledge'), actions: [
        IconButton(onPressed: state.loadSubjects, icon: const Icon(Icons.refresh)),
        IconButton(onPressed: () => _search(context), icon: const Icon(Icons.search)),
      ]),
      body: Column(children: [
        if (widget.showHeader) const Padding(padding: EdgeInsets.fromLTRB(22, 0, 22, 8), child: Align(alignment: Alignment.centerLeft, child: Text('Your Knowledge Universe', style: TextStyle(color: Colors.white70, fontWeight: FontWeight.w600)))),
        Expanded(child: state.loadingSubjects && state.subjects.isEmpty
          ? const Center(child: CircularProgressIndicator(color: AppColors.orange))
          : state.subjects.isEmpty
            ? _empty(context, state)
            : LayoutBuilder(builder: (context, constraints) {
              final subjects = state.subjects;
              final radius = math.min(constraints.maxWidth, constraints.maxHeight) * .36;
              return Stack(alignment: Alignment.center, children: [
                Positioned.fill(child: CustomPaint(painter: _OrbitPainter())),
                Positioned(child: Container(width: 104, height: 104, decoration: BoxDecoration(color: AppColors.orange, shape: BoxShape.circle, boxShadow: [BoxShadow(color: AppColors.orange.withOpacity(.28), blurRadius: 24, spreadRadius: 4)]),
                  child: const Column(mainAxisAlignment: MainAxisAlignment.center, children: [Icon(Icons.auto_awesome, color: Colors.white, size: 30), SizedBox(height: 4), Text('My\nKnowledge', textAlign: TextAlign.center, style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 12))]))),
                for (int i = 0; i < subjects.length; i++)
                  _subjectNode(subjects[i], i, subjects.length, radius, constraints),
                if (selected != null) Positioned(left: 16, right: 16, bottom: 12, child: _selectedCard(selected!, subjects)),
              ]);
            })),
        if (isAndroid) _androidActions(context),
      ]),
    );
  }

  Widget _subjectNode(Subject s, int i, int count, double radius, BoxConstraints c) {
    final angle = -math.pi / 2 + (2 * math.pi * i / count);
    final dx = math.cos(angle) * radius, dy = math.sin(angle) * radius;
    final color = SubjectMapPage.colorFor(s.color, i);
    final maxWidth = math.min(160.0, math.max(100.0, c.maxWidth * .34));
    return Positioned(
      left: c.maxWidth / 2 + dx - maxWidth / 2,
      top: c.maxHeight / 2 + dy - 22,
      width: maxWidth,
      child: GestureDetector(onTap: () => setState(() => selected = s.name == selected ? null : s.name),
        child: AnimatedContainer(duration: const Duration(milliseconds: 180), padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 12),
          decoration: BoxDecoration(color: color, borderRadius: BorderRadius.circular(16), border: Border.all(color: selected == s.name ? Colors.white : color.withOpacity(.7), width: selected == s.name ? 3 : 1),
            boxShadow: [BoxShadow(color: color.withOpacity(.25), blurRadius: 15, offset: const Offset(0, 5))]),
          child: Text(s.name, maxLines: 2, overflow: TextOverflow.ellipsis, textAlign: TextAlign.center, style: const TextStyle(color: Colors.white, fontWeight: FontWeight.w700, fontSize: 13)))));
  }

  Widget _selectedCard(String name, List<Subject> subjects) {
    final s = subjects.firstWhere((e) => e.name == name);
    return Card(color: const Color(0xFF353535), child: Padding(padding: const EdgeInsets.all(14), child: Row(children: [
      Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(s.name, style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 17)),
        Text(s.description?.isNotEmpty == true ? s.description! : 'Explore topics and knowledge within this subject.', maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(color: Colors.white70)),
      ])),
      const SizedBox(width: 12), FilledButton(onPressed: () => _showSubject(context, s), child: const Text('Open')),
    ])));
  }

  Widget _empty(BuildContext context, AppState state) => Center(child: Padding(padding: const EdgeInsets.all(24), child: Column(mainAxisSize: MainAxisSize.min, children: [
    const Icon(Icons.hub_outlined, color: Colors.white70, size: 60), const SizedBox(height: 16),
    Text(state.subjectsError ?? 'Your knowledge map is ready to grow.', textAlign: TextAlign.center, style: const TextStyle(color: Colors.white70)),
    const SizedBox(height: 16), FilledButton.icon(onPressed: () => _addSubject(context), icon: const Icon(Icons.add), label: const Text('Create your first subject'), style: FilledButton.styleFrom(backgroundColor: AppColors.orange)),
  ])));

  Widget _androidActions(BuildContext context) => Padding(padding: const EdgeInsets.fromLTRB(14, 8, 14, 14), child: Row(children: [
    _roundAction(Icons.psychology_alt, 'Bank', () {}),
    const SizedBox(width: 12),
    Expanded(child: FilledButton.icon(onPressed: () {}, icon: const Icon(Icons.bolt), label: const Text('Smart Session'), style: FilledButton.styleFrom(backgroundColor: AppColors.orange, foregroundColor: Colors.white, padding: const EdgeInsets.symmetric(vertical: 18)))),
    const SizedBox(width: 12), _roundAction(Icons.emoji_events, 'Progress', () {}),
  ]));

  Widget _roundAction(IconData icon, String label, VoidCallback onTap) => Column(mainAxisSize: MainAxisSize.min, children: [
    InkWell(onTap: onTap, borderRadius: BorderRadius.circular(40), child: CircleAvatar(radius: 27, backgroundColor: AppColors.orange, child: Icon(icon, color: Colors.white))),
    const SizedBox(height: 4), Text(label, style: const TextStyle(color: Colors.white, fontSize: 10)),
  ]);

  Future<void> _addSubject(BuildContext context) async {
    final name = TextEditingController();
    final result = await showDialog<String>(context: context, builder: (ctx) => AlertDialog(title: const Text('Create a subject'), content: TextField(controller: name, autofocus: true, decoration: const InputDecoration(labelText: 'Subject name')), actions: [
      TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
      FilledButton(onPressed: () => Navigator.pop(ctx, name.text.trim()), child: const Text('Create')),
    ]));
    if (result != null && result.isNotEmpty && context.mounted) {
      try { await context.read<AppState>().addSubject(result, '', '#75B843'); }
      catch (e) { if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(e.toString()))); }
    }
  }
  Future<void> _search(BuildContext context) async {
    final c = TextEditingController();
    await showDialog(context: context, builder: (ctx) => AlertDialog(title: const Text('Find a subject'), content: TextField(controller: c, autofocus: true, decoration: const InputDecoration(hintText: 'Search by subject name')), actions: [
      TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Close')),
      FilledButton(onPressed: () { final q = c.text.toLowerCase(); final matches = context.read<AppState>().subjects.where((s) => s.name.toLowerCase().contains(q)); final match = matches.isEmpty ? null : matches.first; if (match != null) setState(() => selected = match.name); Navigator.pop(ctx); }, child: const Text('Search')),
    ]));
  }
  void _showSubject(BuildContext context, Subject s) {
    showModalBottomSheet(context: context, backgroundColor: const Color(0xFF303030), builder: (_) => Padding(padding: const EdgeInsets.all(24), child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text(s.name, style: const TextStyle(color: Colors.white, fontSize: 22, fontWeight: FontWeight.bold)),
      const SizedBox(height: 8), Text(s.description ?? 'Topics for this subject will be displayed here.', style: const TextStyle(color: Colors.white70)),
      const SizedBox(height: 16), const Text('Topic navigation is the next screen to be connected.', style: TextStyle(color: Colors.white54)),
    ])));
  }
}
class _OrbitPainter extends CustomPainter {
  @override void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final p = Paint()..color = Colors.white.withOpacity(.06)..style = PaintingStyle.stroke..strokeWidth = 1;
    for (final r in [size.shortestSide * .18, size.shortestSide * .34, size.shortestSide * .48]) {
      canvas.drawCircle(center, r, p);
    }
    final dot = Paint()..color = AppColors.orange.withOpacity(.28);
    for (int i = 0; i < 90; i++) {
      final a = i * .71, r = size.shortestSide * (.18 + (i % 7) * .045);
      canvas.drawCircle(Offset(center.dx + math.cos(a) * r, center.dy + math.sin(a) * r), 1.4, dot);
    }
  }
  @override bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
