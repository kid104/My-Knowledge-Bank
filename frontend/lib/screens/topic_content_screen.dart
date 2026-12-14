import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_state.dart';
import '../models/app_user.dart';
import '../widgets/subject_map.dart';


class SubjectTopicsScreen extends StatefulWidget {
  final Subject subject;

  const SubjectTopicsScreen({
    super.key,
    required this.subject,
  });

  @override
  State<SubjectTopicsScreen> createState() => _SubjectTopicsScreenState();
}

class _SubjectTopicsScreenState extends State<SubjectTopicsScreen> {
  late Future<List<Map<String, dynamic>>> future;

  @override
  void initState() {
    super.initState();
    future = context.read<AppState>().topicsFor(
          widget.subject.subjectId,
        );
  }

  void refresh() {
    setState(() {
      future = context.read<AppState>().topicsFor(
            widget.subject.subjectId,
          );
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.subject.name),
        actions: [
          IconButton(
            onPressed: refresh,
            icon: const Icon(Icons.refresh),
          ),
          IconButton(
            tooltip: 'Delete subject',
            onPressed: () => _deleteSubject(context),
            icon: const Icon(Icons.delete_outline),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => _addTopic(context),
        icon: const Icon(Icons.add),
        label: const Text('Add topic'),
      ),
      body: FutureBuilder<List<Map<String, dynamic>>>(
        future: future,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }

          if (snapshot.hasError) {
            return Center(child: Text('${snapshot.error}'));
          }

          final rows = snapshot.data ?? [];

          final top = rows.where((e) => e['parentTopicId'] == null).toList();

          if (top.isEmpty) {
            return const Center(
              child: Text('No topics yet. Add your first topic.'),
            );
          }

          return ListView(
            padding: const EdgeInsets.all(16),
            children: [
              for (final topic in top)
                Card(
                  child: ListTile(
                    leading: const CircleAvatar(
                      child: Icon(Icons.grid_view_rounded),
                    ),
                    title: Text('${topic['name']}'),
                    subtitle: Text(
                      '${rows.where((e) => e['parentTopicId'] == topic['topicId']).length} subtopics',
                    ),
                    trailing: PopupMenuButton<String>(
                      onSelected: (value) {
                        if (value == 'delete') {
                          _deleteTopic(context, topic);
                        } else {
                          _addTopic(
                            context,
                            parentId: (topic['topicId'] as num).toInt(),
                          );
                        }
                      },
                      itemBuilder: (_) => const [
                        PopupMenuItem(
                          value: 'add',
                          child: Text('Add subtopic'),
                        ),
                        PopupMenuItem(
                          value: 'delete',
                          child: Text('Delete topic'),
                        ),
                      ],
                    ),
                    onTap: () {
                      Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (_) => TopicContentScreen(
                            topic: topic,
                            subject: widget.subject,
                          ),
                        ),
                      ).then((_) => refresh());
                    },
                  ),
                ),
            ],
          );
        },
      ),
    );
  }

  Future<void> _addTopic(
    BuildContext context, {
    int? parentId,
  }) async {
    final controller = TextEditingController();

    final name = await showDialog<String>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(
          parentId == null ? 'Add topic' : 'Add subtopic',
        ),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: const InputDecoration(labelText: 'Name'),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(
              ctx,
              controller.text.trim(),
            ),
            child: const Text('Create'),
          ),
        ],
      ),
    );

    if (name == null || name.isEmpty) return;

    try {
      await context.read<AppState>().addTopic(
            widget.subject.subjectId,
            name,
            '',
            parentTopicId: parentId,
          );

      refresh();
    } catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$e')),
        );
      }
    }
  }

  Future<void> _deleteSubject(BuildContext context) async {
    final confirmed = await _confirm(
      context,
      'Delete ${widget.subject.name}?',
      'The subject will be archived and hidden from your knowledge map.',
    );

    if (!confirmed) return;

    try {
      await context.read<AppState>().deleteSubject(
            widget.subject.subjectId,
          );

      if (context.mounted) {
        Navigator.pop(context);
      }
    } catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$e')),
        );
      }
    }
  }

  Future<void> _deleteTopic(
    BuildContext context,
    Map<String, dynamic> topic,
  ) async {
    final confirmed = await _confirm(
      context,
      'Delete ${topic['name']}?',
      'This topic will be archived.',
    );

    if (!confirmed) return;

    try {
      await context.read<AppState>().api.archiveTopic(
            (topic['topicId'] as num).toInt(),
          );

      refresh();
    } catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$e')),
        );
      }
    }
  }
}

class TopicContentScreen extends StatefulWidget {
  final Map<String, dynamic> topic;
  final Subject subject;

  const TopicContentScreen({
    super.key,
    required this.topic,
    required this.subject,
  });

  @override
  State<TopicContentScreen> createState() => _TopicContentScreenState();
}

class _TopicContentScreenState extends State<TopicContentScreen> {
  String filter = 'ALL';

