# RTICPZ Settings Design Standard
Updated: 2026-12-22
Status: product and implementation standard for the APK-first phase.

## Product decision
RTICPZ is a video-first creator and viewing platform. Do not add social-photo-network concepts such as Stories/Status or a separate photo-feed clone. Photo upload remains a secondary media capability. The APK-first phase is for local screens, navigation, setting controls, validation, and device persistence. Do not connect or deploy the online server in this phase.

## Non-negotiable setting model
Every setting must have explicit metadata before it is rendered:
- Stable unique key and canonical feature group.
- Human-readable title and short explanation of its effect.
- Control type: switch, single-choice list, multi-choice list, slider, numeric input, text input, time/range picker, action row, or read-only status.
- Default value and allowed values/range.
- Scope: device-local, draft-local, account preference (reserved for later sync), or server-enforced (locked in APK-only phase).
- Dependency/availability rule and safe fallback.
- Validation rule and reset behavior.

Do not infer the control type from label text in the final implementation. Label matching may be used temporarily during migration only. Do not silently make the first option ON. A switch is only for a true independent yes/no preference.

## Control selection rules
- Switch: reversible boolean preference (autoplay, sound, save history, notify me).
- Single-choice list: exactly one option (quality, language, speed, visibility default, sorting, theme).
- Multi-choice list: several independent choices (preferred content categories/languages).
- Slider: continuous bounded value with a visible numeric value (volume, caption size where appropriate).
- Numeric input: validated number with unit and min/max (upload limit, reminder threshold).
- Text input: user-authored text with length/format validation (blocked words, bio, tags).
- Time/range picker: quiet hours, schedule, date range.
- Action row: perform an action (clear history, export data, reset settings, sign out); never render as a switch.
- Read-only status: show current state and why it is unavailable (backend required, permission not granted, not eligible, feature disabled).
- Permission: request only at the point the user invokes the feature that needs it; explain why and gracefully handle denial.

## Default and safety rules
- Do not enable an option merely because it is the first item in a list.
- Privacy defaults are conservative: profile/private data hidden unless user chooses otherwise; playlists private by default; precise location never collected by default.
- Autoplay and mobile-data-heavy behavior default off or data-conscious.
- Captions are available and easy to enable; respect the user's saved choice.
- Upload defaults must require an explicit audience/visibility selection before publishing; never silently publish publicly.
- Copyright/ownership confirmation is a publishing step, not a pretend switch that grants rights.
- Age/guardian eligibility, moderation, payouts, ads, gifts, live access, and admin privileges are not unlocked by local switches. Show a clear locked/status row until server and policy safeguards exist.
- Do not store passwords, OTPs, identity documents, or sensitive verification material in ordinary preferences.
- Never describe a local preference as an online-enforced privacy/security control.

## Feature-specific control guidance
### Account, profile, privacy, security
- Account: profile fields are edit actions/text fields; public profile preview is an action.
- Privacy: visibility choices are lists; individual discoverability/contact switches are independent booleans.
- Security: MFA/session revocation are secure account actions and remain unavailable offline; login alerts are a preference.
- Recovery/deletion: export, recovery review, and deletion are guided actions with confirmation and re-authentication, not toggles.

### Video upload, editor, publishing, movie library
- Upload: quality/resolution, frame rate, language, category, audience, visibility and schedule are choice/picker controls. Wi-Fi-only and notify audience are switches. Title/description/tags are validated text fields.
- Publishing: Publish now, schedule, save draft, replace media, and delete are action rows with confirmation. Public release must never be the default.
- Editor: trim/crop/rotate/preview are actions; aspect ratio, export quality and frame rate are choices; volume is a slider.
- Thumbnail: choose frame, select image, preview, replace and remove are actions, not switches.
- Movie library: catalogue filters are choices; playback quality is a choice; offline availability is a read-only license status until licensed server delivery exists. Do not provide unrestricted copyrighted-movie downloads.

### Viewing, audio, playlists, history, search
- Player: quality, speed, captions, and skip interval are choices; autoplay and remember position are switches.
- Captions/accessibility: caption language and text size are choices; high contrast/reduce motion are switches; screen reader support is descriptive and system-compatible.
- Audio: music/voice mix are sliders; sound selection and language are choices; rights/attribution is read-only status or a required publishing confirmation.
- Playlists: create/rename/reorder/remove are actions; visibility is a choice; private is the safe default.
- Watch history: pause history is a switch; clear all/remove one are confirmed actions; retention is a choice.
- Search: safe search is a clear preference; history save is a switch; clear history is a confirmed action; blocked terms are validated text.

### Comments, BOOM/BOOMER, audience and creator tools
- Comments: allow comments is a switch; sorting is a choice; blocked words are text; hide/report/pin are actions or server status, not local toggles.
- BOOM/BOOMER: enable reaction types and sound/animation are separate preferences; anti-abuse limits are server-enforced and shown as status.
- Creator analytics: date range and metric filters are choices; export is an action; analytics are not fabricated when no backend data exists.
- Creator tasks/monetization/gifts/sponsorships: eligibility and balances are read-only server status; claiming/redeeming is an authenticated action and remains locked until legal, safety and payment gates pass.
- Owner/Admin Control Room: role, audit, MFA and privileged actions are server-enforced. Local settings must never grant owner/admin authority.

## Settings navigation and usability
- Keep one canonical settings registry. Every feature links to its existing group; no duplicate settings groups.
- Provide search/filter across settings, clear group descriptions, current value summaries, reset-this-group and reset-all with confirmation.
- Show save feedback only after local persistence succeeds. Unsaved text edits must be saved predictably (explicit Save or reliable focus/submit handling).
- Group related settings and separate destructive actions at the bottom.
- Add accessible labels, adequate touch targets, readable contrast, keyboard/screen-reader behavior, and scalable text.
- Explain when a control is unavailable and what must happen before it can be enabled. Do not present demo controls as functional features.

## APK-first implementation phases
1. Build a typed settings registry for all existing canonical groups and audit every control against this standard.
2. Replace generic label-heuristic controls with explicit typed metadata.
3. Use a robust local preference store with migrations and persistence tests. Android recommends Jetpack DataStore for new key-value preference storage; use Room only for structured/queryable local records.
4. Add settings search, value summaries, reset flows, and import/export only where safe and useful.
5. Run automated tests, clean builds, accessibility checks and physical-device QA.
6. Only after APK screens/settings are complete, plan account/server sync and backend enforcement. A local switch must never substitute for server authorization.

## Release gate
A feature is marked complete only when its UI action works, its correct setting type and default are implemented, the value persists across app restart, reset behaves correctly, accessibility is acceptable, and tests pass. A successful CI build alone does not prove feature completion.
