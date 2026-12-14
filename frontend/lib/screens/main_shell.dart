import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_state.dart';
import '../core/app_colors.dart';
import '../core/app_theme.dart';
import '../widgets/subject_map.dart';
import 'topic_content_screen.dart';

enum Destination { overview, library, subjects, explore, learning, concepts, ai }

class MainShell extends StatefulWidget {
  const MainShell({super.key});
  @override State<MainShell> createState() => _MainShellState();
}
class _MainShellState extends State<MainShell> {
  Destination selected = Destination.overview;
  @override Widget build(BuildContext context) {
    final isAndroid = Theme.of(context).platform == TargetPlatform.android;
    final width = MediaQuery.sizeOf(context).width;
    final showRail = width >= 760;
    final pages = <Widget>[
      _Overview(onExplore: () => setState(() => selected = Destination.explore)),
      const _LibraryPage(), const _SubjectsPage(), const SubjectMapPage(),
      const _ComingSoonPage(title: 'Learning Paths', icon: Icons.route_rounded, subtitle: 'Build structured journeys through what you want to learn.'),
      const _ComingSoonPage(title: 'Concepts', icon: Icons.hub_rounded, subtitle: 'Connect ideas and discover relationships between concepts.'),
      const _ComingSoonPage(title: 'AI Studio', icon: Icons.auto_awesome_rounded, subtitle: 'AI-assisted learning and knowledge generation will be connected here.'),
    ];
    if (isAndroid && width < 760) {
      return Scaffold(body: SafeArea(child: selected == Destination.overview ? const _AndroidHome() : pages[selected.index]),
        bottomNavigationBar: NavigationBar(
          selectedIndex: selected == Destination.overview ? 0 : selected == Destination.explore ? 1 : 2,
          onDestinationSelected: (i) => setState(() => selected = [Destination.overview, Destination.explore, Destination.library][i]),
          destinations: const [
            NavigationDestination(icon: Icon(Icons.home_outlined), selectedIcon: Icon(Icons.home), label: 'Home'),
            NavigationDestination(icon: Icon(Icons.explore_outlined), selectedIcon: Icon(Icons.explore), label: 'Explore'),
            NavigationDestination(icon: Icon(Icons.book_outlined), selectedIcon: Icon(Icons.book), label: 'Library'),
          ],
        ),
      );
    }
    return Scaffold(
      body: Row(children: [
        NavigationRail(
          extended: width >= 1120, minExtendedWidth: 224, backgroundColor: AppColors.ink,
          selectedIndex: selected.index,
          onDestinationSelected: (i) => setState(() => selected = Destination.values[i]),
          leading: Padding(padding: const EdgeInsets.fromLTRB(12, 24, 12, 30), child: Row(children: [
            const Icon(Icons.auto_stories_rounded, color: AppColors.orange, size: 30),
            if (width >= 1120) const SizedBox(width: 10),
            if (width >= 1120) const Text('Knowledge Bank', style: TextStyle(fontWeight: FontWeight.w800, fontSize: 16)),
          ])),
          destinations: const [
            NavigationRailDestination(icon: Icon(Icons.dashboard_outlined), selectedIcon: Icon(Icons.dashboard), label: Text('Overview')),
            NavigationRailDestination(icon: Icon(Icons.library_books_outlined), selectedIcon: Icon(Icons.library_books), label: Text('Knowledge Library')),
            NavigationRailDestination(icon: Icon(Icons.category_outlined), selectedIcon: Icon(Icons.category), label: Text('Subjects & Topics')),
            NavigationRailDestination(icon: Icon(Icons.hub_outlined), selectedIcon: Icon(Icons.hub), label: Text('Explore Knowledge')),
            NavigationRailDestination(icon: Icon(Icons.route_outlined), selectedIcon: Icon(Icons.route), label: Text('Learning Paths')),
            NavigationRailDestination(icon: Icon(Icons.account_tree_outlined), selectedIcon: Icon(Icons.account_tree), label: Text('Concepts')),
            NavigationRailDestination(icon: Icon(Icons.auto_awesome_outlined), selectedIcon: Icon(Icons.auto_awesome), label: Text('AI Studio')),
          ],
        ),
        const VerticalDivider(width: 1),
        Expanded(child: pages[selected.index]),
      ]),
    );
  }
}

