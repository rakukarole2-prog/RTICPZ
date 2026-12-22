# RTICPZ Settings Batch 01 Audit

Date: 2026-12-22
Scope: first 50 controls in the existing Android settings registry (groups 1–8, not a new duplicate registry).

## Included groups and control count

| Group | Controls |
|---|---:|
| Account Settings | 6 |
| Privacy Settings | 6 |
| Security & Login | 6 |
| Notification Controls | 9 |
| Language Settings | 5 |
| Data Saver | 5 |
| Playback Settings | 7 |
| Download Settings | 6 |
| **Total** | **50** |

## Placement review

- Account/profile visibility and profile discovery remain in Account Settings / Privacy Settings.
- Login alerts, trusted-device preference, active-session review, remote sign-out and two-step verification remain in Security & Login. Session review, remote sign-out and two-step verification are backend-required and stay visibly locked.
- Notification categories and quiet-hour preferences remain in Notification Controls.
- Interface and content language preferences remain in Language Settings; English is the first/default selection.
- Streaming and preview data controls remain in Data Saver.
- Autoplay, position memory, captions, playback quality/speed and full-screen preferences remain in Playback Settings.
- Download quality, Wi-Fi-only downloads, storage reminders, location and expiry cleanup remain in Download Settings.
- No new feature group or duplicate panel was added. Existing aliases continue to route to canonical groups.

## Code changes in this batch

1. Language choice options now place English first so a new local preference defaults to English.
2. The explicit "Reset language preference" action clears this group's stored local preference keys and returns to defaults.
3. "Reset this feature's settings" now clears every stored representation for each control: boolean key, text value, dropdown choice and slider level. Previously, text/dropdown/slider values could survive reset.

## Status and limitations

- **WORKING IN CODE (local only):** preference controls are rendered; values are stored in Android SharedPreferences; local reset now clears all supported value suffixes.
- **PARTIAL / DEVICE TEST REQUIRED:** correct rendering, persistence after process restart, reset confirmation and accessibility have not yet been tested on a physical Android device.
- **BACKEND / EXTERNAL REQUIRED:** account discovery enforcement, profile privacy enforcement, authentication, active-session listing, remote sign-out, two-step verification, push notifications, server-backed data controls, adaptive playback streams, subtitle track delivery, secure offline downloads and expiry cleanup.
- The presence of a local preference does not activate any of those server services.

## Release gate

The commit triggers the repository's Debug APK GitHub Actions workflow. The workflow result must be checked separately. No release APK is approved by this batch. Physical-device testing remains outstanding.

## CI result update

- GitHub Actions run #99: Debug APK build step **SUCCESS**.
- APK artifact `RTICPZ-APK` was uploaded by CI (artifact ID: `17510963866`).
- This is an automatic development/debug artifact only, not the final signed release APK.
- Physical-device behavior, restart persistence, accessibility and backend enforcement are still unverified.
