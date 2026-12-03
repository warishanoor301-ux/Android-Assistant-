# Wake word, floating shortcut and account setup

## Current behavior

The Home microphone is user-initiated and only listens while the app is in use. The floating shortcut is manually started by the user from Settings after overlay permission. It shows a persistent foreground-service notification (subject to Android notification permission), can be stopped, and opens the app when tapped. It does **not** start the microphone, show live speech, or respond to a wake phrase. There is no background microphone service and no unattended capture in this version.

## Open-source wake-word plan — not implemented

The user chose an open-source on-device approach. Candidate: an Android/Kotlin openWakeWord implementation using ONNX Runtime, with trained custom models for **both** “Hey Assistant” and “OK Assistant”, plus its preprocessing and embedding models. Repository examples referring to `hey_assistant.onnx` are examples, not evidence that the correct trained, compatible model has been supplied. Before implementation, acquire or train both models, verify licenses and model I/O compatibility, measure false positives / false negatives and latency on the target phone, and document model origins. No keyword models, engine or foreground microphone capture are included in this update.

A future microphone foreground service must be explicitly enabled while the activity is visible, request microphone access only after an explanation, declare the correct Android microphone FGS type and permission, show a persistent listening notification and stop button, hand microphone ownership to/from SpeechRecognizer, and release audio on stop, denial or failure. Android 12+ limits background service starts; Android 14+ checks microphone while-in-use permission when a microphone FGS starts; Android 15 has additional overlay/FGS and boot restrictions. Screen-off and device-lock behavior and OEM battery policies differ. No unrestricted hands-free or device-off operation is promised. If unsupported, the manual in-app and floating shortcut are fallbacks.

The current `specialUse` foreground service is limited to a user-started floating shortcut, **not a wake-word service**. Its notification has a stop action. Android 13+ notification denial affects drawer visibility; Android still requires the foreground-service notification. Before Play distribution, review current policy on special-use foreground services and overlay access; this is a development preview, not a policy approval.

References: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start · https://developer.android.com/develop/background-work/services/fgs/service-types · https://github.com/Re-MENTIA/openwakeword-android-kt

## Firebase account

The selected authentication approach is Firebase Authentication email/password. The SDK and opt-in conditional Google Services plugin are included, but no Firebase project, account, server or credentials are supplied. `app/google-services.json` must be supplied by the student locally; see README. It is excluded by `.gitignore`. `INTERNET` is required for sign-up and sign-in. Firebase manages authentication state; the app does not write passwords into its own database. Room history stays local and is not synced. No Firebase functionality was tested in this environment.
