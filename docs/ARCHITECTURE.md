# Architecture and development plan

## Existing project assessment

The starting repository contained only a README, with no Android sources or established architecture. Phases 1–5 are an unverified preview: a single native Android app module in Kotlin, using Compose, manual speech, limited local commands, selected device actions and an optional direct Gemini integration. Minimum API 26 is a starting compatibility choice; compile/target SDK 35, AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21 and JDK 17 are the selected build baseline. The target SDK will need review as Android and store requirements change.

## Intended architecture

```text
Compose screens ──> ViewModels / UI state ──> AssistantCoordinator
                                                │
                  ┌─────────────────────────────┼────────────────────────┐
             Speech input                  CommandRouter             Speech output
                  │                       /    |     |    \                │
         manual / optional wake      device  utilities  search  AI      Android TTS
                  │                    │       │        │     │
        optional foreground       Android APIs │    repository / consented backend
        service + overlay              │    reminders      │
                                       └───────┴───── Room history
                                                    DataStore preferences
```

This is a target architecture, not a list of completed modules. Keep UI state in ViewModels and put Android platform integration behind interfaces; use a central coordinator and deterministic classifier/router. Repository interfaces encapsulate Room, DataStore, search, AI and reminders. The onboarding preference is observed directly from DataStore. VoiceViewModel coordinates Android speech recognition and text-to-speech; CommandViewModel uses a separate pure CommandRouter and CommandExecutor with an AndroidDeviceInfo adapter. Later features should add focused repositories and ViewModels as needed.

1. Normalize input; classify local utilities, device actions, reminder, search, conversational AI, or ambiguous/unsupported. Prefer local rules and request clarification rather than guessing.
2. The executor checks capabilities and permissions, confirms sensitive actions, and reports actual success or failure. Opening a dialer is not the same as placing a call; opening settings is not the same as changing a protected setting.
3. Only explicitly consented online requests go to a backend or provider; history is saved locally only when enabled. Never send raw audio by default. TTS speaks only responses the user enabled.
4. Search results must be retrieved from a real provider, with source URLs and timestamps. A summarizer receives explicitly selected retrieved material; distinguish citations from generated text. No provider key is bundled. Gemini uses a user-supplied, temporary in-memory key after explicit consent; a backend remains the recommended production architecture.

## Wake word and floating approach — investigation, not implementation

- Manual, user-initiated in-app voice is the reliable fallback. An optional notification action may reopen the app for activation; it must not be represented as hands-free wake detection.
- Investigate an actual on-device keyword spotting engine (for example Picovoice Porcupine with custom phrase models, subject to its licensing, access-key handling, exact phrase support, device compatibility and measurement). Evaluate alternatives and model size, CPU, power, false accepts/rejects and privacy on real devices before choosing. Do not loop Android SpeechRecognizer as a substitute. No wake model or SDK has been integrated; neither phrase is guaranteed available.
- If feasible, start a microphone-type foreground service **while the activity is visible after explicit opt-in**, show its persistent notification and listening state, and provide stop controls. Android 12+ restricts background foreground-service starts; Android 14+ checks while-in-use microphone permission when creating a microphone FGS, so a background launch can fail even when permission was previously granted. Android 15 further restricts launching microphone foreground services from boot. Vendor battery policies can also stop services. A foreground service does not grant unrestricted or invisible listening. Check OS rules and exceptions at implementation time.
- Coordinate microphone ownership: pause wake capture before starting SpeechRecognizer, release audio resources and resume only if still enabled and permitted. Availability, language, offline mode, network use and recognition behavior depend on the installed recognition service; Android SpeechRecognizer is not a guaranteed offline or continuous recognizer.
- The optional overlay uses `SYSTEM_ALERT_WINDOW`, `Settings.canDrawOverlays` and `TYPE_APPLICATION_OVERLAY` (API 26+); request special access in system settings only when chosen. Keep the window small, dismissible and lifecycle-managed; overlay restrictions and OEM behavior vary, and sensitive system screens can hide/block overlays. If permission is denied or drawing fails, use the notification / visible activity fallback. Validate actual behavior on supported devices; no overlay exists yet.

## Permission and capability matrix

The preview declares RECORD_AUDIO (requested only after a voice explanation) and INTERNET (normal permission, used for opt-in Gemini). It declares no special access. Request future permissions only at point of use, explain first, handle denial and allow other features to work.

