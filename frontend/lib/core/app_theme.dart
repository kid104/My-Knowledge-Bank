import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class AppColors {
  static const ink = Color(0xFF242424);
  static const canvas = Color(0xFFF5F6F8);
  static const orange = Color(0xFFF15A35);
  static const blue = Color(0xFF315B78);
  static const muted = Color(0xFF89919B);
  static const card = Color(0xFFFFFFFF);
  static const darkCard = Color(0xFF303030);
}

class AppTheme {
  static ThemeData get light => ThemeData(
    useMaterial3: true,
    colorScheme: ColorScheme.fromSeed(seedColor: AppColors.blue, brightness: Brightness.light),
    scaffoldBackgroundColor: AppColors.canvas,
    textTheme: GoogleFonts.interTextTheme(),
    appBarTheme: const AppBarTheme(backgroundColor: AppColors.canvas, surfaceTintColor: Colors.transparent),
    cardTheme: CardThemeData(color: Colors.white, elevation: 0, shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18))),
    inputDecorationTheme: InputDecorationTheme(
      filled: true, fillColor: Colors.white,
      border: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 15),
    ),
  );

  static ThemeData get dark => ThemeData(
    useMaterial3: true,
    brightness: Brightness.dark,
    colorScheme: ColorScheme.fromSeed(seedColor: AppColors.orange, brightness: Brightness.dark),
    scaffoldBackgroundColor: AppColors.ink,
    textTheme: GoogleFonts.interTextTheme(ThemeData.dark().textTheme),
    cardTheme: CardThemeData(color: AppColors.darkCard, elevation: 0, shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18))),
  );
}
