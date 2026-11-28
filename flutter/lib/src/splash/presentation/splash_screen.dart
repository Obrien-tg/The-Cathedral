import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../common/theme/cathedral_theme.dart';

const purposeStatement =
    'My purpose is to become so disciplined that I can use technology to '
    'defend the truth of history and the dignity of free men.';

class SplashScreen extends StatelessWidget {
  const SplashScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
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
                    'THE CATHEDRAL',
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                      color: colors.primary,
                      fontWeight: FontWeight.bold,
                      letterSpacing: 4,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'A FORMATION ENGINE',
                    style: Theme.of(context).textTheme.labelLarge?.copyWith(
                      color: CathedralColors.mutedParchment,
                      letterSpacing: 2,
                    ),
                  ),
                  const SizedBox(height: 48),
                  Text(
                    purposeStatement,
                    textAlign: TextAlign.center,
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      color: colors.onSurface,
                      height: 1.6,
                      fontStyle: FontStyle.italic,
                    ),
                  ),
                  const SizedBox(height: 48),
                  FilledButton(
                    onPressed: () => context.go('/focus'),
                    style: FilledButton.styleFrom(
                      backgroundColor: CathedralColors.cathedralGold,
                      foregroundColor: CathedralColors.monasteryBlack,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 28,
                        vertical: 18,
                      ),
                    ),
                    child: const Text(
                      'ENTER THE CATHEDRAL',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        letterSpacing: 2,
                      ),
                    ),
                  ),
                  const SizedBox(height: 16),
                  TextButton(
                    onPressed: () => context.go('/sanctuary'),
                    child: Text(
                      'THE SANCTUARY',
                      style: TextStyle(
                        color: colors.primary,
                        letterSpacing: 1.5,
                      ),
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
