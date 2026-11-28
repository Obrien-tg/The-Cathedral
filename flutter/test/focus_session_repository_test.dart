import 'package:drift/native.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:the_cathedral_flutter/src/common/errors/result.dart';
import 'package:the_cathedral_flutter/src/features/focus/data/app_database.dart';
import 'package:the_cathedral_flutter/src/features/focus/data/drift_focus_session_repository.dart';
import 'package:the_cathedral_flutter/src/features/focus/domain/focus_session.dart';

void main() {
  test('persists sessions and counts completed Deep Work only', () async {
    final database = AppDatabase(executor: NativeDatabase.memory());
    addTearDown(database.close);
    final repository = DriftFocusSessionRepository(database);

    final deepWork = const FocusSession()
        .begin(
          kind: FocusKind.deepWork,
          target: 'The work',
          durationMinutes: 25,
        )
        .copyWith(remainingSeconds: 1)
        .tick();
    final mindfulness = const FocusSession()
        .begin(
          kind: FocusKind.mindfulness,
          target: 'The sanctuary',
          durationMinutes: 10,
        )
        .copyWith(remainingSeconds: 1)
        .tick();

    final savedDeepWork = await repository.save(deepWork);
    final savedMindfulness = await repository.save(mindfulness);
    expect(savedDeepWork, isA<Success<FocusSession>>());
    expect(savedMindfulness, isA<Success<FocusSession>>());

    final count = await repository.completedDeepWorkCount();
    expect(count, isA<Success<int>>());
    expect((count as Success<int>).value, 1);

    final latest = await repository.latest();
    expect(latest, isA<Success<FocusSession?>>());
    expect((latest as Success<FocusSession?>).value?.kind, FocusKind.mindfulness);
  });
}
