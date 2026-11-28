import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../../common/theme/cathedral_theme.dart';
import '../domain/focus_session.dart';
import 'focus_session_controller.dart';

// Soul rules: monastic stillness, Cathedral Gold, serif headings, and restrained copy.
class FocusScreen extends ConsumerStatefulWidget {
  const FocusScreen({super.key});

  @override
  ConsumerState<FocusScreen> createState() => _FocusScreenState();
}

class _FocusScreenState extends ConsumerState<FocusScreen> {
  final _targetController = TextEditingController();
  FocusKind _kind = FocusKind.deepWork;
  int _durationMinutes = 25;

  @override
  void dispose() {
    _targetController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final session = ref.watch(focusSessionControllerProvider);
    return session.when(
      data: _buildSession,
      error: (error, _) => _errorState(error),
      loading: () =>
          const Scaffold(body: Center(child: CircularProgressIndicator())),
    );
  }

  Widget _buildSession(FocusSession session) {
    if (session.status is SessionRunning || session.status is SessionPaused) {
      return _activeSession(session);
    }
    if (session.status is SessionCompleted) return _completedSession(session);
    return _sessionSetup();
  }

  Widget _sessionSetup() {
    final colors = Theme.of(context).colorScheme;
    final durations = _kind == FocusKind.deepWork
        ? const [15, 25, 50]
        : const [5, 10, 15, 20];

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 680),
            child: ListView(
              padding: const EdgeInsets.all(24),
              children: [
                _heading('THE WORK BEGINS', 'Choose your discipline.'),
                const SizedBox(height: 28),
                Wrap(
                  spacing: 12,
                  children: [
                    _modeChip(FocusKind.deepWork, 'DEEP WORK'),
                    _modeChip(FocusKind.mindfulness, 'MINDFULNESS'),
                  ],
                ),
                const SizedBox(height: 24),
                if (_kind == FocusKind.deepWork)
                  TextField(
                    controller: _targetController,
                    style: TextStyle(color: colors.onSurface),
                    decoration: InputDecoration(
                      labelText: 'THE WORK',
                      labelStyle: const TextStyle(
                        color: CathedralColors.mutedParchment,
                      ),
                      enabledBorder: OutlineInputBorder(
                        borderSide: BorderSide(
                          color: colors.primary.withValues(alpha: 0.45),
                        ),
                      ),
                      focusedBorder: OutlineInputBorder(
                        borderSide: BorderSide(color: colors.primary),
                      ),
                    ),
                  ),
                const SizedBox(height: 24),
                Text(
                  'DURATION',
                  style: Theme.of(context).textTheme.labelLarge
                      ?.copyWith(color: colors.primary, letterSpacing: 2),
                ),
                const SizedBox(height: 12),
                Wrap(
                  spacing: 10,
                  children: durations
                      .map(
                        (minutes) => ChoiceChip(
                          label: Text('$minutes MIN'),
                          selected: _durationMinutes == minutes,
                          selectedColor: colors.primary,
                          backgroundColor: CathedralColors.glass,
                          labelStyle: TextStyle(
                            color: _durationMinutes == minutes
                                ? colors.onPrimary
                                : colors.onSurface,
                          ),
                          onSelected: (_) =>
                              setState(() => _durationMinutes = minutes),
                        ),
                      )
                      .toList(),
                ),
                const SizedBox(height: 32),
                FilledButton(
                  onPressed: () => ref
                      .read(focusSessionControllerProvider.notifier)
                      .start(
                        kind: _kind,
                        target: _kind == FocusKind.deepWork
                            ? _targetController.text.trim()
                            : 'THE SANCTUARY',
                        durationMinutes: _durationMinutes,
                      ),
                  style: FilledButton.styleFrom(
                    backgroundColor: colors.primary,
                    foregroundColor: colors.onPrimary,
                    padding: const EdgeInsets.symmetric(vertical: 18),
                  ),
                  child: const Text(
                    'BEGIN SESSION',
                    style: TextStyle(
                      fontWeight: FontWeight.bold,
                      letterSpacing: 2,
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                TextButton(
                  onPressed: () => context.go('/sanctuary'),
                  child: Text(
                    'THE SANCTUARY',
                    style: TextStyle(color: colors.primary, letterSpacing: 1.5),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _modeChip(FocusKind kind, String label) {
    final colors = Theme.of(context).colorScheme;
    return ChoiceChip(
      label: Text(label),
      selected: _kind == kind,
      selectedColor: colors.primary,
      backgroundColor: CathedralColors.glass,
      labelStyle: TextStyle(
        color: _kind == kind ? colors.onPrimary : colors.onSurface,
        letterSpacing: 1,
      ),
      onSelected: (_) {
        setState(() {
          _kind = kind;
          _durationMinutes = kind == FocusKind.deepWork ? 25 : 10;
        });
      },
    );
  }

  Widget _activeSession(FocusSession session) {
    final colors = Theme.of(context).colorScheme;
    final minutes = session.remainingSeconds ~/ 60;
    final seconds = session.remainingSeconds % 60;
    final isPaused = session.status is SessionPaused;
    final title = session.kind == FocusKind.deepWork
        ? 'THE FORGE'
        : 'THE SANCTUARY';

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 620),
            child: Padding(
              padding: const EdgeInsets.all(32),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  _heading(title, session.target),
                  Text(
                    '${minutes.toString().padLeft(2, '0')}:${seconds.toString().padLeft(2, '0')}',
                    style: Theme.of(context).textTheme.displayLarge?.copyWith(
                      color: colors.onSurface,
                      fontFamily: 'monospace',
                      fontWeight: FontWeight.w300,
                    ),
                  ),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      FilledButton(
                        onPressed: () {
                          final controller = ref.read(
                            focusSessionControllerProvider.notifier,
                          );
                          if (isPaused) {
                            controller.start(
                              kind: session.kind,
                              target: session.target,
                              durationMinutes: session.durationSeconds ~/ 60,
                            );
                          } else {
                            controller.pause();
                          }
                        },
                        style: FilledButton.styleFrom(
                          backgroundColor: colors.primary,
                          foregroundColor: colors.onPrimary,
                          padding: const EdgeInsets.symmetric(vertical: 18),
                        ),
                        child: Text(
                          isPaused ? 'RESUME' : 'PAUSE',
                          style: const TextStyle(letterSpacing: 2),
                        ),
                      ),
                      const SizedBox(height: 8),
                      TextButton(
                        onPressed: () => ref
                            .read(focusSessionControllerProvider.notifier)
                            .cancel(),
                        child: const Text(
                          'END SESSION',
                          style: TextStyle(
                            color: CathedralColors.mutedParchment,
                            letterSpacing: 1.5,
                          ),
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _completedSession(FocusSession session) {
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
                  _heading('THE RITUAL IS SEALED.', session.target),
                  const SizedBox(height: 32),
                  FilledButton(
                    onPressed: () => ref
                        .read(focusSessionControllerProvider.notifier)
                        .start(
                          kind: _kind,
                          target: _targetController.text.trim(),
                          durationMinutes: _durationMinutes,
                        ),
                    style: FilledButton.styleFrom(
                      backgroundColor: colors.primary,
                      foregroundColor: colors.onPrimary,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 28,
                        vertical: 18,
                      ),
                    ),
                    child: const Text(
                      'BEGIN ANOTHER SESSION',
                      style: TextStyle(letterSpacing: 1.5),
                    ),
                  ),
                  const SizedBox(height: 12),
                  TextButton(
                    onPressed: () => context.go('/sanctuary'),
                    child: Text(
                      'THE SANCTUARY',
                      style: TextStyle(color: colors.primary),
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

  Widget _heading(String title, String subtitle) {
    final colors = Theme.of(context).colorScheme;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          title,
          style: Theme.of(context).textTheme.headlineSmall?.copyWith(
            color: colors.primary,
            fontWeight: FontWeight.bold,
            letterSpacing: 3,
          ),
        ),
        const SizedBox(height: 8),
        Text(
          subtitle,
          style: Theme.of(context).textTheme.bodyLarge
              ?.copyWith(color: colors.onSurface, height: 1.5),
        ),
      ],
    );
  }

  Widget _errorState(Object error) {
    final colors = Theme.of(context).colorScheme;
    return Scaffold(
      body: Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                'THE RECORD COULD NOT BE OPENED.',
                textAlign: TextAlign.center,
                style: Theme.of(context).textTheme.titleLarge
                    ?.copyWith(color: colors.primary, letterSpacing: 2),
              ),
              const SizedBox(height: 16),
              Text(error.toString(), textAlign: TextAlign.center),
              const SizedBox(height: 20),
              OutlinedButton(
                onPressed: () => ref.invalidate(focusSessionControllerProvider),
                child: const Text('TRY AGAIN'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
