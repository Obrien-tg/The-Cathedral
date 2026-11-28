// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'focus_session_controller.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(FocusSessionController)
final focusSessionControllerProvider = FocusSessionControllerProvider._();

final class FocusSessionControllerProvider
    extends $AsyncNotifierProvider<FocusSessionController, FocusSession> {
  FocusSessionControllerProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'focusSessionControllerProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$focusSessionControllerHash();

  @$internal
  @override
  FocusSessionController create() => FocusSessionController();
}

String _$focusSessionControllerHash() =>
    r'dad3c1cf961cea608545c8688db4b41ec225fa77';

abstract class _$FocusSessionController extends $AsyncNotifier<FocusSession> {
  FutureOr<FocusSession> build();
  @$mustCallSuper
  @override
  WhenComplete runBuild() {
    final ref = this.ref as $Ref<AsyncValue<FocusSession>, FocusSession>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<AsyncValue<FocusSession>, FocusSession>,
              AsyncValue<FocusSession>,
              Object?,
              Object?
            >;
    return element.handleCreate(ref, build);
  }
}
