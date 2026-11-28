import 'package:drift/drift.dart';
import 'package:drift_flutter/drift_flutter.dart';

import 'focus_sessions_table.dart';

part 'app_database.g.dart';

@DriftDatabase(tables: [FocusSessions])
class AppDatabase extends _$AppDatabase {
  AppDatabase({QueryExecutor? executor})
    : super(executor ?? driftDatabase(name: 'cathedral'));

  @override
  int get schemaVersion => 1;
}
