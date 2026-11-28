import 'package:material_ui/material_ui.dart';

abstract final class CathedralColors {
  static const monasteryBlack = Color(0xFF1A1A1A);
  static const cathedralGold = Color(0xFFD4AF37);
  static const parchment = Color(0xFFF5F0E8);
  static const bronze = Color(0xFF9A6B37);
  static const lightBronzeGold = Color(0xFF725117);
  static const glass = Color(0xFF24231F);
  static const mutedParchment = Color(0xFFB8B1A5);
  static const ritualMiss = Color(0xFFC87968);
}

abstract final class CathedralTheme {
  static final dark = ThemeData(
    brightness: Brightness.dark,
    colorScheme: const ColorScheme.dark(
      primary: CathedralColors.cathedralGold,
      onPrimary: CathedralColors.monasteryBlack,
      secondary: CathedralColors.bronze,
      onSecondary: CathedralColors.parchment,
      surface: CathedralColors.monasteryBlack,
      onSurface: CathedralColors.parchment,
      error: CathedralColors.ritualMiss,
      onError: CathedralColors.monasteryBlack,
    ),
    scaffoldBackgroundColor: CathedralColors.monasteryBlack,
    fontFamily: 'serif',
    useMaterial3: true,
  );

  static final light = ThemeData(
    brightness: Brightness.light,
    colorScheme: const ColorScheme.light(
      primary: CathedralColors.lightBronzeGold,
      onPrimary: CathedralColors.parchment,
      secondary: CathedralColors.lightBronzeGold,
      onSecondary: CathedralColors.parchment,
      surface: CathedralColors.parchment,
      onSurface: CathedralColors.monasteryBlack,
      error: CathedralColors.ritualMiss,
      onError: CathedralColors.parchment,
    ),
    scaffoldBackgroundColor: CathedralColors.parchment,
    fontFamily: 'serif',
    useMaterial3: true,
  );
}
