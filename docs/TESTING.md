# Testing and verification

## Current status

The latest source update adds in-place Home voice, manual floating shortcut, optional Room history, Firebase profile integration and changed navigation. **No Android build, Gradle sync, unit test, emulator, Firebase request, or device test has been run in this environment** because Java and the Android SDK are absent. Static checks passed for manifest/resource XML, declared permissions, wrapper JAR integrity and the absence of a bundled Firebase configuration. `./gradlew --version` failed because Java is missing. These checks are not substitutes for Android Studio tests. Record errors and OS/device details.

## Android Studio and real phone

1. Follow README setup with JDK 17 or 21 and SDK 35. Sync; run `./gradlew testDebugUnitTest`, build and install a debug APK. Capture full error messages. Test on API 26 and current Android, including the user's real device.
2. Fresh launch: onboarding and Home. Tap Talk; verify permission explanation, denial, grant, and actual recognizer behavior. No background mic should start. After a recognized final local command, confirm the orb/state reflects the service, result displays, and no second action occurs. Try silence and note whether the phone's recognizer respects the 2-second hint; no exact timing is guaranteed. Test background, lock, rotate and Back.
3. Test time/date/battery, known/unknown app, call with a safe number, text and alarm/timer. Confirm the dialer does not place a call; messaging does not send; the timed clock request requires explicit confirmation; verify/delete test alarms in the clock app. Test unsupported and ambiguous commands; no AI/network request should be made for local routing.
4. Navigate Home/History/Chat/Profile and Settings via the top gear. History starts disabled. Opt in, run a local command, search/delete it and clear all; turn saving off and verify existing entries remain until deleted and future ones are not saved. Test rotation/process recreation and number redaction, and review sensitivity of stored text.
5. Settings → floating shortcut: explain/deny overlay access, allow and return; enable notification permission on Android 13+ if desired; start shortcut; put app in background; tap the panel, close it, and use notification Stop or Settings Stop. Confirm it does **not** capture audio or detect wake words. Test overlay restrictions on lock and sensitive screens. If notifications are denied, check Android Task Manager. Do not expect wake phrase detection.
6. Profile without Firebase config should explain unavailable setup. Follow README Firebase instructions, enable Email/Password, sync and reinstall; test creating an account, sign in/out, wrong password, no network and app restart. Do not share passwords or project files in chat. Check history is not uploaded. Firebase and Play policy must be reviewed before distribution.
7. Permission center state should update after system changes; only microphone is requested for voice; overlay and notification access are contextual. Test denied permission, on-device-only availability and switching to default recognizer. Device speech services can use network independently of the app.
8. Test large fonts, keyboard, RTL layout, TalkBack labels, small screens, system navigation insets and all Back buttons. Urdu/Roman Urdu recognition is not implemented.

**Open wake-word work:** no real models or engine are included. See `WAKE-AND-PROFILE.md`; do not treat the manual overlay as a wake-word implementation or report it as one.
