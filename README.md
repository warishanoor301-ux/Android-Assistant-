# Android Assistant

**Your Voice. Your Control.**

A native Kotlin / Jetpack Compose Android assistant project. This repository currently contains **Phase 1 only**: a dark Material 3 design foundation, introduction, home dashboard, and a small working settings screen. It does **not** listen, respond, search, control a device, or run in the background yet.

## Open and run in Android Studio

1. Download this repository as a ZIP and extract it, or clone it. Open the extracted **root folder** (the one containing `settings.gradle.kts`) in Android Studio.
2. Use a recent stable Android Studio compatible with Android Gradle Plugin 8.7.3; select **JDK 17** under Settings → Build, Execution, Deployment → Build Tools → Gradle. Let Android Studio install Android SDK Platform 35 and the requested build tools. Internet access is needed for Gradle and dependencies.
3. Wait for Gradle sync. Select the `app` run configuration and an emulator or phone running **Android 8.0 / API 26 or later**. Press Run.
4. To build an installable debug APK, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or run `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`). The output is `app/build/outputs/apk/debug/app-debug.apk`. A debug APK is for testing, not a production release.

Do not commit `local.properties`, signing keys, or API secrets. Android Studio manages the local SDK path in `local.properties`.

## Phase 1 quick test

- On a fresh install, the introduction should appear. Tap **Get started** to open the home screen.
- Close and reopen the app: it should remember that onboarding was completed.
- Open the settings icon, tap **Show introduction**, and confirm the introduction returns. Android Back should return from settings to home.
- Confirm there is no microphone permission prompt and that the microphone graphic is not an active button. Rotate the device, try a small screen and larger font sizes, and inspect text readability.

**Verification status:** The repository was statically inspected in the development environment, but no Android build, emulator, or device test has been run: Java and the Android SDK are not installed there. See [test report](docs/TESTING.md). Phase 1 requires your Android Studio verification before approval.

## Project documents

- [Architecture, risks, permission matrix, and roadmap](docs/ARCHITECTURE.md)
- [Screen-by-screen UX plan](docs/UX-PLAN.md)
- [Visual design board](docs/design-board.svg) — a proposed concept, not a screenshot of implemented features
- [Implementation and test status](docs/TESTING.md)

Phase 1 uses DataStore for the onboarding flag. Room, Retrofit/OkHttp, speech, services, and reminders are deliberately deferred until their respective approved phases; there are no API keys or requested runtime permissions in this phase.
