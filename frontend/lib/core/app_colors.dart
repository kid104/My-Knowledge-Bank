import 'package:flutter/material.dart';

class AppColors {
  AppColors._();

  // Brand colors
  static const orange = Color(0xFFF15A35);
  static const brandBlue = Color(0xFF315B78);
  static const brandBlueLight = Color(0xFF477E9F);

  // Backgrounds
  static const ink = Color(0xFF242424);
  static const darkCard = Color(0xFF303030);
  static const darkField = Color(0xFF414141);
  static const muted = Color(0xFF89919B);
  static const canvas = Color(0xFFF5F6F8);
  static const white = Color(0xFFFFFFFF);
  static const black = Color(0xFF000000);

  // Subject colors
  static const subjectGreen = Color(0xFF75B843);
  static const subjectBlue = Color(0xFF2786D8);
  static const subjectYellow = Color(0xFFE4B72D);
  static const subjectPurple = Color(0xFF8B5BCB);
  static const subjectPink = Color(0xFFC05A9F);
  static const subjectCoral = Color(0xFFE87942);
  static const subjectTeal = Color(0xFF1BA889);
  static const subjectSlate = Color(0xFF6F8294);

  // Text colors
  static const textPrimary = Color(0xFF20252B);
  static const textSecondary = Color(0xFF89919B);
  static const textOnDark = Color(0xFFFFFFFF);
  static const textOnDarkMuted = Color(0xB3FFFFFF);

  // Other UI colors
  static const error = Color(0xFFFF8B78);
  static const divider = Color(0xFFE5E8EC);
  static const transparent = Color(0x00000000);

  static const List<Color> subjectPalette = [
    subjectGreen,
    subjectYellow,
    subjectBlue,
    subjectPurple,
    subjectPink,
    subjectCoral,
    subjectTeal,
    subjectSlate,
  ];
}
