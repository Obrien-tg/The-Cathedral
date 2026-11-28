import 'package:freezed_annotation/freezed_annotation.dart';

part 'focus_session.freezed.dart';

enum FocusKind { deepWork, mindfulness }

sealed class SessionStatus {
  const SessionStatus();
}

final class SessionIdle extends SessionStatus {
  const SessionIdle();
}

final class SessionRunning extends SessionStatus {
  const SessionRunning();
}

final class SessionPaused extends SessionStatus {
  const SessionPaused();
}

final class SessionCompleted extends SessionStatus {
  const SessionCompleted();
}

final class SessionCancelled extends SessionStatus {
  const SessionCancelled();
}

@freezed
abstract class FocusSession with _$FocusSession {
  const factory FocusSession({
    int? id,
    @Default(FocusKind.deepWork) FocusKind kind,
    @Default('') String target,
    @Default(25 * 60) int durationSeconds,
    @Default(25 * 60) int remainingSeconds,
    @Default(SessionIdle()) SessionStatus status,
    DateTime? startedAt,
    DateTime? completedAt,
  }) = _FocusSession;
}

extension FocusSessionTransitions on FocusSession {
  FocusSession begin({
    required FocusKind kind,
    required String target,
    required int durationMinutes,
    DateTime? now,
  }) {
    if (status is SessionRunning) return this;

    final isResuming = status is SessionPaused;
    final durationSeconds = isResuming
        ? this.durationSeconds
        : durationMinutes * 60;

    return copyWith(
      id: isResuming ? id : null,
      kind: kind,
      target: target,
      durationSeconds: durationSeconds,
      remainingSeconds: isResuming ? remainingSeconds : durationSeconds,
      status: const SessionRunning(),
      startedAt: startedAt ?? (now ?? DateTime.now()),
      completedAt: null,
    );
  }

  FocusSession pause() {
    if (status is! SessionRunning) return this;
    return copyWith(status: const SessionPaused());
  }

  FocusSession tick({DateTime? now}) {
    if (status is! SessionRunning) return this;
    if (remainingSeconds <= 1) {
      return copyWith(
        remainingSeconds: 0,
        status: const SessionCompleted(),
        completedAt: now ?? DateTime.now(),
      );
    }
    return copyWith(remainingSeconds: remainingSeconds - 1);
  }

  FocusSession cancel() => copyWith(
    durationSeconds: 25 * 60,
    remainingSeconds: 25 * 60,
    status: const SessionCancelled(),
    completedAt: null,
  );
}
