# Assistant — UI/UX design specification

**Status:** Visual concept only, not an implemented Android UI, runnable prototype, animation file, or test report. The three selected artwork images are AI-generated. The source of truth for exact copy, accessibility, and component behavior is this document, not the generated pixels. The repository app is still named **Android Assistant** and is unchanged by this design exercise; “Assistant” is the name requested for this concept. Confirm any product rename before implementation.

## Deliverables

- [Three-screen board](assistant-three-screen-board.png): original Home, Voice and Result concepts on an aqua canvas, with individual concept art: [Home](assistant-home.png), [Voice](assistant-voice.png), [Result](assistant-result.png).
- [Visual component library](component-library.svg): buttons, chips, cards, navigation, bubbles, action preview, overlay and palette.
- [Supporting-screen board](supporting-screens.svg): original vector concepts for onboarding, permissions, settings, overlay (pill and expanded) and recovery states. Open in a browser for a scalable view. The permission ring represents optional setup, **not** a privacy score or a demand for all permissions.
- This specification: component library, type/color tokens, all screens, prototype flow, accessibility, motion, and production notes.

**Artwork caveat:** Image-generated text is illustrative and can contain spelling errors, inaccurate status labels, and example controls. In particular, the Home art’s contact/hands-free/history copy and the Result art’s WhatsApp line are not evidence those features exist. Do not ship the flattened images as functional UI. No contact name, wake word, history, automatic voice call, message sending, audio playback, attachment, or overlay feature is implied by this board.

## Visual direction and tokens

The user’s latest design direction intentionally supersedes the earlier no-gradient design restriction for this **concept**. Before implementing it, confirm that the gradient/glass direction and name change should apply to the production app.

| Token | Value | Usage |
|---|---|---|
| `background` | `#06141A` | Primary deep navy-teal canvas. |
| `backgroundRaised` | `#0A1F24` | Section backgrounds and safe subtle variation. |
| `surface` | white at 6–10% over background; fallback `#14272C` | Glass-style cards; use opaque equivalent if transparency is unsupported. |
| `border` | `#D7FFFA` at 12% on background | 1 dp card outline; strengthen for focused controls. |
| `accent` | `#00E5C7` | Primary interactive color and status emphasis. |
| `accentSecondary` | `#22D3EE` | Restrained gradient end and orb refraction. |
| `textPrimary` | `#F1FAF8` | Headings and primary content. |
| `textSecondary` | `#B4C9C9` | Body and supporting copy; validate rendered contrast. |
| `textOnAccent` | `#00332D` | Primary button text. |
| `error` | `#FFB4AB` | Error text/icons, accompanied by words. |
| `focus` | `#A4FFF2` | Visible keyboard/D-pad and accessibility focus treatment. |

Hero background: radial glow behind the orb fading to `#06141A`; gradient accents are reserved for the orb and primary actions, never the only status cue. Use dark translucent surfaces rather than costly real-time blur in production; artwork demonstrates the intended appearance, not a promise of shader effects. An optional light theme requires its own accessible token set; it is not designed or implemented here.

### Typography and layout

- English: **Inter** or **Plus Jakarta Sans**, licensed and packaged locally before use, with Android system sans-serif as fallback. Do not fetch fonts at runtime. No font files are included in this deliverable.
- Urdu: use an Android/system Naskh-capable fallback, such as Noto Naskh Arabic where available; select a tested bundled font if consistent coverage is needed. Verify shaping, ligatures and line-height on real devices; never force an English-only font.
- Type scale: hero 28sp/34sp semi-bold; title 22sp/28sp semibold; section 16sp/22sp semibold; body 14–16sp/21–24sp; caption 12sp/18sp. Avoid hard-coded text heights; use `sp` and support Android font scaling.
- Design frame is **412 × 915 dp**, excluding or respecting actual status/navigation insets. 8dp grid; 24dp side margin, 16dp gaps, 24dp card radius, 48dp minimum interactive bounds, 56dp primary button height. On smaller windows, use scroll and wrap; do not compress text to fit.
- Mirror layout with `start`/`end`, auto-mirrored navigation icons, and `LayoutDirection.Rtl` for Urdu. Isolate phone numbers, clock values and mixed Roman Urdu/English as LTR where appropriate. Use logical rather than visual order in accessibility traversal. Roman Urdu is written LTR and is not automatically recognized by the existing English-only router.

## Component library

The components below are **design recipes**, not code or shipped composables.

