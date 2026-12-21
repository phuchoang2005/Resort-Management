# Resort Android

From the [repository root](../../README.md), run `task android:build` after setup.

Multi-module Android scaffold defined in `docs/09-android-structure.md`.

## API for Sprint 3 Android flows

The default debug APK uses `http://10.0.2.2:3000/api/v1` for an Android emulator. For a physical device, build with the resort server address reachable from that device:

```bash
./gradlew assembleDebug -PresortApiBaseUrl=https://resort.example/api/v1
```

The messaging WebSocket URL is derived from the same origin (`/ws/messages`). Staff operations and messaging use the authenticated server endpoints in `docs/06-api-contract.md`. The in-memory staff repository remains available for previews and unit tests.
