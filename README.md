# Android Assistant

**Your Voice. Your Control.**

A native Kotlin / Jetpack Compose Android assistant project. **Phases 1 and 2 are implemented but still need Android Studio and device verification.** The app provides an introduction, dashboard, settings, user-initiated speech-to-text, and text-to-speech readback of a recognized transcript. It does not yet answer questions, execute commands, search, use wake words, or listen in the background.

## Open and run in Android Studio

1. Download the current branch as a ZIP and extract it, or clone it. Open the extracted **root folder** (the one containing `settings.gradle.kts`) in Android Studio.
2. Use a recent stable Android Studio compatible with Android Gradle Plugin 8.7.3; select **JDK 17** under Settings → Build, Execution, Deployment → Build Tools → Gradle. Let Android Studio install Android SDK Platform 35 and the requested build tools. Internet access is needed for Gradle and dependencies.
3. Wait for Gradle sync. Select the `app` run configuration and an emulator or phone running **Android 8.0 / API 26 or later**. Press Run. A real phone with a working microphone, speech recognition service, and speech output engine is recommended for Phase 2 testing.
4. To build an installable debug APK, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or run `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`). The output is `app/build/outputs/apk/debug/app-debug.apk`. A debug APK is for testing, not a production release.

Do not commit `local.properties`, signing keys, or API secrets. Android Studio manages the local SDK path in `local.properties`.

## Try voice

1. After the introduction, tap **Open voice**, then **Start listening**. Read the explanation before continuing to Android's microphone prompt. If you grant access, tap **Start listening** again to begin; granting permission never starts recording automatically.
2. Speak a short sentence. The service may show partial text and then a final transcript. Tap **Read transcript aloud** to hear the same words via Android TextToSpeech. This is a voice test, not an AI response or command execution.
3. Tap **Cancel listening** to stop an active session or **Clear transcript** to remove the in-memory text. Leaving the screen or backgrounding the app stops the session and speech output. You can revoke access in Android's app settings.

Speech recognition and TTS depend on the device's installed services, language and voice data. The recognition service may send audio over the internet, even though this app does not request `INTERNET` or save audio. Availability and offline capability vary. See [test report](docs/TESTING.md) for denial, lifecycle and error cases.

**Verification status:** No Android build, emulator, or device test has been run in this development environment: Java and the Android SDK are not installed. The app must be tested on your machine; implementation is not a claim that every device supports it.

## Project documents

- [Architecture, risks, permission matrix, and roadmap](docs/ARCHITECTURE.md)
- [Screen-by-screen UX plan](docs/UX-PLAN.md)
- [Visual design board](docs/design-board.svg) — a proposed concept, not a screenshot of implemented features
- [Implementation and test status](docs/TESTING.md)

Phase 2 uses Android SpeechRecognizer and TextToSpeech. DataStore stores only the onboarding flag; transcripts stay in memory and are not saved as history. Room, Retrofit/OkHttp, services, and reminders are deferred; there are no API keys.
