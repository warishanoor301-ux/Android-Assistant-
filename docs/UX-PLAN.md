# Screen-by-screen UX plan

The [design board](design-board.svg) is a concept for the complete product, not evidence that the depicted screens or data work. The current build adds manual voice and local utilities and a phone/apps screen to the Phase 1 foundation. All require device verification; the previously added separate Gemini screen was removed.

## Design system

Background `#0B1013`, surface `#151E23`, accent `#5ED7D1`, primary text `#E8F0F0`, secondary `#9BAEB5`, border `#304047`. Solid colors only; no gradients or purple. Use Material 3 typography, 24 dp outer spacing, 16–18 dp corner radii and restrained line icons. Keep touch targets at least 48 dp, provide descriptions for icon buttons, support font scaling, scroll long content and respect system insets. Test contrast and TalkBack on devices. The board's illustrative dimensions are not fixed layouts.

## Planned screens

1. **Splash / loading:** name and tagline while stored onboarding state loads; never an artificial wait. Phase 1 has a lightweight in-app loading state, not a custom Android SplashScreen API implementation.
2. **Onboarding:** concise purpose and privacy expectations; a single Get started action. No batch permission request. Implemented in Phase 1.
3. **Home:** greeting, settings, voice state and recent activity once implemented. The mic graphic is decorative; a separate Open voice button opens the manual voice screen. No fabricated recent activity is shown.
4. **Listening:** visible microphone state, recognized transcript, cancel and useful errors; no misleading listening indicator. Phase 2 implements manual single-shot recognition, transcript, cancellation, errors and optional transcript readback. Phase 3 adds explicit local command execution and optional response speech; awaiting device verification.
5. **Floating assistant:** compact dismissible overlay with mic state, transcript/response preview, expand and stop; only with special access and explicit user action. Planned for Phase 7.
6. **Conversation:** clear user/assistant turns, text entry, speak/stop, failure and privacy disclosures; no fabricated results. Planned: assistant-owned conversation and optional AI responses integrated behind the router, not a separate provider-branded screen. No online AI is currently implemented.
7. **Search:** query, genuine source titles/snippets/URLs and open-source action; clearly label generated summaries. Planned for Phase 6.
8. **Apps:** searchable visible installed apps and launch action, with Android package visibility explanation. A launcher-visible apps and selected system actions implementation is present but unverified.
9. **Phone utilities:** supported functions and honest system-settings fallbacks, hardware/error feedback. A launcher-visible apps and selected system actions implementation is present but unverified.
10. **History:** search, category filters, details, individual delete and clear confirmation; timestamps and status; retention and opt-out controls. Planned for Phase 10.
11. **Permission Center:** plain-language purpose, live status, contextual enable/settings and revocation instructions; never auto-request everything. Planned for Phase 9.
12. **Reminders:** list, add/edit, enable/disable and delete, with accurate scheduling/notification status. Planned for Phase 12 integration.
13. **Settings:** concise links to implemented preferences; Current settings supports back and replaying introduction only.
14. **Privacy controls:** local history toggle, retention/deletion, online consent, wake listening and stop; planned as their respective features arrive.

Navigation will be chosen as screens become functional. Avoid enabling navigation to placeholder screens. Treat the attached reference as general guidance, not a literal blueprint: do not use the cartoon mascot, crowded navigation, fake permission statuses, or unimplemented controls.

## UI refresh 0.6.0 status

A first Compose translation of the approved concept is present: four-step onboarding, Home hero and functional quick-command drafts, floating Home/Voice/Apps/Settings navigation, manual Voice with the selected orb artwork and local result cards, privacy information, and updated theme/rounded controls. This is not the full design: no overlay, wake word, history, Urdu/RTL localization, conversation recording/playback, attach feature, shared-element animation, light theme or Rive/Lottie assets have been implemented. System RTL layout support alone is not Urdu command support. The orb artwork is decorative, with a simple state-driven scale transition; microphone status comes from recognition state. Android build and visual/accessibility testing are still required.

## Update 0.7.0 — unverified

Home now hosts manual voice; navigation opens Chat, History and Profile, with settings behind the gear. History is opt-in local Room storage. The optional overlay is a manual shortcut, not the voice-activated overlay in the concept. Firebase signup/sign-in requires the student's own Firebase configuration. No wake models, background listening or voice-triggered popup exist yet. See `WAKE-AND-PROFILE.md` and `TESTING.md` for limits and device checks.