class _AndroidHome extends StatelessWidget {
  const _AndroidHome();
  @override Widget build(BuildContext context) => const SubjectMapPage(showHeader: true);
}

class _Overview extends StatelessWidget {
  final VoidCallback onExplore;
  const _Overview({required this.onExplore});
  @override Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    return Scaffold(appBar: AppBar(title: const Text('Knowledge Bank'), actions: [
      IconButton(tooltip: 'Explore Knowledge', onPressed: onExplore, icon: const Icon(Icons.hub_outlined)),
      IconButton(tooltip: 'Sign out', onPressed: () => state.signOut(), icon: const Icon(Icons.logout)),
    ]),
    body: ListView(padding: const EdgeInsets.all(24), children: [
      Container(padding: const EdgeInsets.all(28), decoration: BoxDecoration(gradient: const LinearGradient(colors: [Color(0xFF315B78), Color(0xFF477E9F)]), borderRadius: BorderRadius.circular(24)), child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text('Welcome back, ${state.user?.fullName.split(' ').first ?? 'Learner'}', style: const TextStyle(color: Colors.white, fontSize: 27, fontWeight: FontWeight.bold)),
        const SizedBox(height: 8), const Text('Your ideas, knowledge, and learning journey in one place.', style: TextStyle(color: Colors.white70)),
        const SizedBox(height: 20), FilledButton.icon(onPressed: onExplore, icon: const Icon(Icons.explore), label: const Text('Explore your knowledge map'), style: FilledButton.styleFrom(backgroundColor: AppColors.orange, foregroundColor: Colors.white)),
      ])),
      const SizedBox(height: 24),
      LayoutBuilder(builder: (context, c) {
        final count = c.maxWidth > 800 ? 4 : 2;
        return GridView.count(shrinkWrap: true, physics: const NeverScrollableScrollPhysics(), crossAxisCount: count, crossAxisSpacing: 14, mainAxisSpacing: 14, childAspectRatio: 1.5, children: [
          _StatCard(icon: Icons.category, title: 'Subjects', value: '${state.subjects.length}', color: const Color(0xFF75B843)),
          _StatCard(icon: Icons.book, title: 'Knowledge items', value: '${state.knowledgeItems.length}', color: const Color(0xFF2786D8)),
          const _StatCard(icon: Icons.route, title: 'Learning paths', value: '—', color: Color(0xFFE3B52B)),
          const _StatCard(icon: Icons.hub, title: 'Concepts', value: '—', color: Color(0xFF9562C9)),
        ]);
      }),
      const SizedBox(height: 24), const Text('Continue exploring', style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
      const SizedBox(height: 12), OutlinedButton.icon(onPressed: onExplore, icon: const Icon(Icons.hub), label: const Text('Open Explore Knowledge')),
    ]));
  }
}

class _StatCard extends StatelessWidget {
  final IconData icon; final String title, value; final Color color;
  const _StatCard({required this.icon, required this.title, required this.value, required this.color});
  @override Widget build(BuildContext context) => Card(child: Padding(padding: const EdgeInsets.all(16), child: Column(crossAxisAlignment: CrossAxisAlignment.start, mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
    Icon(icon, color: color, size: 25), Text(value, style: const TextStyle(fontSize: 25, fontWeight: FontWeight.bold)), Text(title, style: TextStyle(color: Theme.of(context).colorScheme.onSurfaceVariant)),
  ])));
}