| Component | Structure and states | Behavior & accessibility |
|---|---|---|
| Primary pill | 56dp high; 24dp horizontal padding; radius 28dp; aqua fill, dark label; pressed and disabled treatments | Clear action label, one focus target, 48dp minimum; disable only when explanation is nearby. |
| Secondary pill / icon button | Transparent/glass surface, 1dp border, 48dp min bounds, 20–24dp icon | Border, focus and content descriptions convey state without color alone. Cancel must always be labeled. |
| Status chip | Icon + short label in 32dp-high rounded surface | `Ready`, `Listening`, `Processing`, `Speaking`, `Unavailable`; only show “Offline” when the active path has verified offline behavior. Do not show “Listening” unless microphone is active. |
| Feature card | 24dp radius, glass surface, icon container, title, secondary text, chevron; 16dp internal padding | Whole card is one tappable 48dp+ target. Only open a real implemented destination. |
| Command chips | 36dp visual height inside 48dp tap area, horizontally scrollable and labelled | Commands start a preview/input or an explicitly confirmed action; do not silently trigger calls or messages. |
| Suggestion row | Icon, title, supporting text, trailing chevron; 64dp+ high | Only show supported examples; an unavailable app must not be presented as installed. |
| Floating navigation | Rounded dark pill, 4 labelled tabs, active aqua capsule; account for system navigation inset | Home, History, Voice, Settings only when screens exist; hide or mark clearly unavailable rather than making dummy buttons. Navigation labels remain visible at enlarged font sizes. |
| Conversation bubble | User aligned to end; assistant aligned to start, role label in semantics; readable text and timestamp only if real | Audio waveform/play button appears only for an actually retained playable recording; current design does not record or retain audio. |
| Action result card | Title, requested detail, explicit state and primary/secondary buttons | Preview: `Alarm request`, `Cancel`, `Continue`; after handoff: `Check clock app`. Never claim an alarm was set without a verified result. Calls and messages use system handoff. |
| Text input bar | Label, text input, optional mic, send; accommodate IME and RTL | `Send` triggers local processing first. Attach control must not appear until a real attachment flow and permissions exist. |
| Overlay pill / panel | Pill min 48dp high; expanded panel with mini orb, transcript, close and stop | Uses system overlay access only after opt-in. Large enough to operate, avoids obscuring sensitive content, offers non-overlay fallback; Android/OEM restrictions apply. |
| Error / empty state | Short title, explanation, retry or fallback | Say what happened and provide a real recovery action; no red-only error signaling. |

## Screen designs and content

### 1. Home
Top app identity, actual service/status chip, hero glass orb, prompt and **Talk to Assistant**. Phone and App Control cards lead to implemented screens. Quick chips: Call, Camera, Apps, Settings, Messages, Alarm; only activate each when its corresponding real workflow exists. Two suggestions can show “Call a number” and “Open WhatsApp” if appropriate. “Papa ko call karo” is a **future** Roman Urdu/contact-name example: current recognition/router does not resolve names or understand Roman Urdu. Recent Commands is empty or hidden until a local history feature is implemented; do not seed fake history.

### 2. Voice
Full-screen orb with explicit visible mic state and stop. Home → Voice transitions to listening **only after** opt-in and actual permission check; otherwise it shows Ready/permission explanation. Transcript partials update as the service emits them; highlight recent words only when reliable word boundaries exist, otherwise render the latest transcript as a whole. Speak button, type fallback and cancel must operate through actual recognition lifecycle. The system speech service may transmit audio even if the app has no network permission; on-device recognition depends on OS, language and installed service.

### 3. Conversation / result
User text/voice-derived command, assistant response, and optional action preview. Prototype: “Set an alarm for 9:00 AM” → preview → Cancel or Continue → system clock handoff → “Check clock app.” Do not say “Alarm set” unless a reliable supported result confirms it. Calls: preview number → open dialer → user initiates call; do not show “Calling Papa…” for an unverified name. App launch: show “Requesting to open…” and real failure when known. Input actions and playback/attachments are design proposals only.

### 4. Floating overlay
Pill: orb, state, expand, dismiss. Expanded: mini orb, transcript, waveform as a non-semantic visual, concise result, stop and close. Overlay is optional and only shown after user enables system overlay access. Provide in-app or notification fallback if denied or disallowed. User’s request says “over any app”; Android can hide/restrict overlays on sensitive screens and OEMs vary, so this cannot be guaranteed. Dismiss must also stop capture if it owns the active session. A 250ms slide is a motion spec, not proof of background/wake support.

### 5. Onboarding (four steps)
1. Welcome, orb, core purpose.
2. Explain local-first operation: typed supported commands are local; on-device voice depends on service/language. **Do not promise “100% offline & private”** when platform speech services may use network or privacy depends on configuration.
3. Optional, purpose-specific access cards; open relevant permission flow **only when the user chooses a feature**, not blanket toggles. Show live Android permission status on return.
4. Wake choice “Hey Assistant” / “Okay Assistant” only when a real evaluated wake engine exists; otherwise explain “Wake word not available yet” and offer manual voice. No claim of background listening.

