# Android Assistant

**Your Voice. Your Control.**

This is a native Kotlin / Jetpack Compose Android assistant under development. The current preview focuses on **local phone tasks**. It is not a complete phone controller and has **not yet been built or tested on an Android device** in the development environment.

At your request, the separate Gemini screen, integration, key entry, and app internet permission have been removed. A future online AI may be integrated into Android Assistant itself, after the offline features are verified and its architecture and consent are agreed. No Gemini API or other AI provider is currently connected.

## Open in Android Studio

1. Download the current branch ZIP and extract it, or clone it. Open the extracted **root folder** containing `settings.gradle.kts` in Android Studio.
2. Use a recent stable Android Studio compatible with Android Gradle Plugin 8.7.3. Choose **JDK 17** under Settings → Build, Execution, Deployment → Build Tools → Gradle, and install Android SDK Platform 35 and the requested build tools. Gradle sync needs internet access.
3. Select the `app` run configuration and an emulator or phone running **Android 8.0 / API 26 or later**. Press Run. A real phone is recommended for testing speech, flashlight, calling and system apps.
4. Build a debug APK with **Build → Build Bundle(s) / APK(s) → Build APK(s)** or `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`). Output: `app/build/outputs/apk/debug/app-debug.apk`. Run unit tests with `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).

## Current local tasks

Open **Voice** to type a command or explicitly run a final voice transcript. Examples are deliberately limited English patterns, not general natural-language understanding:

| Task | Example | What happens |
|---|---|---|
| Time / date / battery | `what time is it`, `what is the date`, `battery level` | Reads local device information. |
| Apps | `open YouTube` or `open app YouTube` | Opens a uniquely matching, visible launcher app. Otherwise choose from **Phone & apps**. |
| Calls | `call 03001234567` | Opens the dialer with a validated number. **You place the call**; the app does not directly call. Contact names are not supported yet. |
| Messages | `text 03001234567` | Opens a messaging app addressed to that number. **You write and send** the message. |
| Alarm | `set alarm for 7:30 am` or `set alarm for 19:30` | Shows a confirmation then requests an alarm in the clock app. The clock app may set it immediately; verify there. Dates and repeating alarms are not supported. |
| Timer | `set timer for 10 minutes` | Shows a confirmation then requests a timer in the clock app. The clock app may start it immediately; verify there. |
| Flashlight | `turn on flashlight`, `turn off flashlight` | Requests torch mode where supported; availability can change if the camera is busy. |
| Volume | `media volume up`, `media volume down` | Adjusts media volume if permitted and not fixed. |
| Settings | `open settings`, `open Wi-Fi settings`, `open Bluetooth settings`, `open airplane mode settings`, `open display settings`, `open sound settings`, `open location settings` | Opens the relevant system screen; **you change protected settings**. |

You can also use the buttons and searchable launcher-app list under **Phone & apps**. Android's app-visibility restrictions mean this is not necessarily every installed app. Phone, messaging, clock and torch support vary by device; absent handlers and hardware should be reported rather than faked. The clock app may decide how to handle an alarm/timer request. Never rely on a requested alarm without checking it in that app.

## Voice, offline behavior and privacy

Typed local commands do not require internet. Voice uses Android SpeechRecognizer and may not be available offline on every device. **On-device recognition only** is selected by default; it needs Android 12+ and a compatible installed on-device recognition service/language. If unavailable, type instead or explicitly uncheck it to use the device's default speech service, which may send audio online. The app does not record in the background or save audio. Text-to-speech depends on an installed engine and language.

Microphone permission is requested only after you choose voice and read the explanation. `SET_ALARM` is a normal permission for asking an existing clock app to set an alarm or timer; this is not special exact-alarm access. No internet, contacts, direct-call, SMS, camera or overlay permission is declared. Command text and transcripts remain in memory and can be cleared; they are not saved as history.

A normal third-party Android app cannot control every phone function or bypass user permissions. This preview does not yet implement contact-name calling, direct call/SMS sending, wake words, background listening, overlays, notification reading, accessibility automation, local reminders, history, web search, or online AI. More tasks can be added incrementally after testing.

## Documents and testing

- [Architecture, restrictions, permissions, and roadmap](docs/ARCHITECTURE.md)
- [Screen-by-screen UX plan](docs/UX-PLAN.md) and [concept design board](docs/design-board.svg)
- [Combined testing checklist and current status](docs/TESTING.md)

The development sandbox has neither Java nor the Android SDK. **Gradle sync, compilation, unit tests, APK generation and device testing have not been run here.** Please run the checklist and share exact errors before the next phase.

## UI refresh (0.6.0)

The approved concept has been translated into a Compose UI refresh: glass-inspired Home cards, an aqua floating navigation bar, an original orb image cropped from the selected artwork, a Voice view with manual mic controls and local result cards, a four-step introduction, and a permissions/privacy information screen. Quick command chips open an editable command draft; they do not execute calls, alarms, or other actions automatically. Microphone permission, local command routing and clock confirmation are unchanged.

The visual concepts are not a promise that every illustrated feature exists: overlay, wake word, saved history, contact-name calls, Urdu/Roman Urdu command recognition, shared-element transitions, playable audio and Lottie/Rive animations remain **unimplemented**. The orb has a simple state-driven scale transition, not a 3D animated engine. The app retains its name **Android Assistant**. No AI provider has been added. See `design/DESIGN-SPEC.md` for the original concept and `docs/TESTING.md` for the updated checklist.
