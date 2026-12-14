import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/app_user.dart';
import '../models/app_user.dart' show Subject;
import '../services/api_service.dart';

class AppState extends ChangeNotifier {
  final ApiService api = ApiService();
  AppUser? user;
  AppWorkspace? workspace;
  List<Subject> subjects = [];
  List<Map<String, dynamic>> knowledgeItems = [];
  bool initializing = true;
  bool loadingSubjects = false;
  String? subjectsError;

  bool get isRegistered => user != null && workspace != null;

  Future<void> initialize() async {
    final prefs = await SharedPreferences.getInstance();
    final id = prefs.getInt('userId');
    final workspaceId = prefs.getInt('workspaceId');
    if (id != null && workspaceId != null) {
      user = AppUser(userId: id, fullName: prefs.getString('fullName') ?? '',
        email: prefs.getString('email') ?? '', username: prefs.getString('username') ?? '');
      workspace = AppWorkspace(workspaceId: workspaceId, name: prefs.getString('workspaceName') ?? 'My Workspace');
    }
    initializing = false;
    notifyListeners();
    if (isRegistered) {
      await loadSubjects();
      await loadKnowledgeItems();
    }
  }

  Future<void> register(Map<String, String> values) async {
    final result = await api.register(
      email: values['email']!, username: values['username']!, password: values['password']!,
      fullName: values['fullName']!, workspaceName: values['workspaceName'],
    );
    user = result.user;
    workspace = result.workspace;
    await _saveSession();
    notifyListeners();
    await loadSubjects();
    await loadKnowledgeItems();
  }

  Future<void> login({required String identifier, required String password}) async {
    final result = await api.login(identifier: identifier, password: password);
    user = AppUser.fromJson(result['user'] as Map<String, dynamic>);
    workspace = AppWorkspace.fromJson(result['personalWorkspace'] as Map<String, dynamic>);
    await _saveSession();
    notifyListeners();
    await loadSubjects();
    await loadKnowledgeItems();
  }

  Future<void> _saveSession() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt('userId', user!.userId);
    await prefs.setInt('workspaceId', workspace!.workspaceId);
    await prefs.setString('fullName', user!.fullName);
    await prefs.setString('email', user!.email);
    await prefs.setString('username', user!.username);
    await prefs.setString('workspaceName', workspace!.name);
  }

  Future<void> loadSubjects() async {
    if (workspace == null) return;
    loadingSubjects = true; subjectsError = null; notifyListeners();
    try {
      final rows = await api.getSubjects(workspace!.workspaceId);
      subjects = rows.map(Subject.fromJson).toList();
    } catch (e) { subjectsError = e.toString(); }
    loadingSubjects = false; notifyListeners();
  }

  Future<void> addSubject(String name, String description, String color) async {
    await api.createSubject(workspace!.workspaceId, name: name, description: description, color: color);
    await loadSubjects();
  }


  Future<List<Map<String, dynamic>>> topicsFor(int subjectId) => api.getTopics(subjectId);
  Future<List<Map<String, dynamic>>> itemsForTopic(int topicId) => api.getTopicItems(topicId);

  Future<void> addTopic(int subjectId, String name, String description, {int? parentTopicId}) async {
    await api.createTopic(subjectId, name: name, description: description, parentTopicId: parentTopicId);
  }

  Future<void> deleteSubject(int subjectId) async {
    await api.archiveSubject(subjectId);
    await loadSubjects();
  }

  Future<void> addContent({required int topicId, required String title, required String type, String? summary, String? body, String? url}) async {
    final created = await api.createKnowledgeItem(workspaceId: workspace!.workspaceId, userId: user!.userId,
      title: title, itemType: type, summary: summary, contentText: body, sourceUrl: url);
    await api.assignItemToTopic(workspace!.workspaceId, (created['itemId'] as num).toInt(), topicId);
    await loadKnowledgeItems();
  }

  Future<void> deleteContent(int itemId) async {
    await api.archiveKnowledgeItem(workspace!.workspaceId, itemId);
    await loadKnowledgeItems();
  }

  Future<void> loadKnowledgeItems() async {
    if (workspace == null) return;
    try { knowledgeItems = await api.getKnowledgeItems(workspace!.workspaceId); notifyListeners(); }
    catch (_) { /* show an empty state until the knowledge feature is wired */ }
  }

  Future<void> signOut() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
    user = null; workspace = null; subjects = []; knowledgeItems = [];
    notifyListeners();
  }
}
