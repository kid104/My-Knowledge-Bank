import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/app_state.dart';
import '../core/app_colors.dart';
import '../models/app_user.dart';
import '../screens/topic_content_screen.dart';

/// Explore Knowledge: subjects are shown as colored honeycomb islands.
/// Every topic returned by the existing topics API becomes a tappable hex tile.
class SubjectMapPage extends StatefulWidget {
  final bool showHeader;
  const SubjectMapPage({super.key, this.showHeader = false});

  static Color colorFor(String? value, int index) {
    if (value != null && value.trim().isNotEmpty) {
      try {
        final hex = value.trim().replaceAll('#', '');
        return Color(int.parse(hex.length == 6 ? 'FF$hex' : hex, radix: 16));
      } catch (_) {}
    }
    return AppColors.subjectPalette[index % AppColors.subjectPalette.length];
  }

  @override
  State<SubjectMapPage> createState() => _SubjectMapPageState();
}

class _SubjectMapPageState extends State<SubjectMapPage> {
  final Map<int, Future<List<Map<String, dynamic>>>> _topicRequests = {};

  void _refresh(AppState state) {
    setState(() => _topicRequests.clear());
    state.loadSubjects();
  }

  @override
  Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    return Scaffold(
      backgroundColor: const Color(0xFF392D43),
      appBar: widget.showHeader
          ? AppBar(
              backgroundColor: const Color(0xFF392D43),
              foregroundColor: Colors.white,
              elevation: 0,
              title: const Text('Explore Knowledge',
                  style: TextStyle(fontWeight: FontWeight.w800)),
              actions: [
                IconButton(
                  tooltip: 'Refresh map',
                  onPressed: () => _refresh(state),
                  icon: const Icon(Icons.refresh_rounded),
                ),
              ],
            )
          : null,
      body: Stack(
        children: [
          const Positioned.fill(child: _MapBackdrop()),
          SafeArea(
            top: !widget.showHeader,
            child: state.loadingSubjects && state.subjects.isEmpty
                ? const Center(child: CircularProgressIndicator())
                : state.subjects.isEmpty
                    ? _EmptyMap(error: state.subjectsError)
                    : CustomScrollView(
                        physics: const BouncingScrollPhysics(),
                        slivers: [
                          if (!widget.showHeader)
                            SliverToBoxAdapter(
                              child: Padding(
                                padding: const EdgeInsets.fromLTRB(22, 24, 22, 8),
                                child: Row(
                                  children: [
                                    const Expanded(
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Text('Explore Knowledge',
                                              style: TextStyle(
                                                color: Colors.white,
                                                fontSize: 27,
                                                fontWeight: FontWeight.w900,
                                              )),
                                          SizedBox(height: 5),
                                          Text(
                                            'Every subject is a world. Every topic is a tile to explore.',
                                            style: TextStyle(
                                                color: Color(0xFFD0C3D5),
                                                fontSize: 13),
                                          ),
                                        ],
                                      ),
                                    ),
                                    IconButton(
                                      onPressed: () => _refresh(state),
                                      icon: const Icon(Icons.refresh_rounded,
                                          color: Colors.white70),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          SliverPadding(
                            padding: const EdgeInsets.fromLTRB(12, 18, 12, 40),
                            sliver: SliverList(
                              delegate: SliverChildBuilderDelegate(
                                (context, index) {
                                  final subject = state.subjects[index];
                                  final future = _topicRequests.putIfAbsent(
                                    subject.subjectId,
                                    () => state.topicsFor(subject.subjectId),
                                  );
                                  return _SubjectIsland(
                                    subject: subject,
                                    index: index,
                                    topicsFuture: future,
                                  );
                                },
                                childCount: state.subjects.length,
                              ),
                            ),
                          ),
                        ],
                      ),
          ),
        ],
      ),
    );
  }
}

class _SubjectIsland extends StatelessWidget {
  final Subject subject;
  final int index;
  final Future<List<Map<String, dynamic>>> topicsFuture;

  const _SubjectIsland({
    required this.subject,
    required this.index,
    required this.topicsFuture,
  });

  @override
  Widget build(BuildContext context) {
    final color = SubjectMapPage.colorFor(subject.color, index);
    return FutureBuilder<List<Map<String, dynamic>>>(
      future: topicsFuture,
      builder: (context, snapshot) {
        final topics = snapshot.data ?? const <Map<String, dynamic>>[];
        return Padding(
          padding: const EdgeInsets.only(bottom: 30),
          child: LayoutBuilder(
            builder: (context, constraints) {
              final available = constraints.maxWidth;
              final tileWidth = available < 380 ? 76.0 : 86.0;
              final columns = math.max(2, (available / (tileWidth + 2)).floor()).toInt();
              final rows = <List<Map<String, dynamic>>>[];
              for (var i = 0; i < topics.length; i += columns) {
                rows.add(topics.sublist(
                    i, math.min(i + columns, topics.length).toInt()));
              }
              final rowHeight = tileWidth * 1.08;
              final clusterHeight = rows.isEmpty
                  ? 105.0
                  : rows.length * rowHeight + (rows.length - 1) * 1.0;
              return Column(
                children: [
                  Stack(
                    alignment: Alignment.center,
                    children: [
                      SizedBox(
                        height: clusterHeight,
                        width: double.infinity,
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            if (rows.isEmpty)
                              SizedBox(
                                height: clusterHeight,
                                child: Center(
                                  child: Icon(Icons.add_circle_outline,
                                      size: 36, color: color.withOpacity(.7)),
                                ),
                              )
                            else
                              for (var rowIndex = 0;
                                  rowIndex < rows.length;
                                  rowIndex++)
                                SizedBox(
                                  height: rowHeight,
                                  child: Transform.translate(
                                    offset: Offset(
                                        rowIndex.isOdd ? tileWidth / 2 : 0, 0),
                                    child: Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.center,
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        for (final topic in rows[rowIndex])
                                          _TopicHexTile(
                                            width: tileWidth,
                                            height: tileWidth * 1.08,
                                            color: color,
                                            title: topic['name']?.toString() ??
                                                'Topic',
                                            onTap: () => Navigator.push(
                                              context,
                                              MaterialPageRoute(
                                                builder: (_) =>
                                                    TopicContentScreen(
                                                  topic: topic,
                                                  subject: subject,
                                                ),
                                              ),
                                            ),
                                          ),
                                      ],
                                    ),
                                  ),
                                ),
                          ],
                        ),
                      ),
                      IgnorePointer(
                        child: Container(
                          constraints: BoxConstraints(
                              maxWidth: math.min(available - 24, 340)),
                          padding: const EdgeInsets.symmetric(
                              horizontal: 23, vertical: 10),
                          decoration: BoxDecoration(
                            color: _shade(color, .88),
                            borderRadius: BorderRadius.circular(13),
                            boxShadow: [
                              BoxShadow(
                                color: Colors.black.withOpacity(.28),
                                blurRadius: 13,
                                offset: const Offset(0, 5),
                              ),
                            ],
                            border: Border.all(
                                color: Colors.white.withOpacity(.17),
                                width: 1),
                          ),
                          child: Text(
                            subject.name,
                            textAlign: TextAlign.center,
                            maxLines: 2,
                            overflow: TextOverflow.ellipsis,
                            style: const TextStyle(
                              color: Colors.white,
                              fontSize: 19,
                              fontWeight: FontWeight.w800,
                              height: 1.08,
                              shadows: [
                                Shadow(color: Colors.black26, blurRadius: 5)
                              ],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                  if (snapshot.connectionState == ConnectionState.waiting)
                    Padding(
                      padding: const EdgeInsets.only(top: 5),
                      child: SizedBox(
                        width: 90,
                        child: LinearProgressIndicator(
                          minHeight: 2,
                          color: color,
                          backgroundColor: Colors.white12,
                        ),
                      ),
                    )
                  else if (topics.isEmpty)
                    Padding(
                      padding: const EdgeInsets.only(top: 4),
                      child: Text('No topics yet · add a topic to grow this island',
                          style: TextStyle(
                              color: Colors.white.withOpacity(.65),
                              fontSize: 11)),
                    ),
                ],
              );
            },
          ),
        );
      },
    );
  }
}

class _TopicHexTile extends StatelessWidget {
  final double width;
  final double height;
  final Color color;
  final String title;
  final VoidCallback onTap;

  const _TopicHexTile({
    required this.width,
    required this.height,
    required this.color,
    required this.title,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      height: height,
      child: Material(
        color: Colors.transparent,
        child: InkWell(
          customBorder: const _HexagonBorder(),
          onTap: onTap,
          child: CustomPaint(
            painter: _HexTilePainter(color),
            child: Padding(
              padding: const EdgeInsets.fromLTRB(11, 25, 11, 22),
              child: Center(
                child: Text(
                  title,
                  textAlign: TextAlign.center,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 9.5,
                    fontWeight: FontWeight.w800,
                    height: 1.05,
                    shadows: [Shadow(color: Colors.black45, blurRadius: 3)],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _HexagonBorder extends ShapeBorder {
  const _HexagonBorder();
  @override EdgeInsetsGeometry get dimensions => EdgeInsets.zero;
  @override Path getOuterPath(Rect rect, {TextDirection? textDirection}) =>
      _hexPath(rect);
  @override Path getInnerPath(Rect rect, {TextDirection? textDirection}) =>
      _hexPath(rect.deflate(2));
  @override void paint(Canvas canvas, Rect rect, {TextDirection? textDirection}) {}
  @override ShapeBorder scale(double t) => this;
}

Path _hexPath(Rect rect) {
  final cut = rect.width * .25;
  return Path()
    ..moveTo(rect.left + cut, rect.top)
    ..lineTo(rect.right - cut, rect.top)
    ..lineTo(rect.right, rect.top + rect.height / 2)
    ..lineTo(rect.right - cut, rect.bottom)
    ..lineTo(rect.left + cut, rect.bottom)
    ..lineTo(rect.left, rect.top + rect.height / 2)
    ..close();
}

class _HexTilePainter extends CustomPainter {
  final Color color;
  _HexTilePainter(this.color);

  @override
  void paint(Canvas canvas, Size size) {
    final rect = Offset.zero & size;
    final path = _hexPath(rect.deflate(2));
    final paint = Paint()
      ..shader = LinearGradient(
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
        colors: [_shade(color, 1.28), color, _shade(color, .62)],
        stops: const [0, .52, 1],
      ).createShader(rect);
    canvas.drawShadow(path, Colors.black.withOpacity(.34), 5, true);
    canvas.drawPath(path, paint);

    final topFacet = Path()
      ..moveTo(size.width * .25, 3)
      ..lineTo(size.width * .75, 3)
      ..lineTo(size.width * .5, size.height * .48)
      ..close();
    canvas.drawPath(
        topFacet,
        Paint()..color = Colors.white.withOpacity(.10));
    final leftFacet = Path()
      ..moveTo(3, size.height * .5)
      ..lineTo(size.width * .5, size.height * .48)
      ..lineTo(size.width * .5, size.height - 3)
      ..lineTo(size.width * .25, size.height - 3)
      ..lineTo(3, size.height * .5)
      ..close();
    canvas.drawPath(
        leftFacet,
        Paint()..color = Colors.white.withOpacity(.055));

    canvas.drawPath(
      path,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.1
        ..color = Colors.white.withOpacity(.38),
    );

    final sparkle = Offset(size.width * .73, size.height * .28);
    final starPaint = Paint()..color = Colors.white.withOpacity(.48);
    canvas.drawCircle(sparkle, 2.1, starPaint);
    canvas.drawLine(Offset(sparkle.dx - 8, sparkle.dy),
        Offset(sparkle.dx + 8, sparkle.dy), starPaint..strokeWidth = 1);
    canvas.drawLine(Offset(sparkle.dx, sparkle.dy - 8),
        Offset(sparkle.dx, sparkle.dy + 8), starPaint..strokeWidth = 1);
  }

  @override
  bool shouldRepaint(covariant _HexTilePainter oldDelegate) =>
      oldDelegate.color != color;
}

class _MapBackdrop extends StatelessWidget {
  const _MapBackdrop();
  @override
  Widget build(BuildContext context) => CustomPaint(
        painter: _BackdropPainter(),
        child: const SizedBox.expand(),
      );
}

class _BackdropPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final rect = Offset.zero & size;
    canvas.drawRect(
      rect,
      Paint()
        ..shader = const LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFF382D45), Color(0xFF503B55), Color(0xFF76536C)],
        ).createShader(rect),
    );
    final dots = Paint()..color = Colors.white.withOpacity(.12);
    for (var i = 0; i < 95; i++) {
      final x = (i * 73.0) % size.width;
      final y = (i * 137.0) % size.height;
      canvas.drawCircle(Offset(x, y), i % 5 == 0 ? 1.5 : .7, dots);
    }
  }

  @override
  bool shouldRepaint(covariant _BackdropPainter oldDelegate) => false;
}

class _EmptyMap extends StatelessWidget {
  final String? error;
  const _EmptyMap({this.error});
  @override
  Widget build(BuildContext context) => Center(
        child: Padding(
          padding: const EdgeInsets.all(28),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const Icon(Icons.public_rounded,
                  color: Colors.white70, size: 58),
              const SizedBox(height: 14),
              const Text('Your knowledge world is waiting',
                  style: TextStyle(
                      color: Colors.white,
                      fontSize: 19,
                      fontWeight: FontWeight.bold)),
              const SizedBox(height: 7),
              Text(error ?? 'Create a subject to begin building your islands.',
                  textAlign: TextAlign.center,
                  style: const TextStyle(color: Colors.white70)),
            ],
          ),
        ),
      );
}

Color _shade(Color color, double factor) {
  final hsl = HSLColor.fromColor(color);
  return hsl.withLightness((hsl.lightness * factor).clamp(.08, .88).toDouble()).toColor();
}
