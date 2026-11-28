import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../domain/focus_session_repository.dart';
import 'app_database.dart';
import 'drift_focus_session_repository.dart';

final appDatabaseProvider = Provider<AppDatabase>((ref) {
  final database = AppDatabase();
  ref.onDispose(database.close);
  return database;
});

final focusSessionRepositoryProvider = Provider<FocusSessionRepository>(
  (ref) => DriftFocusSessionRepository(ref.watch(appDatabaseProvider)),
);
