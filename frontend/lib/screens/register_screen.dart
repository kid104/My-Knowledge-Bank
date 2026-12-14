import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_state.dart';

import 'login_screen.dart';
import '../core/app_colors.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});
  @override State<RegisterScreen> createState() => _RegisterScreenState();
}
class _RegisterScreenState extends State<RegisterScreen> {
  final formKey = GlobalKey<FormState>();
  final fullName = TextEditingController(), email = TextEditingController(),
    username = TextEditingController(), password = TextEditingController(),
    workspace = TextEditingController(text: 'My Knowledge Space');
  bool busy = false, obscure = true;
  String? error;

  @override void dispose() { fullName.dispose(); email.dispose(); username.dispose(); password.dispose(); workspace.dispose(); super.dispose(); }

  @override Widget build(BuildContext context) {
    final wide = MediaQuery.sizeOf(context).width > 760;
    return Scaffold(
      backgroundColor: AppColors.ink,
      body: Center(child: SingleChildScrollView(padding: const EdgeInsets.all(24), child:
        ConstrainedBox(constraints: const BoxConstraints(maxWidth: 980), child:
          wide ? Row(children: [Expanded(child: _brand()), const SizedBox(width: 48), Expanded(child: _form())]) : Column(children: [_brand(), const SizedBox(height: 28), _form()])))),
    );
  }

  Widget _brand() => Padding(padding: const EdgeInsets.all(20), child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
    const Text('Knowledge Bank', style: TextStyle(color: AppColors.white, fontSize: 38, fontWeight: FontWeight.w800)),
    const SizedBox(height: 12),
    Text('Build a space for everything you learn.', style: TextStyle(color: AppColors.textOnDarkMuted, fontSize: 18)),
    const SizedBox(height: 34),
    const Wrap(spacing: 10, runSpacing: 10, children: [
      _Pill('Science', Color(0xFF75B843)), _Pill('Technology', Color(0xFF2786D8)),
      _Pill('History', Color(0xFFE4B72D)), _Pill('Philosophy', Color(0xFF8B5BCB)),
      _Pill('Literature', Color(0xFFC05A9F)), _Pill('Arts', Color(0xFFE87942)),
    ]),
  ]));

  Widget _form() => Container(padding: const EdgeInsets.all(26), decoration: BoxDecoration(color: const Color(0xFF303030), borderRadius: BorderRadius.circular(24)), child:
    Form(key: formKey, child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
      const Text('Create your space', style: TextStyle(color: Colors.white, fontSize: 24, fontWeight: FontWeight.bold)),
      const SizedBox(height: 6), Text('Your personal knowledge journey starts here.', style: TextStyle(color: Colors.white.withOpacity(.65))),
      const SizedBox(height: 22),
      _field(fullName, 'Full name', validator: _required),
      const SizedBox(height: 12), _field(email, 'Email', validator: (v) => v == null || !v.contains('@') ? 'Enter a valid email' : null, keyboard: TextInputType.emailAddress),
      const SizedBox(height: 12), _field(username, 'Username', validator: (v) => v == null || v.trim().length < 3 ? 'At least 3 characters' : null),
      const SizedBox(height: 12), _field(password, 'Password (8+ characters)', obscure: obscure, validator: (v) => v == null || v.length < 8 ? 'At least 8 characters' : null,
        suffix: IconButton(onPressed: () => setState(() => obscure = !obscure), icon: Icon(obscure ? Icons.visibility : Icons.visibility_off, color: Colors.white70))),
      const SizedBox(height: 12), _field(workspace, 'Workspace name'),
      if (error != null) Padding(padding: const EdgeInsets.only(top: 12), child: Text(error!, style: const TextStyle(color: Color(0xFFFF8B78)))),
      const SizedBox(height: 20),
      FilledButton(onPressed: busy ? null : _submit, style: FilledButton.styleFrom(backgroundColor: AppColors.orange, foregroundColor: Colors.white, padding: const EdgeInsets.symmetric(vertical: 17)), child: busy ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2)) : const Text('Create my Knowledge Bank')),
      const SizedBox(height: 10), Text('Prototype: authentication is intentionally deferred. Registration creates your backend user and workspace.', style: TextStyle(color: Colors.white.withOpacity(.48), fontSize: 11)),
    TextButton(
              onPressed: () async {
                final loggedIn = await Navigator.push<bool>(
                  context,
                  MaterialPageRoute(
                    builder: (_) => const LoginScreen(),
                  ),
                );

                if (loggedIn == true && context.mounted) {
                  // Navigate to your existing main application screen.
                  // Use the same navigation logic as after successful registration.
                }
              },
              child: const Text(
                'Already have an account? Log In',
              ),
            ),
          ])));

  String? _required(String? v) => v == null || v.trim().isEmpty ? 'Required' : null;
  Widget _field(TextEditingController c, String label, {String? Function(String?)? validator, bool obscure = false, TextInputType? keyboard, Widget? suffix}) =>
    TextFormField(controller: c, validator: validator, obscureText: obscure, keyboardType: keyboard, style: const TextStyle(color: Colors.white),
      decoration: InputDecoration(labelText: label, labelStyle: const TextStyle(color: Colors.white70), filled: true, fillColor: const Color(0xFF414141),
        border: OutlineInputBorder(borderRadius: BorderRadius.circular(13), borderSide: BorderSide.none), suffixIcon: suffix));
  Future<void> _submit() async {
    if (!formKey.currentState!.validate()) return;
    setState(() { busy = true; error = null; });
    try {
      await context.read<AppState>().register({'fullName': fullName.text.trim(), 'email': email.text.trim(),
        'username': username.text.trim(), 'password': password.text, 'workspaceName': workspace.text.trim()});
    } catch (e) { setState(() => error = e.toString().replaceFirst('Exception: ', '')); }
    if (mounted) setState(() => busy = false);
  }
}
class _Pill extends StatelessWidget {
  final String label; final Color color;
  const _Pill(this.label, this.color);
  @override Widget build(BuildContext context) => Chip(label: Text(label, style: const TextStyle(color: Colors.white, fontWeight: FontWeight.w600)), backgroundColor: color, side: BorderSide.none);
}
