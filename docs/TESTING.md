# Implementation & verification record

## Status: Phases 1 and 2 implemented, both awaiting build and device verification

Implemented in Phase 1: Android project / Gradle wrapper configuration; Compose dark theme; in-app loading view; persistent onboarding flag; introduction; dashboard; settings with Back and replay introduction. Phase 2 adds a manual voice screen, point-of-use microphone explanation and runtime permission, Android SpeechRecognizer single-shot transcription, cancellation, and Android TextToSpeech readback of a final transcript. The screen is not an AI conversation and does not execute the transcript.

**Not implemented:** wake words, background listening, assistant overlay, AI, internet search, device controls, Room history, reminders and the full Permission Center. No audio is saved by this app; transcripts are held in memory by the ViewModel for the activity lifetime, including rotation, and are not persisted. The external recognition service may process audio remotely; it has its own privacy and connectivity behavior. Text-to-speech engine and speech recognition availability vary across devices.

Environment: the development sandbox has neither Java nor an Android SDK. Gradle sync, Kotlin compilation, APK generation, emulator/device testing, accessibility and UI verification **have not been run**. The wrapper needs internet access to download Gradle and Android dependencies. Static checks passed for XML, the sole microphone permission, service visibility queries and wrapper JAR integrity. Running `./gradlew --version` failed because Java is missing. These checks do not replace an Android build.

## On the student's machine: both phases

1. Follow README setup, sync and build the debug APK. Record Android Studio, JDK, device and OS versions, plus any sync/build error verbatim. Test on an API 26 device/emulator and a current Android device where possible; a real phone is recommended for microphone testing.
2. Fresh install: confirm introduction and **Get started**. Close and relaunch; onboarding should remain completed. Settings → **Show introduction** resets it. Android Back from settings returns home. Rotate, use a large font and TalkBack, and check layout/insets.
3. Confirm no microphone prompt appears on launch. Home → **Open voice** → **Start listening** should first explain the microphone and the recognition service; dismissing should not request permission. Continue and deny Android's request. The screen should remain usable, show a denial message, and offer app settings. On devices where Android no longer shows the permission prompt, enable it through those settings or leave it denied.
4. Grant microphone access; confirm granting alone does not start a session. Tap **Start listening** again. Speak clearly and wait for a final transcript; tap **Read transcript aloud** and verify the device speaks the text. Try **Stop speaking** and **Clear transcript**. Recognition is service- and language-dependent and may require connectivity. TTS may require language data or a system engine.
5. Start a session and tap **Cancel listening**, then try again. Test silence/no match, airplane mode (outcome depends on installed service), unavailable recognizer/TTS if possible, and denied/revoked microphone permission. The app should show an appropriate error rather than claim success.
6. While listening and while speaking, press Home or lock the phone; return and confirm the session is stopped and does not restart automatically. Repeat by navigating Back and rotating. Verify no persistent notification or background wake listening exists.
7. Check app permissions: microphone is the only declared runtime permission and is requested only at point of use. The app declares no internet permission. Check that recognized transcripts are not persisted after the activity/process is destroyed. Third-party services may have independent data practices.

Record pass/fail, device/API version, recognition and TTS service, and any screenshots or logs before approving. Do not treat this checklist as results.

## Remaining work

Phase 3 and later add the command engine and other features after approval. Wake-word detection and background execution are feasibility-dependent and cannot be promised on every Android device.
