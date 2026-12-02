# Android Assistant

**Your Voice. Your Control.**

A native Kotlin / Jetpack Compose Android assistant. This is a **development preview of Phases 1–5**, not a finished assistant. It has manual voice, time/date/battery utilities, selected Android actions and an optional Gemini conversation. **No Android build or device test has been performed yet** in the development environment.

## Open in Android Studio

1. Download the current branch ZIP and extract it, or clone the repository. Open the extracted **root folder** containing `settings.gradle.kts` in Android Studio.
2. Use a recent stable Android Studio compatible with Android Gradle Plugin 8.7.3. Choose **JDK 17** under Settings → Build, Execution, Deployment → Build Tools → Gradle, and install Android SDK Platform 35 and requested build tools. Sync requires internet.
3. Select the `app` run configuration and an emulator or phone running **Android 8.0 / API 26 or later**. Press Run. A real phone is recommended to test speech, apps and volume.
4. Build a debug APK with **Build → Build Bundle(s) / APK(s) → Build APK(s)** or `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`). Output: `app/build/outputs/apk/debug/app-debug.apk`. Run unit tests with `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).

Do not commit `local.properties`, signing keys or API secrets. Keep debug builds and keys private.

## What you can try

- **Voice:** tap Open voice → Start listening, read the explanation, then grant microphone permission. After granting, tap Start listening again. Review a transcript before using it. Android's speech service may send audio online; this app does not save audio.
- **Local commands:** type or use a final transcript, then tap Run locally. Try `what time is it`, `what is the date`, `battery level`, `open settings`, `open Wi-Fi settings`, `open Bluetooth settings`, `open dialer`, `open app YouTube`, or `media volume up`. App names must match a visible launcher label exactly; these rules are deliberately limited. Typed commands work without internet.
- **Phone & apps:** browse launcher-visible apps and open one, open system/Wi-Fi/Bluetooth settings or the dialer, and adjust media volume. Wi-Fi/Bluetooth changes happen in system settings. The dialer does not place a call; no messages are sent. Android/OEM restrictions, app visibility and fixed-volume devices can limit actions.
- **Gemini:** on the Gemini screen, enter **your own** API key in the app (never in chat or source code), enter a question and tap Review & send. Each request asks for confirmation. The default model is `gemini-3.5-flash-lite`; access, quota and availability depend on your Google project and region. The app has no embedded free key and cannot guarantee free usage: check your account, free-tier limits, pricing and billing before use. Gemini responses can be wrong and are not automatically used to control the phone. You can also choose a final voice transcript as a prompt, then review and confirm it before sending.

Get a key and review the current terms using [Google AI Studio](https://aistudio.google.com/), [Gemini API quickstart](https://ai.google.dev/gemini-api/docs/quickstart), [pricing](https://ai.google.dev/gemini-api/docs/pricing), and [available regions](https://ai.google.dev/gemini-api/docs/available-regions). Key creation or billing setup is your decision. Do not paste credentials into GitHub or this chat.

## Privacy and limitations

The Gemini key and conversation are kept in app memory only, not written to source code or persistent storage, and are cleared when you leave the Gemini screen or rotate it. **Clear key & conversation** also cancels an active request. An app-side key is not as secure as a backend: a compromised or debugged device can expose it. Use a restricted, non-production key and revoke it if exposed. The prompt and up to four previous exchanges are sent over HTTPS to Google after your confirmation; Google's free-tier data-use terms may permit use to improve its products. Do not send sensitive information. The app does not upload local app lists, audio or other device data to Gemini automatically. Speech recognition is a separate service with its own data practices.

Android does **not** allow a regular third-party app to control the entire device without restrictions. This preview does not implement wake words, overlays, flashlight, direct calls or messages, notification reading, accessibility automation, real web search, reminders or Room history. An AI answer cannot execute commands. Permission, device, OS and policy restrictions still apply.

See [architecture and permission matrix](docs/ARCHITECTURE.md), [UX plan](docs/UX-PLAN.md), [design board](docs/design-board.svg) and [combined testing checklist](docs/TESTING.md). Phases 1–5 require Android Studio and real-device verification before approval; no test results are claimed.
