# The Cathedral — Flutter

The Flutter rebuild lives beside the existing Kotlin apps in this repository.
It currently contains the splash, Sanctuary, and Focus-session vertical slice
for Linux desktop and Android.

## Development

From this directory:

```bash
flutter pub get
dart run build_runner build
flutter analyze
flutter test
```

Generated Riverpod, Freezed, and Drift files should be refreshed after changing
their source declarations. The project guidance is in `AGENTS.md`; design
constraints are in `docs/DESIGN_SOUL.md`.

## Run

```bash
flutter run -d linux
flutter run -d <android-device-id>
```

Linux desktop requires Flutter's Linux build dependencies. Android builds
require an installed Android SDK and an accepted Android SDK license.
