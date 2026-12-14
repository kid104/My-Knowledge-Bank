import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;
import '../models/app_user.dart';

class ApiService {
  static const String _configuredBaseUrl = String.fromEnvironment('API_BASE_URL');
  static String get baseUrl {
    if (_configuredBaseUrl.isNotEmpty) return _configuredBaseUrl;
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8080/api'; // Android emulator -> host machine
    }
    return 'http://localhost:8080/api';
  }
  static Uri _uri(String path) => Uri.parse('$baseUrl$path');

  Future<Map<String, dynamic>> health() async {
    final response = await http.get(_uri('/system/health')).timeout(const Duration(seconds: 12));
    return _decodeMap(response);
  }

  Future<({AppUser user, AppWorkspace workspace})> register({
    required String email, required String username, required String password,
    required String fullName, String? workspaceName,
  }) async {
    final response = await http.post(
      _uri('/users/register'),
      headers: {'Content-Type': 'application/json', 'Accept': 'application/json'},
      body: jsonEncode({
        'email': email, 'username': username, 'password': password,
        'fullName': fullName, 'workspaceName': workspaceName,
      }),
    ).timeout(const Duration(seconds: 20));
    final data = _decodeMap(response);
    return (user: AppUser.fromJson(data['user'] as Map<String, dynamic>),
      workspace: AppWorkspace.fromJson(data['personalWorkspace'] as Map<String, dynamic>));
  }

  Future<Map<String, dynamic>> login({
    required String identifier,
    required String password,
  }) async {
    final response = await http.post(
      _uri('/users/login'),
      headers: {'Content-Type': 'application/json', 'Accept': 'application/json'},
      body: jsonEncode({'identifier': identifier.trim(), 'password': password}),
    ).timeout(const Duration(seconds: 20));
    return _decodeMap(response);
  }

  Future<List<Map<String, dynamic>>> getSubjects(int workspaceId) async {
    final response = await http.get(_uri('/workspaces/$workspaceId/subjects'))
      .timeout(const Duration(seconds: 15));
    return _decodeList(response);
  }

  Future<Map<String, dynamic>> createSubject(int workspaceId, {
    required String name, String? description, required String color,
  }) async {
    final response = await http.post(_uri('/workspaces/$workspaceId/subjects'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'name': name, 'description': description, 'color': color, 'icon': 'auto', 'displayOrder': 0}))
      .timeout(const Duration(seconds: 15));
    return _decodeMap(response);
  }

  Future<List<Map<String, dynamic>>> getKnowledgeItems(int workspaceId) async {
    final response = await http.get(_uri('/workspaces/$workspaceId/knowledge-items'))
      .timeout(const Duration(seconds: 15));
    return _decodeList(response);
  }


  Future<List<Map<String, dynamic>>> getTopics(int subjectId) async {
    final response = await http.get(_uri('/subjects/$subjectId/topics')).timeout(const Duration(seconds: 15));
    return _decodeList(response);
  }

  Future<Map<String, dynamic>> createTopic(int subjectId, {required String name, String? description, int? parentTopicId}) async {
    final response = await http.post(_uri('/subjects/$subjectId/topics'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'name': name, 'description': description, 'parentTopicId': parentTopicId, 'displayOrder': 0}))
      .timeout(const Duration(seconds: 15));
    return _decodeMap(response);
  }

  Future<void> archiveSubject(int subjectId) async {
    final response = await http.delete(_uri('/subjects/$subjectId')).timeout(const Duration(seconds: 15));
    if (response.statusCode < 200 || response.statusCode >= 300) throw Exception('Could not delete subject (${response.statusCode}): ${response.body}');
  }

  Future<void> archiveTopic(int topicId) async {
    final response = await http.delete(_uri('/topics/$topicId')).timeout(const Duration(seconds: 15));
    if (response.statusCode < 200 || response.statusCode >= 300) throw Exception('Could not delete topic (${response.statusCode}): ${response.body}');
  }

  Future<List<Map<String, dynamic>>> getTopicItems(int topicId) async {
    final response = await http.get(_uri('/topics/$topicId/knowledge-items')).timeout(const Duration(seconds: 15));
    return _decodeList(response);
  }

  Future<Map<String, dynamic>> createKnowledgeItem({required int workspaceId, required int userId, required String title, required String itemType, String? summary, String? contentText, String? sourceUrl}) async {
    final response = await http.post(_uri('/knowledge-items'), headers: {'Content-Type': 'application/json'}, body: jsonEncode({
      'workspaceId': workspaceId, 'createdByUserId': userId, 'title': title, 'summary': summary,
      'itemType': itemType, 'itemStatus': 'ACTIVE', 'sourceUrl': sourceUrl,
      'contentFormat': 'MARKDOWN', 'contentText': contentText, 'favorite': false
    })).timeout(const Duration(seconds: 20));
    return _decodeMap(response);
  }

  Future<void> assignItemToTopic(int workspaceId, int itemId, int topicId) async {
    final response = await http.put(_uri('/workspaces/$workspaceId/knowledge-items/$itemId/topics'),
      headers: {'Content-Type': 'application/json'}, body: jsonEncode({'ids': [topicId]})).timeout(const Duration(seconds: 15));
    if (response.statusCode < 200 || response.statusCode >= 300) throw Exception('Could not assign topic (${response.statusCode}): ${response.body}');
  }

  Future<void> archiveKnowledgeItem(int workspaceId, int itemId) async {
    final response = await http.delete(_uri('/workspaces/$workspaceId/knowledge-items/$itemId')).timeout(const Duration(seconds: 15));
    if (response.statusCode < 200 || response.statusCode >= 300) throw Exception('Could not delete content (${response.statusCode}): ${response.body}');
  }

  Map<String, dynamic> _decodeMap(http.Response response) {
    final body = response.body.isEmpty ? '{}' : response.body;
    final decoded = jsonDecode(body);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      final message = decoded is Map ? (decoded['message'] ?? decoded['error'] ?? decoded['detail']) : null;
      throw Exception(message?.toString() ?? 'Request failed (${response.statusCode}): $body');
    }
    if (decoded is Map<String, dynamic>) return decoded;
    throw Exception('Unexpected server response.');
  }

  List<Map<String, dynamic>> _decodeList(http.Response response) {
    final decoded = jsonDecode(response.body);
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw Exception('Request failed (${response.statusCode}): ${response.body}');
    }
    if (decoded is List) return decoded.cast<Map<String, dynamic>>();
    throw Exception('Unexpected list response.');
  }
}
