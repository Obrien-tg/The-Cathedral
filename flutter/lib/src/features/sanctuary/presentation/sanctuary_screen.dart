import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../../common/theme/cathedral_theme.dart';
import '../../../splash/presentation/splash_screen.dart';

class SanctuaryScreen extends StatelessWidget {
  const SanctuaryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      appBar: AppBar(
        title: Text(
          'THE SANCTUARY',
          style: TextStyle(color: colors.primary, letterSpacing: 2),
        ),
        backgroundColor: CathedralColors.monasteryBlack,
      ),
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 620),
            child: Padding(
              padding: const EdgeInsets.all(32),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    'THE PURPOSE',
                    style: Theme.of(context).textTheme.labelLarge
                        ?.copyWith(color: colors.primary, letterSpacing: 3),
                  ),
                  const SizedBox(height: 24),
                  Text(
                    purposeStatement,
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      color: colors.onSurface,
                      height: 1.6,
                      fontStyle: FontStyle.italic,
                    ),
                  ),
                  const SizedBox(height: 40),
                  OutlinedButton(
                    onPressed: () => context.go('/focus'),
                    style: OutlinedButton.styleFrom(
                      foregroundColor: colors.primary,
                      side: BorderSide(color: colors.primary),
                      padding: const EdgeInsets.symmetric(
                        horizontal: 28,
                        vertical: 16,
                      ),
                    ),
                    child: const Text(
                      'RETURN TO THE WORK',
                      style: TextStyle(letterSpacing: 1.5),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
