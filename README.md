# Android Assistant

**Your Voice. Your Control.** Native Kotlin / Jetpack Compose Android app, currently a development preview. This branch contains source changes, **not a verified APK**.

## What is included

- **Home:** tap **Talk to Assistant** to begin a user-initiated voice session on the same screen. The orb reflects listening state. When Android's recognizer returns a final transcript, supported local commands execute; alarm/timer requests first require confirmation. Calls open the dialer rather than calling automatically, and messages open the messaging app. We request about two seconds of silence, but recognizer services may ignore this hint; timing is not guaranteed.
- **Chat:** type commands and use manual speech with a local response. There is no online AI in this version.
- **History:** Room local database; saving is **off by default**, enable it on the History screen. Phone-number-like strings are redacted; other command text may still be sensitive. Search, delete one or clear all; switching off prevents future saves but does not delete existing entries.
- **Settings:** on-device speech preference, permission information, phone/apps screen, and a user-started **floating shortcut**. The floating window opens the app when tapped, and can be closed or stopped from the notification or settings. It does **not** listen in the background or activate by voice. Android may restrict or hide overlays and background launches; it may be stopped by the OS.
- **Profile:** Firebase email/password sign-in and signup code is present, but only works after you configure your own Firebase project (instructions below). Offline phone commands do not need an account.

**Not yet implemented:** real “Hey Assistant” / “OK Assistant” wake words, background microphone capture, voice-triggered floating popup, overlay speech/result UI, online AI, full phone control, screen-off wake guarantees, and automatic contact-name calling. No fake wake word or continuous restarting of SpeechRecognizer is used. A supported open-source on-device wake engine and **trained models for both actual phrases** must be added and tested before this can work. Android 12+ background start restrictions and Android 14+ microphone foreground-service rules, lock-screen restrictions, battery policies and vendor behavior mean screen-off wake cannot be guaranteed on every device. See [wake plan](docs/WAKE-AND-PROFILE.md).

Android only exposes some phone actions to ordinary apps. App discovery covers visible launcher activities, not every app/service on the device. System settings are used for protected connectivity changes. A normal app cannot silently control every other app or bypass permissions.

## Android Studio setup

1. Download this branch ZIP and extract it. Open the extracted **root folder**, containing `settings.gradle.kts`, in Android Studio.
2. Use **JDK 17 or 21** for Gradle (not JDK 25 with this wrapper). Install Android SDK Platform 35 and requested build tools. Allow Gradle sync to download dependencies.
3. Select `app` and a device running Android 8.0 / API 26 or later; a real phone is recommended. Run the app.
4. Build a debug APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)** or `./gradlew assembleDebug` (`gradlew.bat assembleDebug` on Windows). Output: `app/build/outputs/apk/debug/app-debug.apk`. Run unit tests: `./gradlew testDebugUnitTest`.
5. See [test checklist](docs/TESTING.md). **The development sandbox lacks Java and the Android SDK**, so Gradle sync, compilation, APK generation, unit tests and device tests were not performed for this update.

## Firebase profile setup (optional)

1. Create a Firebase project, add an Android app with package name **`com.androidassistant`**, and enable **Email/Password** under Authentication → Sign-in method.
2. Download that project's `google-services.json` from Firebase Console; place it at `app/google-services.json` on your computer. The file is intentionally Git-ignored. Sync Gradle and reinstall/run the app.
3. Open **Profile** to create an account or sign in. Test with internet access and an account you control. If no file is present, the app remains buildable and Profile reports that Firebase is not configured. The app does not ship an account or a fake login. Protect your project settings and apply Firebase security rules appropriate to any future data storage; authentication does not sync command history.

## Permissions and privacy

Microphone is requested when starting voice, not on launch. On-device-only recognition is the default on Android 12+ with a compatible service; if unavailable, type instead or choose the device speech service in Settings, which may send audio online. The app requests overlay access only when you enable the shortcut. Android 13+ notification permission is optional; if denied, the foreground service notice can be shown in Android's task manager instead of the notification drawer. The foreground service is for a manual shortcut, not microphone listening. `INTERNET` is declared for optional Firebase authentication; `SET_ALARM` permits requests to the clock app. No direct-call, SMS, contacts or camera permission is requested.

The previous Gemini screen and API are removed. History is not uploaded to Firebase. Data, commands and Android permissions must be tested on the actual phone.