### 6. Permissions & privacy
Cards show name, reason, live state, enable/settings action and revocation instructions. Mic, overlay, notifications, accessibility, notification access, exact alarms and other permissions are shown only where corresponding functionality is planned or implemented. Use a neutral optional-setup ring with `x of y optional features configured`, based on real feature eligibility, never a privacy score and never imply all permissions are required. INTERNET is a normal manifest permission, not a user-toggle runtime permission.

### 7. Settings and recovery
Settings: language (English / Urdu / Roman Urdu only after actual support), speech engine, privacy/history, haptics, appearance, battery guidance. Wake sensitivity, wake word and orb style appear only when actually supported. Recovery includes empty history, unavailable on-device voice, mic denial, no match, unsupported command, no clock/dialer and camera busy; each has actionable fallback. Never assume downloadable offline speech models exist for a selected language.

## Clickable prototype flow specification

These are **prototype links to build later in a design tool**; no interactive prototype file is included.

```text
Onboarding [Skip or Continue] → Home
Home [Talk] → Voice ready → permission explanation if needed → Listen / Type
Voice [final transcript → Review] → Result [supported command]
Result [clock request → Cancel] → Result idle
Result [clock request → Continue] → system clock app → return to Assistant
Home [Phone Control / App Control] → corresponding real feature screen
Home [History] → empty/disabled history until implemented
Home [Settings] → Settings → Privacy & permissions → Android system settings → refresh status
Optional overlay opt-in → special-access screen → overlay pill ↔ expanded → close/stop
Any voice error → retry or type; denial → continue without microphone
```

Suggested test tasks: first-use manual voice without grants, call a typed number with no call placed, reject an ambiguous alarm, cancel a confirmation, revoke access in system settings, use large text/RTL, and close overlay. Verify proposed design with real users before implementation.

## Motion / Lottie / Rive handoff

No `.json` Lottie or `.riv` file is delivered. The following is a production brief for an artist and engineer:

| State | Visual | Motion target | Semantics |
|---|---|---|---|
| Idle | Orb breathing; minimal glow | Scale 0.98–1.02 over 3.0s, looping; low CPU | `Ready` — no mic in use. |
| Listening | Orb pulse synchronized to meaningful audio level, gentle rim glow | Attack 120–180ms, decay 250–400ms; clamp amplitude and update rate | `Listening` only during active recognition; visible Android mic indicator remains system-controlled. |
| Thinking | Slow internal refractive swirl, not a spinner disguised as mic | 1.8–2.4s loop; no screen motion | `Processing` after end of input. |
| Speaking | Smooth low-amplitude ripple following actual TTS state | 240–420ms envelope; stop on TTS completion/cancel | `Speaking` only while engine reports output. |
| Error | Orb returns to neutral; short border transition | 150–200ms, no shake requirement | Error text and actionable recovery; do not rely on color. |

Use a shared orb state machine (idle/listening/processing/speaking/error), not independent animations that can misrepresent microphone state. Home-to-Voice shared transition: 300–350ms spring or crossfade if Android/Compose support and performance allow; preserve bounds and respect device insets. Overlay enter/exit: slide/fade **250ms** maximum, swipe-to-dismiss only with an accessible Close button and without accidentally blocking other apps. Haptics on a real, user-enabled wake event only; expose a toggle and never fake a wake event. Respect system animation scale / reduced-motion: show a static orb and direct state changes; pause animations when backgrounded. Rive may express a state machine; Lottie can provide separate idle/listen/think/speak assets. Validate licensing, binary size, offline packaging, CPU/GPU use, battery, state-to-callback synchronization and OEM behavior before choosing. Render fallback for low-end devices. No source orb layers or production-ready animated assets are supplied; the AI concept PNGs are references, not animation sources.

## Accessibility and verification

- Aim for WCAG 2.2 AA: normal text ≥4.5:1, large text ≥3:1, non-text interactive boundaries and state cues ≥3:1. Check **composited** text against glow/card backgrounds, not token colors in isolation. Raise text or backdrop opacity where required. The muted current-word artwork is illustrative and must be corrected if it fails contrast.
- 48 × 48dp targets, correct semantics/roles and translated content descriptions, logical TalkBack order, focus visibility, and touch-independent controls. Do not announce every partial word: debounce transcript announcements and provide stable full-text semantics.
- Support at least 200% font scaling without clipped controls, RTL layouts and bidirectional text. Test with English and Urdu using real localized strings; actual translations and speech support require separate work.
- Test small screens, gesture/3-button navigation, edge-to-edge insets, IME, screen readers, reduced motion, dark/light/system settings, foreground/background and interruption behavior.
- Current app dependencies, permissions, service availability and Phase 1–4 behavior remain as documented in `../README.md` and `../docs/TESTING.md`. This deliverable does not claim any feature has been built, tested, or approved.