class _LibraryPage extends StatelessWidget {
  const _LibraryPage();
  @override Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    return Scaffold(appBar: AppBar(title: const Text('Knowledge Library')), body: state.knowledgeItems.isEmpty
      ? const Center(child: Text('No knowledge items yet. Your saved knowledge will appear here.'))
      : ListView.builder(padding: const EdgeInsets.all(16), itemCount: state.knowledgeItems.length, itemBuilder: (context, i) {
          final item = state.knowledgeItems[i];
          return Card(child: ListTile(leading: const CircleAvatar(child: Icon(Icons.article_outlined)), title: Text(item['title']?.toString() ?? 'Untitled'), subtitle: Text(item['summary']?.toString() ?? item['itemType']?.toString() ?? 'Knowledge item')));
        }));
  }
}
class _SubjectsPage extends StatelessWidget {
  const _SubjectsPage();
  @override Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    return Scaffold(appBar: AppBar(title: const Text('Subjects & Topics'), actions: [IconButton(onPressed: state.loadSubjects, icon: const Icon(Icons.refresh))]),
      floatingActionButton: FloatingActionButton.extended(onPressed: () => showDialog(context: context, builder: (_) => const _AddSubjectDialog()), icon: const Icon(Icons.add), label: const Text('Add subject')),
      body: state.subjects.isEmpty ? Center(child: state.loadingSubjects ? const CircularProgressIndicator() : Text(state.subjectsError ?? 'No subjects yet. Add your first subject.')) :
        ListView.builder(padding: const EdgeInsets.all(16), itemCount: state.subjects.length, itemBuilder: (context, i) {
          final s = state.subjects[i]; return Card(child: ListTile(leading: CircleAvatar(backgroundColor: SubjectMapPage.colorFor(s.color, i), child: const Icon(Icons.category, color: Colors.white)), title: Text(s.name), subtitle: Text(s.description ?? 'Tap to open topics'), trailing: const Icon(Icons.chevron_right), onTap: () => Navigator.push(context, MaterialPageRoute(builder: (_) => SubjectTopicsScreen(subject: s))),));
        }));
  }
}
class _AddSubjectDialog extends StatefulWidget {
  const _AddSubjectDialog();
  @override State<_AddSubjectDialog> createState() => _AddSubjectDialogState();
}
class _AddSubjectDialogState extends State<_AddSubjectDialog> {
  final name = TextEditingController(), description = TextEditingController();
  bool busy = false; String? error;
  @override Widget build(BuildContext context) => AlertDialog(title: const Text('New subject'), content: Column(mainAxisSize: MainAxisSize.min, children: [
    TextField(controller: name, decoration: const InputDecoration(labelText: 'Subject name')),
    TextField(controller: description, decoration: const InputDecoration(labelText: 'Description')),
    if (error != null) Text(error!, style: const TextStyle(color: Colors.red)),
  ]), actions: [
    TextButton(onPressed: () => Navigator.pop(context), child: const Text('Cancel')),
    FilledButton(onPressed: busy ? null : () async {
      if (name.text.trim().isEmpty) { setState(() => error = 'Enter a name'); return; }
      setState(() => busy = true);
      try { await context.read<AppState>().addSubject(name.text.trim(), description.text.trim(), '#75B843'); if (context.mounted) Navigator.pop(context); }
      catch (e) { setState(() { error = e.toString(); busy = false; }); }
    }, child: const Text('Create')),
  ]);
}
class _ComingSoonPage extends StatelessWidget {
  final String title, subtitle; final IconData icon;
  const _ComingSoonPage({required this.title, required this.subtitle, required this.icon});
  @override Widget build(BuildContext context) => Scaffold(appBar: AppBar(title: Text(title)), body: Center(child: ConstrainedBox(constraints: const BoxConstraints(maxWidth: 420), child: Column(mainAxisSize: MainAxisSize.min, children: [
    Icon(icon, size: 64, color: AppColors.orange), const SizedBox(height: 16), Text(title, style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold)), const SizedBox(height: 8), Text(subtitle, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.muted)),
  ]))));
}
