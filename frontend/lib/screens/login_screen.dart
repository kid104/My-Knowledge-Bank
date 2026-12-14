import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_colors.dart';
import '../core/app_state.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});
  @override State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  final _identifier = TextEditingController();
  final _password = TextEditingController();
  bool _busy = false;
  bool _obscure = true;
  String? _error;

  @override
  void dispose() { _identifier.dispose(); _password.dispose(); super.dispose(); }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.ink,
      appBar: AppBar(backgroundColor: AppColors.ink, foregroundColor: AppColors.white, title: const Text('Log in')),
      body: Center(child: SingleChildScrollView(padding: const EdgeInsets.all(24), child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 460),
        child: Container(padding: const EdgeInsets.all(28), decoration: BoxDecoration(color: AppColors.darkCard, borderRadius: BorderRadius.circular(24)), child: Form(
          key: _formKey, child: Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
            const Text('Welcome back', style: TextStyle(color: AppColors.white, fontSize: 27, fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            const Text('Log in with your email address or username.', style: TextStyle(color: Colors.white70)),
            const SizedBox(height: 24),
            TextFormField(controller: _identifier, keyboardType: TextInputType.emailAddress, style: const TextStyle(color: AppColors.white),
              decoration: _decoration('Email or username'), validator: (v) => v == null || v.trim().isEmpty ? 'Enter your email or username' : null),
            const SizedBox(height: 14),
            TextFormField(controller: _password, obscureText: _obscure, style: const TextStyle(color: AppColors.white),
              decoration: _decoration('Password').copyWith(suffixIcon: IconButton(onPressed: () => setState(() => _obscure = !_obscure), icon: Icon(_obscure ? Icons.visibility : Icons.visibility_off, color: Colors.white70))),
              validator: (v) => v == null || v.isEmpty ? 'Enter your password' : null,
              onFieldSubmitted: (_) => _submit()),
            if (_error != null) Padding(padding: const EdgeInsets.only(top: 14), child: Text(_error!, style: const TextStyle(color: AppColors.error))),
            const SizedBox(height: 22),
            FilledButton(onPressed: _busy ? null : _submit, style: FilledButton.styleFrom(backgroundColor: AppColors.orange, foregroundColor: AppColors.white, padding: const EdgeInsets.symmetric(vertical: 16)),
              child: _busy ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(strokeWidth: 2)) : const Text('Log in')),
          ]),
        )),
      ))),
    );
  }

  InputDecoration _decoration(String label) => InputDecoration(labelText: label, labelStyle: const TextStyle(color: Colors.white70), filled: true, fillColor: AppColors.darkField, border: OutlineInputBorder(borderRadius: BorderRadius.circular(13), borderSide: BorderSide.none));

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() { _busy = true; _error = null; });
    try {
      await context.read<AppState>().login(identifier: _identifier.text.trim(), password: _password.text);
      if (mounted) Navigator.of(context).pop(true);
    } catch (e) {
      if (mounted) setState(() => _error = e.toString().replaceFirst('Exception: ', ''));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }
}
