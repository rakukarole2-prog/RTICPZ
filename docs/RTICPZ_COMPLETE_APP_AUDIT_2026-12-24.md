# RTICPZ Complete App Audit — 2026-12-24

## Scope and evidence
Reviewed the current GitHub `main` source for MainActivity, SettingsActivity, ProfileHubActivity, CloudDataActivity, AndroidManifest, app Gradle configuration, the master feature checklist, feature/settings integration map, settings batch audits 01–08, server setup/status documents, database migration inventory and recent GitHub Actions runs.

This is a source/repository audit. It is not a physical-device test, live Supabase test, penetration test, legal review or signed-release certification.

## Verified app shell and navigation
- The actual bottom navigation in `MainActivity.buildShell()` is Home, Create, Music and More.
- The master checklist previously claimed Home, Subs, Music, Live and Podcasts were all in the active main navigation. That claim did not match the inspected source and must not be treated as implemented.
- Home exposes Create Video, Upload Photo, Upload Audio and Creator Desk.
- More exposes video/photo/audio upload, Video Editor, private Cloud Data test, Creator Desk, Profile, Video Drafts, Watch History, Settings and draft policy/information pages.
- The dedicated SettingsActivity exposes local app, playback, data/download, content/comment, notification and privacy/account information controls. It is not a complete 124-feature settings catalogue.
- ProfileHubActivity is a local profile setup page; profile content tabs are placeholders, not online content.
- CloudDataActivity is a private test client for Supabase Auth, own-profile/settings sync and private media upload/list. It is not the public publishing/feed backend.

## Bug found and corrected in this audit
- `showHome()` set `isHomeScreen = true` before calling `clearContent()`, but `clearContent()` immediately reset it to false. Consequently, Android Back on Home was handled as if the user were on a child screen and could not exit normally.
- Corrected the order: clear the previous screen first, then mark Home as active. This is a source-level correction; physical-device Back behavior still needs confirmation.
- Added an Activity onPause safeguard to pause local video/audio when RTICPZ leaves the foreground, and clears the prepared video-player reference on destroy. Device lifecycle verification remains pending.

## Local feature status
- Video/photo/audio pickers and local preview paths exist.
- Video, photo and audio draft records are saved locally; the Drafts screen now lists each type and has edit/delete actions with confirmation.
- Draft editing and media URI durability remain subject to provider-specific permission and process-restart tests.
- Video Editor stores an edit plan (trim/crop/overlay/music/speed/volume) but does not render, mix, encode or export a new video.
- Captions can be pasted; selected subtitle files are stored as URI references but are not parsed/rendered as timed subtitles.
- Thumbnail URI can be selected/stored; full thumbnail preview/apply behavior remains incomplete.
- Playback quality, data saver, download preference, visibility and comment/remix choices are local preferences or draft metadata. They do not change remote delivery or enforce online permissions.
- Watch History is local and clearable. No online viewing history or continue-watching service is connected.
- Creator Desk intentionally shows shortcuts, not fabricated analytics or earnings.
- BOOM/BOOMER, comments, subscriptions, search, recommendations, playlists, music catalogue, podcasts, live, notifications, reports/blocks and moderation are not end-to-end online services in this build.
- Policy pages are draft information text, not final reviewed legal documents.

## Settings and buttons audit
- The visible SettingsActivity has working local preference persistence through SharedPreferences for the controls it renders.
- Spinner settings save on selection; switches save on change; clear-history, delete-drafts and reset-settings actions show confirmation dialogs.
- Some labels explicitly say “preference” or “local”, correctly limiting their promise.
- Important limitation: SettingsActivity does not render all the planned 124 feature groups or the full 1,037-entry source registry claimed in the earlier source-audit note. The inspected active Settings screen exposes only a small local subset. The 124-group/1,037-entry claim requires a reproducible source location and should not be used as proof that users can open all those controls.
- Several settings are preferences without a connected feature (e.g. online playback quality, downloads, push notifications, remote visibility). Keep them described as preferences, not working online functionality.
- Full typed setting metadata, feature-to-settings routing, per-group reset, search, validation and automated persistence tests remain incomplete.
- No physical device interaction sweep of every button/control has been performed in this repository audit.

## Security and cloud status
- Android manifest requests INTERNET and disables cleartext traffic and app backup.
- Supabase private test path uses a publishable/anon client key; never put service-role or database secrets in the APK.
- Cloud test code currently stores access/refresh tokens in app-private SharedPreferences, not production-grade encrypted token storage.
- The private media upload path is a single-request upload with a 100 MB cap; resumable upload, progress/retry recovery, processing/transcoding and publishing are absent.
- Supabase project provisioning, applying migrations to the user's project, RLS/storage isolation tests and live end-to-end tests remain pending.
- Ktor server and Android Supabase private test path are separate; the Ktor server is not proof that the Android app is connected to live cloud data.
- No public users, ads, gifts, purchases, payouts, memberships or public live chat should be enabled in the private owner-testing phase.

