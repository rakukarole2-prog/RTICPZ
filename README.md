# RTICPZ Android App

RTICPZ is an original Android creator-media app project. This repository currently contains an **offline/local-first Android install build**, not a complete public social-media service.

## Current app-side features

- RTICPZ-branded Home, Create, Music & Audio, and More navigation
- Local video, photo, and audio file selection through Android document picker
- Media details, local previews, audio playback, and video playback controls
- Video upload form with title, description, category, visibility, comments/sharing defaults, thumbnail/subtitle selection, and rights confirmation
- Photo draft form with title, description, category, visibility, rights declaration, and AI-generated/altered label
- Audio draft form with title, creator/artist, description, and rights confirmation
- Local video editor setup and audio-mix preferences
- Local profile and creator-profile preferences
- Local draft details, draft deletion confirmation, and local watch history
- Creator Desk entry point without fabricated view, revenue, or audience statistics
- Privacy, Terms, Copyright, Community Guidelines, and Safety Center draft information screens

## Important limitations

- Media selection, preview, and draft saving happen on the device; saving a draft does **not** upload or publish it.
- Profile, visibility, creator settings, and preferences are stored locally. They do not enforce online privacy or account security.
- There is no production authentication, account recovery, cloud media storage, public feed, online search, real comments/reactions, follow/subscription system, moderation backend, live streaming, ads, analytics, gifts, monetization, or creator payouts yet.
- Online features must be connected to server APIs and tested before being described as active.
- Legal policy screens are drafts and require professional review before public launch.
- Real-device usability, media-provider compatibility, accessibility, and release signing still require final QA.

## Build

GitHub Actions workflow: `.github/workflows/android.yml`

It builds a debug APK with Gradle and uploads it as the `RTICPZ-APK` workflow artifact. A successful debug build is not the same as a signed Play Store release.

## Next project phase

After app-side UI and local functionality are finalized and checked, proceed to server/database design, secure account services, media storage and delivery, privacy enforcement, moderation/report handling, and verified analytics/monetization.
