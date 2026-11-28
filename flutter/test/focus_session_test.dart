import 'package:flutter_test/flutter_test.dart';
import 'package:the_cathedral_flutter/src/features/focus/domain/focus_session.dart';

void main() {
  group('FocusSession transitions', () {
    test('starts with the selected duration and completes at zero', () {
      final started = const FocusSession().begin(
        kind: FocusKind.deepWork,
        target: 'Ship the feature',
        durationMinutes: 15,
        now: DateTime(2026, 1, 1),
      );

      expect(started.remainingSeconds, 15 * 60);
      expect(started.status, isA<SessionRunning>());

      final completed = started.copyWith(remainingSeconds: 1).tick(
        now: DateTime(2026, 1, 1, 0, 15),
      );

      expect(completed.remainingSeconds, 0);
      expect(completed.status, isA<SessionCompleted>());
    });

    test('pause preserves remaining time and begin resumes it', () {
      final paused = const FocusSession()
          .begin(
            kind: FocusKind.deepWork,
            target: 'Read',
            durationMinutes: 25,
          )
          .copyWith(remainingSeconds: 913)
          .pause();

      final resumed = paused.begin(
        kind: FocusKind.mindfulness,
        target: 'Breathe',
        durationMinutes: 10,
      );

      expect(resumed.remainingSeconds, 913);
      expect(resumed.kind, FocusKind.mindfulness);
      expect(resumed.status, isA<SessionRunning>());
    });

    test('starting while running is ignored and cancel resets to 25 minutes', () {
      final running = const FocusSession().begin(
        kind: FocusKind.deepWork,
        target: 'Build',
        durationMinutes: 50,
      );

      expect(
        running.begin(
          kind: FocusKind.mindfulness,
          target: 'Ignored',
          durationMinutes: 5,
        ),
        same(running),
      );

      final cancelled = running.cancel();

      expect(cancelled.remainingSeconds, 25 * 60);
      expect(cancelled.status, isA<SessionCancelled>());
    });
  });
}
