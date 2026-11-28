import '../../../common/errors/result.dart';
import 'focus_session.dart';

abstract interface class FocusSessionRepository {
  Future<Result<FocusSession?>> latest();

  Future<Result<FocusSession>> save(FocusSession session);

  Future<Result<int>> completedDeepWorkCount();
}
