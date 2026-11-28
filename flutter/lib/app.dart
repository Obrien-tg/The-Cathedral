import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import 'src/common/theme/cathedral_theme.dart';
import 'src/features/focus/presentation/focus_screen.dart';
import 'src/features/sanctuary/presentation/sanctuary_screen.dart';
import 'src/splash/presentation/splash_screen.dart';

class CathedralApp extends StatelessWidget {
  const CathedralApp({super.key});

  static final _router = GoRouter(
    routes: [
      GoRoute(path: '/', builder: (context, state) => const SplashScreen()),
      GoRoute(path: '/focus', builder: (context, state) => const FocusScreen()),
      GoRoute(
        path: '/sanctuary',
        builder: (context, state) => const SanctuaryScreen(),
      ),
    ],
  );

  @override
  Widget build(BuildContext context) {
    return MaterialApp.router(
      title: 'The Cathedral',
      theme: CathedralTheme.light,
      darkTheme: CathedralTheme.dark,
      themeMode: ThemeMode.dark,
      routerConfig: _router,
    );
  }
}
