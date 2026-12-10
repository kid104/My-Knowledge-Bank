class AppUser {
  final int userId;
  final String fullName;
  final String email;
  final String username;
  const AppUser({required this.userId, required this.fullName, required this.email, required this.username});

  factory AppUser.fromJson(Map<String, dynamic> json) => AppUser(
    userId: (json['userId'] as num).toInt(),
    fullName: json['fullName']?.toString() ?? '',
    email: json['email']?.toString() ?? '',
    username: json['username']?.toString() ?? '',
  );
}
class AppWorkspace {
  final int workspaceId;
  final String name;
  const AppWorkspace({required this.workspaceId, required this.name});
  factory AppWorkspace.fromJson(Map<String, dynamic> json) => AppWorkspace(
    workspaceId: (json['workspaceId'] as num).toInt(),
    name: json['name']?.toString() ?? 'My Workspace',
  );
}
class Subject {
  final int subjectId;
  final String name;
  final String? description;
  final String? color;
  final String? icon;
  const Subject({required this.subjectId, required this.name, this.description, this.color, this.icon});
  factory Subject.fromJson(Map<String, dynamic> json) => Subject(
    subjectId: (json['subjectId'] as num).toInt(),
    name: json['name']?.toString() ?? 'Untitled',
    description: json['description']?.toString(),
    color: json['color']?.toString(),
    icon: json['icon']?.toString(),
  );
}