## Build configuration and CI
- Current app Gradle configuration: applicationId `com.rticpz.app`, minSdk 23, targetSdk 35, versionCode 9, versionName 0.9.0.
- Debug builds use applicationId suffix `.test` and version suffix `-test`.
- Manifest currently declares MainActivity, ProfileHubActivity, SettingsActivity and CloudDataActivity.
- Recent GitHub Actions runs show successful Android and server CI on the audited recent commits. CI proves the configured workflow passed; it does not prove device QA, signed release, cloud setup or feature completeness.
- No signed release configuration, full automated UI/unit test suite, accessibility audit or physical-device test evidence was found in this pass.

## Corrected documentation discrepancies
- Master checklist's old active-navigation claim is corrected to the source-observed Home/Create/Music/More shell.
- Master checklist's old version 0.8.0 / code 8 statement is corrected to current Gradle 0.9.0 / code 9, while retaining the debug `.test` distinction.
- Settings count claims are explicitly marked unverified against the active settings screen; count equality is not feature completeness.

## Remaining gates before starting real user-data work
1. Install the current Debug APK on the target Android phone and test every visible button, Back behavior, picker, draft save/edit/delete, playback lifecycle and persistence after force-stop/reboot.
2. Produce an actual clickable screen/button inventory and test matrix; do not count a label in a document as a working control.
3. Reconcile the 124 product features to actual screens and canonical settings routes, with stable IDs and statuses. Do not add duplicate controls.
4. Fix or explicitly defer media URI durability, video export/rendering, subtitle parsing/rendering and thumbnail preview/apply.
5. Provision the owner's Supabase free project, apply migrations in order and test signup/login, profile/settings sync, private upload/list and cross-account isolation with RLS.
6. Harden auth/session storage, error handling, upload retry/progress, and server-side privacy enforcement before any public use.
7. Only then begin broader real-data features, still private and owner-only until safety and release gates pass.

## Audit outcome
- Two source-level lifecycle/navigation corrections committed: Home/back state ordering and pausing local media on app background.
- Android/server CI: latest relevant runs reported success; see the Actions history for exact commit association.
- Physical phone QA: pending.
- Live Supabase E2E: pending.
- Full 124-feature/1,037-setting reconciliation: pending; not certified by the visible Settings screen.
- Public launch/release readiness: not ready.


## Follow-up source correction — 2026-12-24
- [x] Media picker now validates the selected MIME type against the active photo/audio/video flow before assigning the global selected URI.
- [x] Photo, audio and editor screens clear an incompatible stale in-memory selection before restoring their own saved draft media, preventing accidental cross-type attachments.
- Commit: `992209e9a83b7b61c5c97acdd7d93a7386dde57d`.
- [ ] Rebuild and run Android CI on this exact commit; no workflow run was returned for the commit at audit time.
- [ ] Verify picker behavior and saved URI access on a physical Android device, including force-stop/reboot and third-party document providers.


## Follow-up media/export implementation batch
- [x] Persisted MIME type, file size and saved timestamp for local video/photo/audio drafts; show file details in the unified Drafts view.
- [x] Release persisted document-provider read grants when deleting a single draft or clearing all local drafts.
- [x] Fixed the editor's source-video picker return path so it returns to the editor.
- [x] Added a native Android MediaExtractor/MediaMuxer MP4 trim-export path with save-location picker and background execution.
- [x] Added trim-range validation, temporary-file cleanup, encrypted-input rejection and source-sample to muxer-buffer flag mapping.
- [x] Clarified that export is a container-level trim, may begin at the previous video keyframe, and does not render crop, text/emoji overlays, effects or background-music mixing.
- [ ] The first exporter CI attempt failed Android lint because MediaExtractor sample flags were passed directly to MediaCodec.BufferInfo. Source correction maps supported flags and rejects encrypted input; a fresh CI pass on the corrected commit is still required.
- [ ] Validate exported MP4 playback, audio/video sync, codec compatibility, rotation, storage destination and cancellation on physical Android devices. Do not describe export as device-verified yet.
- [ ] Add instrumentation/unit coverage with generated sample media; current workflow has no unit test source files.
- Code commits: `c91784149b7b95e2914cc0c5d529fc7586ed4f24`, `3fd239ff7ce8497fd450786bc096ad887d0c2dd5`, `01c6ab908945ab03e03a79924aab8a83b8481b7a`, `99c43109232b16baed80fa99701ba7fb53c43b08`, `eb3f707522c54b036fe6094d190474870aa3e494`, `d77eb6d1b2adf76d3a709dc842503bb0da0188c2`, `d5d6ce611ea02884c95bd33aaf8ad84e541baf30`, `4e9f0933a6871bea27abf301a0cae42c0fa72ef2`.

