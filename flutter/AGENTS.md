# Agent guidance

- Read `docs/DESIGN_SOUL.md`, `.agents/rules/design-soul.md`, and
  `docs/REFERENCE_MANIFEST.md` before changing user-facing UI.
- Keep domain logic independent of Flutter, Riverpod, and persistence packages.
- Use Riverpod for shared and asynchronous state; do not introduce a second
  state-management paradigm.
- Run code generation after changing Riverpod, Freezed, or Drift declarations:
  `dart run build_runner build`.
- Use `dart run build_runner watch` during active code-generation work.
- Run `flutter analyze` and `flutter test` before considering a change complete.
- Keep new copy solemn, concise, and within the architectural/monastic frame.
- For each screen change, state the soul rules it follows in a short code
  comment or commit message.
