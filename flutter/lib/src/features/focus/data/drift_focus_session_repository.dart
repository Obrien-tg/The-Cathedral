import 'package:drift/drift.dart';

import '../../../common/errors/result.dart';
import '../domain/focus_session.dart';
import '../domain/focus_session_repository.dart';
import 'app_database.dart';

class DriftFocusSessionRepository implements FocusSessionRepository {
  const DriftFocusSessionRepository(this._database);

  final AppDatabase _database;

  @override
  Future<Result<FocusSession?>> latest() async {
    try {
      final rows =
          await (_database.select(_database.focusSessions)
                ..orderBy([(row) => OrderingTerm.desc(row.id)])
                ..limit(1))
              .get();
      return Success(rows.isEmpty ? null : _fromRow(rows.first));
    } on FormatException catch (error) {
      return FailureResult(PersistenceFailure(error.message));
    } on Exception catch (error) {
      return FailureResult(
        PersistenceFailure('Could not load focus session: $error'),
      );
    }
  }

  @override
  Future<Result<FocusSession>> save(FocusSession session) async {
    try {
      final values = FocusSessionsCompanion(
        id: session.id == null ? const Value.absent() : Value(session.id!),
        kind: Value(session.kind.name),
        target: Value(session.target),
        durationSeconds: Value(session.durationSeconds),
        remainingSeconds: Value(session.remainingSeconds),
        status: Value(_statusValue(session.status)),
        startedAt: Value(session.startedAt),
        completedAt: Value(session.completedAt),
      );

      if (session.id == null) {
        final id = await _database.into(_database.focusSessions).insert(values);
        return Success(session.copyWith(id: id));
      }

      final updated = await (_database.update(
        _database.focusSessions,
      )..where((row) => row.id.equals(session.id!))).write(values);
      if (updated != 1) {
        return const FailureResult(
          PersistenceFailure('The focus session no longer exists.'),
        );
      }
      return Success(session);
    } on Exception catch (error) {
      return FailureResult(
        PersistenceFailure('Could not save focus session: $error'),
      );
    }
  }

  @override
  Future<Result<int>> completedDeepWorkCount() async {
    try {
      final rows =
          await (_database.select(_database.focusSessions)..where(
                (row) =>
                    row.kind.equals(FocusKind.deepWork.name) &
                    row.status.equals('completed'),
              ))
              .get();
      return Success(rows.length);
    } on Exception catch (error) {
      return FailureResult(
        PersistenceFailure(
          'Could not count completed Deep Work sessions: $error',
        ),
      );
    }
  }

  FocusSession _fromRow(FocusSessionRow row) {
    final kind = switch (row.kind) {
      'deepWork' => FocusKind.deepWork,
      'mindfulness' => FocusKind.mindfulness,
      _ => throw FormatException('Unknown focus kind: ${row.kind}'),
    };

    return FocusSession(
      id: row.id,
      kind: kind,
      target: row.target,
      durationSeconds: row.durationSeconds,
      remainingSeconds: row.remainingSeconds,
      status: _parseStatus(row.status),
      startedAt: row.startedAt,
      completedAt: row.completedAt,
    );
  }

  SessionStatus _parseStatus(String value) => switch (value) {
    'idle' => const SessionIdle(),
    'running' => const SessionRunning(),
    'paused' => const SessionPaused(),
    'completed' => const SessionCompleted(),
    'cancelled' => const SessionCancelled(),
    _ => throw FormatException('Unknown focus session status: $value'),
  };

  String _statusValue(SessionStatus status) => switch (status) {
    SessionIdle() => 'idle',
    SessionRunning() => 'running',
    SessionPaused() => 'paused',
    SessionCompleted() => 'completed',
    SessionCancelled() => 'cancelled',
  };
}
