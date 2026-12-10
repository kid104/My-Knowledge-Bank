import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../core/app_state.dart';
import 'main_shell.dart';
import 'register_screen.dart';

class AppGate extends StatelessWidget {
  const AppGate({super.key});
  @override
  Widget build(BuildContext context) {
    final state = context.watch<AppState>();
    if (state.initializing) return const Scaffold(body: Center(child: CircularProgressIndicator()));
    return state.isRegistered ? const MainShell() : const RegisterScreen();
  }
}
