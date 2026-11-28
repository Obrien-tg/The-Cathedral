import 'dart:async';

import 'package:riverpod_annotation/riverpod_annotation.dart';

import '../../../common/errors/result.dart';
import '../data/focus_session_providers.dart';
import '../domain/focus_session.dart';

part 'focus_session_controller.g.dart';

@riverpod
class FocusSessionController extends _$FocusSessionController {
  Timer? _timer;
  bool _tickInProgress = false;

  @override
  Future<FocusSession> build() async {
    ref.onDispose(() => _timer?.cancel());
    final repository = ref.watch(focusSessionRepositoryProvider);

    switch (await repository.latest()) {
      case Success<FocusSession?>(:final value):
        final session = value ?? const FocusSession();
        if (session.status is SessionRunning) {
          unawaited(Future<void>.delayed(Duration.zero, _startTimer));
        }
        return session;
      case FailureResult<FocusSession?>(:final failure):
        throw failure;
    }
  }

  Future<void> start({
    required FocusKind kind,
    required String target,
    required int durationMinutes,
  }) async {
    final current = state.asData?.value;
    if (current == null || current.status is SessionRunning) return;

    await _persist(
      current.begin(
        kind: kind,
        target: target,
        durationMinutes: durationMinutes,
      ),
    );
    if (state.asData?.value.status is SessionRunning) _startTimer();
  }

  Future<void> pause() async {
    final current = state.asData?.value;
    if (current == null || current.status is! SessionRunning) return;
    _timer?.cancel();
    await _persist(current.pause());
  }

  Future<void> cancel() async {
    final current = state.asData?.value;
    if (current == null) return;
    _timer?.cancel();
    await _persist(current.cancel());
  }

  Future<int> completedDeepWorkCount() async {
    final result = await ref
        .read(focusSessionRepositoryProvider)
        .completedDeepWorkCount();
    return switch (result) {
      Success<int>(:final value) => value,
      FailureResult<int>(:final failure) => throw failure,
    };
  }

  void _startTimer() {
    _timer?.cancel();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      unawaited(_tick());
    });
  }

  Future<void> _tick() async {
    if (_tickInProgress) return;
    _tickInProgress = true;
    try {
      final current = state.asData?.value;
      if (current == null || current.status is! SessionRunning) {
        _timer?.cancel();
        return;
      }

      final updated = current.tick();
      await _persist(updated);
      if (updated.status is SessionCompleted) _timer?.cancel();
    } finally {
      _tickInProgress = false;
    }
  }

  Future<void> _persist(FocusSession session) async {
    final result = await ref.read(focusSessionRepositoryProvider).save(session);
    switch (result) {
      case Success<FocusSession>(:final value):
        state = AsyncData(value);
      case FailureResult<FocusSession>(:final failure):
        _timer?.cancel();
        state = AsyncError(failure, StackTrace.current);
    }
  }
}
