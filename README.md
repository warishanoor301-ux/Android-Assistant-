# Android Assistant

**Your Voice. Your Control.**

A native Kotlin / Jetpack Compose Android assistant project. **Phases 1–3 are implemented but still need Android Studio and device verification.** The app has an introduction, dashboard, manual speech-to-text, text-to-speech readback, and a small deterministic local command engine for time, date, and battery level. It does not yet offer AI answers, search, wake words, background listening, or phone control.

## Open and run in Android Studio

1. Download the current branch as a ZIP and extract it, or clone it. Open the extracted **root folder** (the one containing `settings.gradle.kts`) in Android Studio.
2. Use a recent stable Android Studio compatible with Android Gradle Plugin 8.7.3; select **JDK 17** under Settings → Build, Execution, Deployment → Build Tools → Gradle. Let Android Studio install Android SDK Platform 35 and the requested build tools. Internet access is needed for Gradle and dependencies.
3. Wait for Gradle sync. Select the `app` run configuration and an emulator or phone running **Android 8.0 / API 26 or later**. Press Run. A real phone with a working microphone, speech recognition service, and speech output engine is recommended for voice testing.
4. To build an installable debug APK, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or run `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`). The output is `app/build/outputs/apk/debug/app-debug.apk`. A debug APK is for testing, not a production release. Run the local command unit tests with `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).

Do not commit `local.properties`, signing keys, or API secrets. Android Studio manages the local SDK path in `local.properties`.

## Try the local assistant

1. After the introduction, tap **Open voice**. Under **Local commands**, type `what time is it`, `what is the date`, or `battery level`, and tap **Run locally**. These typed commands do not need internet or microphone permission. You can read the result aloud if the device has a working TextToSpeech engine.
2. To use voice, tap **Start listening**. Read the explanation before continuing to Android's microphone prompt. If you grant access, tap **Start listening** again to begin; granting permission never starts recording automatically. Speak a supported command, wait for a final transcript, tap **Use transcript as command**, review it, and tap **Run locally**. No command runs just because speech was recognized.
3. Tap **Cancel listening** to stop an active session, **Clear transcript** to remove the transcript, or **Clear command and response** to clear the command area. Leaving the screen or backgrounding the app stops listening and speech output. You can revoke microphone access in Android's app settings.

The local router understands a limited set of English phrases. It asks for clarification for an empty or multi-category request, and rejects other or qualified requests rather than guessing. It does not route anything to AI or the internet. The time follows the device's 12/24-hour setting; date follows its locale and time zone. An unavailable battery reading is reported as unavailable.

Speech recognition and TTS depend on the device's installed services, language and voice data. The recognition service may send audio over the internet, even though this app does not request `INTERNET` or save audio. Availability and offline capability vary. See [test report](docs/TESTING.md) for device checks.

**Verification status:** No Android build, unit tests, emulator, or device test has been run in this development environment: Java and the Android SDK are not installed. The project must be tested on your machine; implementation is not a claim that every device supports it.

## Project documents

- [Architecture, risks, permission matrix, and roadmap](docs/ARCHITECTURE.md)
- [Screen-by-screen UX plan](docs/UX-PLAN.md)
- [Visual design board](docs/design-board.svg) — a proposed concept, not a screenshot of implemented features
- [Implementation and test status](docs/TESTING.md)

Phase 3 adds a local classifier, executor and Android device-information adapter, plus JUnit tests. DataStore stores only the onboarding flag; transcripts, commands and responses stay in memory and are not saved as history. Room, Retrofit/OkHttp, background services, and reminders are deferred; there are no API keys.