  late Future<List<Map<String, dynamic>>> future;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    future = context.read<AppState>().itemsForTopic(
          (widget.topic['topicId'] as num).toInt(),
        );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('${widget.topic['name']}'),
        actions: [
          IconButton(
            onPressed: () {
              setState(_reload);
            },
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => _add(context),
        icon: const Icon(Icons.add),
        label: const Text('Add content'),
      ),
      body: Column(
        children: [
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.all(12),
            child: Row(
              children: [
                for (final f in [
                  'ALL',
                  'NOTE',
                  'FILE',
                  'VIDEO',
                  'LINK',
                  'ARTICLE',
                ])
                  Padding(
                    padding: const EdgeInsets.only(right: 8),
                    child: ChoiceChip(
                      label: Text(
                        f == 'ALL'
                            ? 'All'
                            : f[0] + f.substring(1).toLowerCase(),
                      ),
                      selected: filter == f,
                      onSelected: (_) {
                        setState(() => filter = f);
                      },
                    ),
                  ),
              ],
            ),
          ),
          Expanded(
            child: FutureBuilder<List<Map<String, dynamic>>>(
              future: future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(
                    child: CircularProgressIndicator(),
                  );
                }

                if (snapshot.hasError) {
                  return Center(
                    child: Text('${snapshot.error}'),
                  );
                }

                final items = (snapshot.data ?? [])
                    .where(
                      (e) => filter == 'ALL' || e['itemType'] == filter,
                    )
                    .toList();

                if (items.isEmpty) {
                  return Center(
                    child: Text(
                      filter == 'ALL'
                          ? 'No content in this topic yet.'
                          : 'No ${filter.toLowerCase()} content yet.',
                    ),
                  );
                }

                return ListView.builder(
                  itemCount: items.length,
                  itemBuilder: (context, index) {
                    final item = items[index];

                    return Card(
                      child: ListTile(
                        leading: Icon(
                          _icon(
                            item['itemType']?.toString() ?? '',
                          ),
                        ),
                        title: Text(
                          item['title']?.toString() ?? 'Untitled',
                        ),
                        subtitle: Text(
                          item['summary']?.toString() ??
                              item['itemType']?.toString() ??
                              '',
                        ),
                        trailing: PopupMenuButton<String>(
                          onSelected: (value) {
                            if (value == 'delete') {
                              _delete(context, item);
                            }
                          },
                          itemBuilder: (_) => const [
                            PopupMenuItem(
                              value: 'delete',
                              child: Text('Delete'),
                            ),
                          ],
                        ),
                      ),
                    );
                  },
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  IconData _icon(String type) {
    return switch (type) {
      'VIDEO' => Icons.play_circle_outline,
      'LINK' => Icons.link,
      'FILE' => Icons.attach_file,
      'NOTE' => Icons.sticky_note_2_outlined,
      _ => Icons.article_outlined,
    };
  }

  Future<void> _add(BuildContext context) async {
    final title = TextEditingController();
    final summary = TextEditingController();
    final body = TextEditingController();
    final url = TextEditingController();

    String type = 'NOTE';

    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setD) => AlertDialog(
          title: const Text('Add knowledge'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(
                  controller: title,
                  decoration: const InputDecoration(
                    labelText: 'Title',
                  ),
                ),
                DropdownButtonFormField<String>(
                  initialValue: type,
                  decoration: const InputDecoration(
                    labelText: 'Type',
                  ),
                  items: const [
                    'NOTE',
                    'LINK',
                    'VIDEO',
                    'FILE',
                    'ARTICLE',
                  ].map((e) {
                    return DropdownMenuItem(
                      value: e,
                      child: Text(e),
                    );
                  }).toList(),
                  onChanged: (value) {
                    setD(() => type = value ?? 'NOTE');
                  },
                ),
                TextField(
                  controller: summary,
                  decoration: const InputDecoration(
                    labelText: 'Summary',
                  ),
                ),
                if (type == 'NOTE' || type == 'ARTICLE')
                  TextField(
                    controller: body,
                    maxLines: 5,
                    decoration: const InputDecoration(
                      labelText: 'Content',
                    ),
                  ),
                if (type == 'LINK' || type == 'VIDEO' || type == 'FILE')
                  TextField(
                    controller: url,
                    decoration: const InputDecoration(
                      labelText: 'URL',
                    ),
                  ),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx, false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(ctx, true),
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );

    if (ok != true || title.text.trim().isEmpty) return;

    try {
      await context.read<AppState>().addContent(
            topicId: (widget.topic['topicId'] as num).toInt(),
            title: title.text.trim(),
            type: type,
            summary: summary.text.trim(),
            body: body.text,
            url: url.text.trim(),
          );

      if (mounted) {
        setState(_reload);
      }
    } catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$e')),
        );
      }
    }
  }

  Future<void> _delete(
    BuildContext context,
    Map<String, dynamic> item,
  ) async {
    final confirmed = await _confirm(
      context,
      'Delete ${item['title']}?',
      'This content item will be archived.',
    );

    if (!confirmed) return;

    try {
      await context.read<AppState>().deleteContent(
            (item['itemId'] as num).toInt(),
          );

      if (mounted) {
        setState(_reload);
      }
    } catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text('$e')),
        );
      }
    }
  }
}

Future<bool> _confirm(
  BuildContext context,
  String title,
  String message,
) async {
  return await showDialog<bool>(
        context: context,
        builder: (ctx) => AlertDialog(
          title: Text(title),
          content: Text(message),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx, false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(ctx, true),
              child: const Text('Delete'),
            ),
          ],
        ),
      ) ??
      false;
}