| Capability | Access / status | When and why; user control / fallback |
|---|---|---|
| Voice recognition | `RECORD_AUDIO` runtime | Explain and request when starting voice; deny → typed/manual controls. Microphone service additionally needs `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, a microphone service type and visible user-initiated start. Stop service from app/notification. |
| Internet | `INTERNET` normal manifest permission; no runtime prompt | Declared for optional Gemini. Explain provider, data sent and consent before each upload; local functions remain usable. |
| Notifications | `POST_NOTIFICATIONS` runtime on API 33+ | Ask when enabling reminders/notifications; denial limits notification visibility. Foreground services still require a notification; Android may show its notice in Task Manager rather than notification drawer when denied. |
| Floating window | Special overlay access in system settings | User enables only for floating interface; offer settings link and explain how to turn off. Fallback to activity/notification. |
| Accessibility | User explicitly enables declared accessibility service in system settings | Only for a specific legitimate, disclosed accessibility task. User may disable in settings; no unrestricted access to app data. Review Play policies and service disclosure before implementation. |
| Notification reading | User grants notification-listener special access in settings | Only for explicitly enabled reading; disclose potentially sensitive notification content and revoke in settings. |
| Camera | No runtime camera permission needed merely for supported torch APIs on many devices; hardware/API behavior must be checked | Request camera permission only if a future camera feature actually needs it; gracefully handle unavailable/busy torch. |
| Contacts | `READ_CONTACTS` runtime only if explicitly required | Prefer user-selected contact picker; deny → enter number manually. |
| Phone | Dialer via `ACTION_DIAL` needs no `CALL_PHONE`; direct calls require it | Prefer opening dialer for user confirmation; do not place calls automatically. SMS compose intents leave sending to the user. |
| Exact alarms | Special exact-alarm access where applicable on API 31+ | Prefer inexact WorkManager/alarms; ask for exact access only for a genuine user-facing time-critical feature, check `canScheduleExactAlarms`, and provide fallback. API 33+ policies and newer install defaults vary. |
| Wi-Fi / Bluetooth / brightness | APIs vary with OS, device and target | Generally open system settings/panels for user control; third-party apps cannot silently toggle Wi-Fi or Bluetooth on modern Android in ordinary cases. Brightness changes may need special write-settings access; avoid requesting by default. |
| Installed apps | Package visibility restrictions on Android 11+ | Declare narrow `<queries>` for supported discovery; avoid broad `QUERY_ALL_PACKAGES` unless justified and policy compliant. Launch availability varies. |

Permission Center will show actual OS status, rationale and settings links, not simulated checkmarks. Internet is normal access, not an on/off runtime permission. Users can revoke runtime access in system app settings and special access in the corresponding system settings. No hidden workaround.

## Phased roadmap and approval gates

Each phase requires Android Studio build and relevant real-device tests before approval; document unresolved limitations rather than asserting success. Later files and dependencies below are planned, not present.

| Phase | Objective and representative files/dependencies | Test / permission gate |
|---|---|---|
| 1 | Project setup, design system, onboarding, home, settings; `MainActivity`, `ui/`, `data/preferences`; Compose Material 3 + DataStore | Build on API 26 and current Android; onboarding persistence, back, sizes; no runtime permissions. |
| 2 | Manual single-shot recognition and TTS readback; `voice/`, VoiceViewModel; Android speech APIs | Implemented, not yet built or device-tested. Explain/request microphone at activation; test denial, language/service availability, lifecycle, TTS and offline limitations. |
| 3 | Deterministic local classification and time/date/battery; `commands/`, CommandViewModel, JUnit 4 | Implemented, not yet built or tested. Unit-test routing, ambiguity and unavailable results; confirm local tasks without network. Only explicit supported English phrases are accepted. The separate Phase 4 action router handles a small set of device requests; Gemini is opt-in and separate. |
| 4 | Selected app launching, settings, dialer and media volume; `device/` | Source implemented, unverified. Test API/OEM, package visibility, settings fallbacks and explicit action. No direct calls/messages or silent Wi-Fi/Bluetooth toggling. |
| 5 | Consented Gemini conversation; `ai/`, Retrofit/OkHttp; temporary user-supplied app-side key | Source implemented, unverified. Test consent, context, no network, errors, clear and TTS. No bundled key; for production use a secure backend. Free quota, pricing and model availability are provider-dependent. |
| 6 | Real search + sourced summaries; `search/`, approved provider/backend | Verify real links, attribution, error handling and consent; never fabricate results. |
| 7 | Optional overlay, `floating/`; system overlay permission | Test enable/deny/revoke, cleanup, accessibility, OEM/lock-screen restrictions and fallback. |
| 8 | Investigate on-device keyword spotting and microphone FGS; `voice/`, `assistant/` | Benchmark models/licensing, battery, false triggers, API restrictions, notification and stop; manual fallback if unsupported. |
| 9 | Actual permission center; `permissions/` | Check live system state on return, first explain and request at use, denial/revocation paths on multiple Android versions. |
| 10 | History + retention and deletion; `history/`, Room, DataStore | Migration, category/filter/search/deletion, disabled history, privacy and persistence tests. |
| 11 | Optional accessibility interactions; accessibility service and disclosure | Explicit opt-in, least privilege, permitted accessible nodes only, Play policy and privacy review; test revocation. |
| 12 | Hardening, reminders, privacy review, APK and presentation | Integrate reminders using WorkManager/AlarmManager as appropriate, test exact-alarm fallback, connectivity, lifecycle, battery, security and real devices; document actual test results and release steps. |

Reminders may be implemented earlier when the command phase requires them, only with approval; the requested phase ordering places final integration in Phase 12. For every phase, supply exact build/test steps, explain new dependencies and permissions, and stop for approval. Production AI/search architecture and wake engine choice require a separate decision before implementation. No production backend, account, paid provider, models or keys are supplied by this project.

## Current direct Gemini choice and trade-offs

The user chose a temporary key in the app for testing. `GeminiViewModel` holds a masked key and up to four exchanges in memory, clears both on leaving the Gemini screen, and sends the key as an HTTPS header to a fixed Google endpoint using Retrofit/OkHttp. Redirects and HTTP logging are disabled. Each send requires separate consent; no local command or device data is automatically sent, and model output is never executed. Audio is not sent by this integration. Google may use free-tier content to improve products; verify current terms and avoid sensitive data. Client-side keys can still be extracted from memory on compromised or debugged devices. A production deployment should move provider credentials behind an authenticated, rate-limited backend and review costs, retention and privacy.

The app opens only launcher-visible activities, system settings, Wi-Fi/Bluetooth settings and the dialer; it can adjust media volume. It does not silently toggle protected connectivity, place calls, send messages, or automate other apps. Exact app-label matches prevent guessing; ambiguous names require selection. Android package visibility means this is not a complete installed-package inventory.
