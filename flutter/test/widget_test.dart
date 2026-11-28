import 'package:drift/native.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:the_cathedral_flutter/app.dart';
import 'package:the_cathedral_flutter/src/features/focus/data/app_database.dart';
import 'package:the_cathedral_flutter/src/features/focus/data/focus_session_providers.dart';
import 'package:the_cathedral_flutter/src/splash/presentation/splash_screen.dart';

void main() {
  testWidgets('splash shows the purpose and leads into the focus slice', (
    tester,
  ) async {
    final database = AppDatabase(executor: NativeDatabase.memory());
    addTearDown(database.close);

    await tester.pumpWidget(
      ProviderScope(
        overrides: [appDatabaseProvider.overrideWithValue(database)],
        child: const CathedralApp(),
      ),
    );

    expect(find.text(purposeStatement), findsOneWidget);
    await tester.tap(find.text('ENTER THE CATHEDRAL'));
    await tester.pumpAndSettle();

    expect(find.text('Choose your discipline.'), findsOneWidget);
  });
}
