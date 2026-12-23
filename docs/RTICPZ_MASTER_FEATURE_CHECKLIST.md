# RTICPZ Master Feature Checklist

This is the project acceptance checklist. A feature is not considered complete because a screen or button exists; it must work end-to-end, be tested, and have the required backend, security rules, moderation and operational support.

## Offline Install Build — 2026-12-24 verified source audit

The current source audit is documented in `docs/RTICPZ_COMPLETE_APP_AUDIT_2026-12-24.md`. Main navigation is Home/Create/Music/More. Current Gradle version is 0.9.0 / versionCode 9 (debug package suffix `.test`). GitHub CI success is separate from device QA and live-cloud verification.

### Screen and local behavior audit
- [x] Home/Create/Music/More navigation exists; fake feed/results not shown.
- [x] Video, photo and audio file picker routes return to relevant local screen.
- [x] Selected media details and basic image/video/audio preview paths exist.
- [x] Video upload form persists metadata and one local video record.
- [x] Photo upload restores saved URI before picker controls; requires image, title and rights confirmation to save.
- [x] Audio draft requires file, title, artist/creator and rights confirmation.
- [x] Profile fields and profile image/cover URI use local profile preferences.
- [x] Watch history is local and clearable.
- [x] MainActivity and ProfileHubActivity have no unused private functions found in this source scan.
- [x] Music screen copy now reflects local audio tools rather than implying a catalogue.

### Newly found issues to fix / test before install sign-off
- [ ] Media URI permission persistence is best-effort; some document providers may not grant durable access. Reopen saved photo/video/audio/thumbnail/subtitle after force-stop and reboot.
- [x] Unified local Drafts list includes video/photo/audio draft types with edit/delete confirmation and per-type preview paths; provider URI durability still requires force-stop/reboot device testing.
- [ ] Video draft media selection and edit attachments need end-to-end restoration verification; ensure stale selectedUri cannot attach a different media type.
- [ ] Thumbnail/subtitle are stored as URI strings, but preview/apply is incomplete; show saved file details and validate SRT/VTT or image type.
- [ ] Video Editor stores trim/crop/overlay/music/speed choices as edit plan only. No actual transformation, sticker/text overlay, audio mixing, encoding or exported file.
- [ ] Editor chosen music URI is saved, but the editor does not yet play/mix that track in a rendered result.
- [ ] Video quality spinner is a UI preference only and does not select alternate streams; remove it or keep explicitly local-only.
- [ ] Captions currently show pasted text only; selected subtitle file is not parsed/rendered as timed captions.
- [ ] ProfileHub image picker stores URI but preview after process restart and provider permission need device QA; profile tabs are empty-state placeholders for online content.
- [ ] Creator Desk is local shortcuts only; no real creator stats. Keep that clear.
- [ ] Photo AI-label checkbox and visibility/comment/remix controls are local metadata only; no online moderation, visibility enforcement or AI detection.
- [ ] Policy screens are informational text, not reviewed legal/privacy documents. Before public launch, write jurisdiction-appropriate policies and make reporting/contact process real.
- [x] Source-level foreground pause and destroy cleanup safeguards added; physical-device lifecycle testing remains pending.
- [ ] Touch/accessibility and physical device QA still needed: button sizes, contrast, TalkBack labels, back navigation, scrolling, low-memory behavior, Android 13+ picker and Android 6+ compatibility.
- [ ] Branding resources: inspect/integrate finalized logo, launcher icon and splash; current header is text RTICPZ and theme is Material Light with dark content backgrounds/red accent, so visual consistency remains.
- [ ] No instrumentation/UI tests, unit tests, lint report or signed release configuration are present in this audit.
- [x] Current Gradle baseline is version 0.9.0 / versionCode 9; debug package suffix `.test`. Signed release configuration and device QA remain pending.

### Install readiness definition
Install-ready debug APK means successful clean build, APK artifact available, install/launch on physical Android phone, all local navigation and picker paths tested, draft save/reopen/delete tested, playback lifecycle tested, and no crash/ANR in basic smoke test. It is not a public production release and has no online publishing.

### Server/data phase remains separate
Do not label local preferences as online privacy or public posting. After install QA: secure auth/account recovery; server-enforced profile/privacy; storage and resumable media upload; real feed/search/subscriptions/comments/reactions; report/block/moderation/appeals; rights/age classification; creator analytics; ads/gifts/payments/payouts and owner admin controls. Never embed privileged server secrets in APK.


## Current build baseline
- [x] Android project builds a Debug APK in GitHub Actions.
- [x] Main navigation currently present in source: Home, Create, Music, More. Subs, Live and Podcasts are planned areas, not active bottom-navigation destinations in this inspected build.
- [x] Local device media picker and basic local preview (photo/video/audio).
- [ ] Signed Release APK and release-signing process.
- [ ] Final QA on supported Android devices.
- [ ] Approved RTICPZ logo asset integrated into launcher icon, splash and app header.

## Local settings added in development build (device-only)
- [ ] Notifications preference toggle.
- [ ] Video autoplay preference toggle.
- [ ] Data saver preference toggle.
- [ ] Sound effects preference toggle.
- [ ] Captions preference toggle.
- [ ] Remember playback position preference toggle.
- [ ] Wi-Fi-only upload preference toggle (preference only; upload service absent).
- [ ] Profile visibility preference toggle.
- [ ] Comment notification preference toggle.
- [ ] Creator update notification preference toggle.
- [ ] Hide sensitive media previews preference toggle.
- [ ] Reduce animations preference toggle.
- [ ] Reset local settings with confirmation.
- [ ] About RTICPZ information screen.

## Second batch: ten nested library, playback and account feature sections (placeholder screens only)
- [ ] Private Playlist Controls (requires server-enforced playlist visibility).
- [ ] Playlist Sorting (requires persistent playlist data).
- [ ] Shuffle Playback (requires playlist playback).
- [ ] Repeat Playback (requires playlist playback).
- [ ] Playback Quality (requires adaptive streaming and media variants).
- [ ] Subtitle Language (requires subtitle track support).
- [ ] Clear Watch History (requires implemented history storage and deletion controls).
- [ ] Search Suggestions (requires privacy-respecting search service).
- [ ] Account Session Review (requires secure account sessions).
- [ ] Download and Storage Manager (requires secure offline downloads and storage accounting).

## Additional feature sections added to the app menu (placeholder screens only)
- [ ] Watch History (requires actual playback tracking and privacy controls).
- [ ] Continue Watching (requires saved playback positions).
- [ ] Playlists (requires playlist creation and persistent storage).
- [ ] Categories (requires a server-backed content catalogue).
- [ ] Search History (requires local history controls and clear-history behavior).
- [ ] Recently Viewed Creators (requires profile-view tracking and privacy controls).
- [ ] Blocked Accounts (requires real account blocking and server enforcement).
- [ ] Quiet Mode (requires notification scheduling).
- [ ] Caption Appearance (requires caption rendering integration).
- [ ] Accessibility (requires implemented options and accessibility testing).

## Settings and account controls
- [ ] Account Settings (profile and account details).
- [ ] Privacy Settings (visibility, data controls and enforcement).
- [ ] Security & Login (secure authentication, sessions, OTP and two-step protection).
- [ ] Notification Controls (categories, preferences and push delivery).
- [ ] Language Settings (English default and working language selector).
- [ ] Data Saver (streaming and upload data controls).
- [ ] Playback Settings (autoplay, captions and playback position).
- [ ] Download Settings (offline quality, Wi-Fi rules, storage and delete controls).
- [ ] Comment Controls (who can comment, filters and moderation).
- [ ] Accessibility (screen reader, text scaling, contrast and reduced motion).
- [ ] Account Recovery & Deletion (verified recovery, export and permanent deletion workflow).

## App shell and accounts
- [ ] English is the first-launch default throughout every screen.
- [ ] Language selector in Settings.
- [ ] Sign-up, sign-in, sign-out, OTP/email verification and account recovery.
- [ ] User/creator profiles, profile editing, avatar and bio.
- [ ] Account deletion/export and privacy controls.
- [ ] Secure sessions, abuse throttling and account protection.

## Home, discovery and subscriptions
- [ ] Real server-backed feed with pagination and refresh.
- [ ] Search creators, posts, topics and audio.
- [ ] Subs tab and subscription management.
- [ ] Recommendations with teen-safe controls and transparent preferences.
- [ ] Share, save, report and block controls.

## Publishing and media
- [ ] Upload photos, short/long videos and audio.
- [ ] Resumable uploads, progress, retry, size/type limits and storage cleanup.
- [ ] Captions, thumbnails, visibility, drafts and playlists.
- [ ] Editor: trim, crop, music/sound, stickers, text, filters/effects and voice-over.
- [ ] Playback speed: slow, normal and fast.
- [ ] 4K support only where device, network, storage and service can reliably handle it.
- [ ] Copyright checks, rights declarations, takedown and appeal workflow.

## Community features
- [ ] Server-backed BOOM reaction (green visual/audio treatment; not a heart clone).
- [ ] BOOMER feature and rules.
- [ ] Comments, replies, moderation, reporting and creator controls.
- [ ] Notifications and subscription updates.
- [ ] Blocking, muting, spam controls and safe defaults.

## Music, audio and podcasts
- [ ] Audio Upload (local file selection/preview is partial; secure server upload and publishing are missing).
- [ ] Music Library (licensed/rights-cleared catalogue and playback).
- [ ] Sound Search (server-backed search across authorized audio).
- [ ] Music Playlists (persistent create, edit, sort and playback).
- [ ] Audio Details (title, creator/artist, description, language and category metadata).
- [ ] Audio Copyright & Rights (ownership/license declaration, reporting, takedown and appeal workflow).
- [ ] Podcast Upload (local audio selection is partial; server publishing is missing).
- [ ] Podcast Episodes (show details, episode title/number, description, release date and hosting).
- [ ] Podcast playback, subscriptions and episode organization.

## Live
- [ ] Live broadcast infrastructure, chat, reporting and moderation.
- [ ] Stream health, access controls and age-appropriate safeguards.
- [ ] Live gifts are disabled until legal, safety, payment and age requirements are reviewed.

## Creator Studio
- [ ] Server-backed views, watch time, retention and audience analytics.
- [ ] BOOM/BOOMER metrics and creator task eligibility.
- [ ] Creator help, policy status and appeals.
- [ ] Revenue dashboard only after verified ad and payment systems exist.

## Ads, business and payments
- [ ] Advertiser request and admin approval workflow.
- [ ] Geographic targeting with privacy safeguards.
- [ ] Ad placement, frequency caps, disclosures and content suitability controls.
- [ ] Creator revenue-share rules and transparent reporting.
- [ ] Payments/payouts are not active until legal, tax, payment-provider, fraud and age/guardian requirements are satisfied. No payout promises in demo UI.

## Admin, trust and safety
- [ ] Admin Control Room with role-based access and audit logs.
- [ ] Owner Control Room backend foundation migration 003 (schema drafted; must be applied and security-tested in Supabase).
- [ ] Verified owner account and manual owner-role grant (not configured yet).
- [ ] Admin MFA, trusted server-side decision functions and append-only audit writer (not implemented yet).
- [ ] Android Owner Control Room connected to authenticated backend queues (not implemented yet).
- [ ] Owner Control Room (setup preview added to Android app; secure owner-only access is not implemented yet).
- [ ] Owner sections: User Management, Creator Approval, Advertiser Approval, Ad Campaign Management, Content Reports, Copyright Complaints, Appeals, Fraud Detection, Monetization Approval, Admin Activity Logs (all require backend workflows and authorization).
- [ ] Moderation queue, user reports, appeals and repeat-abuse handling.
- [ ] Teen privacy defaults, age-appropriate recommendations and contact protections.
- [ ] Content labels, safety notices and human escalation for serious reports.
- [ ] Data minimization, retention/deletion rules and incident response.

## Named RTICPZ areas
- [ ] SoundBox
- [ ] Creator Lounge
- [ ] FanCircle
- [ ] QuickClips
- [ ] LiveZone
- [ ] Admin Control Room

## Permanent rule: every feature has its own nested settings
Every major feature must have a dedicated settings panel containing the controls relevant to that feature. The central Settings screen may link to the same controls, but must not create a second copy or separate conflicting values. These controls are requirements, not proof that they are already implemented. Mark each control WORKING, PARTIAL/DEMO, BACKEND/EXTERNAL REQUIRED, or MISSING after implementation and testing.

### Account and profile settings
- [ ] Profile: display name, bio, avatar, cover, profile visibility, profile URL, preview.
- [ ] Account: email/phone change with verification, language, account type, export data, deactivate/delete.
- [ ] Security: password/passkey, OTP/two-step verification, active sessions, sign out other devices, login alerts, recovery methods.
- [ ] Privacy: profile visibility, activity visibility, blocked/muted accounts, discoverability, data permissions.

### Home, search and discovery settings
- [ ] Home feed: content preferences, topic controls, hide/not-interested, autoplay, refresh/data usage.
- [ ] Recommendations: personalization on/off, topic exclusions, sensitive-content limits, reset recommendations.
- [ ] Search: safe-search level, search history save/clear, suggestions, blocked terms, language/region.
- [ ] Categories: preferred categories, excluded categories, sorting and content-language filters.

### Upload and publishing settings
- [ ] Upload: default visibility, audience/age setting, comments, remix/share permissions, upload quality (Auto, Low Quality 360p, Standard Quality 480p, High Quality 720p/1080p, Original Quality up to 4K when supported), Wi-Fi-only, schedule/time zone, AI-content label, copyright declaration. Quality selection is saved with the local draft; actual resolution encoding and delivery require server-side media processing.
- [ ] Thumbnail: choose frame, upload custom image, crop/preview, replace/remove.
- [ ] Captions: language, caption file, auto-caption preference when supported, review/edit, visibility.
- [ ] Drafts: save location, sort, rename, delete, resume editing, storage cleanup.
- [ ] Publishing: publish confirmation, schedule/edit/cancel schedule, notify audience, post visibility and post-publish actions.

### Video editor and media tools settings
- [ ] Music/SoundBox: authorized music search, selected track, start point, duration, background volume, original-audio mix, attribution/rights details.
- [ ] Stickers/emoji: search, recent/favorites, placement, size, timing, remove.
- [ ] Text/effects: font, size, color, alignment, placement, duration, animation, reset.
- [ ] Filters: intensity, apply-to-clip/all, compare, reset.
- [ ] Voice-over: microphone permission, input level, recording preview, retake, mix level, remove.
- [ ] Trim/crop: start/end points, aspect ratio, crop position, rotate, undo/reset.
- [ ] Speed: per-clip speed, preview, audio handling.
- [ ] Export: resolution, frame rate, format, file size estimate, save location; offer 4K only when supported.

### Video player and viewing settings
- [ ] Player: default quality, data-saving quality, playback speed, autoplay next, remember position, captions on/off, caption language/style, full-screen orientation.
- [ ] Viewing: watch history on/off, clear history, continue-watching controls, recently viewed privacy.
- [ ] Queue/playlists: create/edit/delete, visibility, reorder, shuffle, repeat, remove item, save for later.
- [ ] Downloads: download quality, Wi-Fi-only, storage location/limit, available space, expiry/rights info, delete downloads.
- [ ] Accessibility: screen-reader labels, text size, contrast, reduced motion, captions appearance and touch-target support.

### Community and interaction settings
- [ ] BOOM/BOOMER: reaction permissions, sound/vibration, animation, visibility, rate limits and abuse controls.
- [ ] Comments: who can comment, approval/filter mode, blocked words, links filter, pin, sort, reply permissions, report/delete controls.
- [ ] Share/save: who can share, remix or save, download permissions, privacy of saved items.
- [ ] Subs/audience: subscription privacy, update notifications, audience relationship controls, remove/block/report.
- [ ] Notifications: per-category toggles for comments, replies, BOOM/BOOMER, subscriptions, creator updates, security and system notices; sound, vibration, quiet hours, push permission.
- [ ] Reports/blocks: report categories, report status visibility, blocked/muted list, unblock/unmute, appeal/help path.

### Music, audio and podcast settings
- [ ] Audio upload: title/artist/description/language/category, artwork, visibility, comments, rights declaration, draft/publish controls.
- [ ] Music library: licensed catalogue filters, language/genre, favorites, playback quality and usage/attribution terms.
- [ ] Audio playback: speed, repeat, queue, background playback where supported, volume and history controls.
- [ ] Playlists: title/description/artwork, privacy, sort/reorder, add/remove, delete.
- [ ] Podcast/show: show title/artwork/description/category/language, episode numbering, release schedule, visibility, comments and subscription alerts.

### Creator Desk settings
- [ ] Analytics: date range, content filter, metric definitions, export where available, privacy-safe audience breakdowns.
- [ ] Audience: audience insights, comment defaults, community notifications and content preferences.
- [ ] Creator tasks: eligibility rules, progress display, deadlines, anti-fraud review and appeal information.
- [ ] Monetization: eligibility/status, policy notices, ad preferences, revenue reports and payout setup only after legal/payment/age checks.
- [ ] Creator profile/channel: layout, featured content, sections, links subject to safety review, visibility and preview.

### Live, ads and business settings
- [ ] Live: audience/access, moderator roles, chat permissions, delay, replay, report controls, stream quality and safety stop controls. Live remains disabled until moderation and safeguards are operational.
- [ ] Ads: ad preferences, disclosure, frequency controls, suitability categories and opt-out controls where applicable.
- [ ] Advertiser campaign: campaign dates, budget controls, approved creative, target area at coarse geographic level, audience suitability, frequency cap, review status and pause/cancel.
- [ ] Creator revenue share: eligibility, calculation explanation, reporting period, policy status; payments remain disabled until required legal, tax, payment, fraud and age/guardian checks.

### Owner/Admin Control Room settings
- [ ] Roles and permissions: least-privilege roles, owner-only actions, role assignment/revocation and MFA.
- [ ] Approval queues: filters, assignment, decision reasons, escalation, appeals and audit trail.
- [ ] Moderation: report categories, priority, evidence access, action templates, repeat-abuse controls and escalation.
- [ ] Ads/monetization: approval rules, campaign pause, eligibility review, fraud flags and audit logs.
- [ ] Security/audit: append-only logs, session expiry, access review, alerting, backup/retention and incident response.

### Central Settings behavior
- [ ] Each central Settings entry opens the same underlying feature-specific setting; no duplicate screens or conflicting values.
- [ ] Settings show their current value, save status, reset/default behavior and whether the control is device-only or server-enforced.
- [ ] Sensitive changes require confirmation and re-authentication where appropriate.
- [ ] Controls unavailable until backend/service integration are clearly marked as planned/disabled, never presented as working.

## Latest nested-settings implementation status (2026-12-22)
- [x] Android code now contains feature-specific local preference panels for 37 named feature groups, with 223 listed controls.
- [x] Existing central Settings and feature Settings route through the same settings-panel function; aliases reuse a shared group rather than creating duplicate controls.
- [ ] Compile and verify the updated Android build after this change.
- [ ] Test every settings panel on a physical Android device, including persistence and reset behavior.
- [ ] Connect account, privacy enforcement, security/session, notifications, upload, moderation, analytics, downloads, live, ads, payments and owner/admin controls to trusted backend services before calling them operational.
- Status: UI controls and local preference storage are implemented in code; they are not proof of server-side functionality. Items marked backend/service required remain inactive online controls.

## Remaining feature-settings coverage added (2026-12-22)
- [x] Added 25 further settings groups in Android code: Home Feed, Recommendations, Categories, Creator Discovery, Video Details, Video Queue, Audio Player, Music Library, Sound Search, Music Playlists, Audio Details, Audio Rights, Podcast Show, Podcast Player, Live Safety, Moderation Queue, Appeals, Copyright Complaints, Fraud Detection, Monetization Approval, Ad Review, Admin Roles, Help & Support, Storage & Cache, App Appearance.
- [x] Added 168 additional setting controls across these groups.
- [ ] Verify all settings groups compile and open correctly in Android.
- [ ] Test each control's actual effect, persistence and reset behavior on device.
- [ ] Implement backend-required controls only after authentication, privacy, moderation, age-safety and security design is ready.
- Note: settings panels currently store local preference values; many controls are preference labels and do not yet perform the underlying service action.

## Future-feature nested settings added (2026-12-22)
- [x] Added 34 future-feature settings groups to Android settings registry: Video Manager, Per-video Analytics, Channel Customization, Creator Tasks, Digital Gifts, Creator Promotions, Channel Membership, Brand Sponsorships, Revenue Share, Creator Eligibility, Community Posts, Video Chapters, End Screens & Cards, Clips & Highlights, Scheduled Content, Content Library, Creator Copyright Center, Creator Policy Center, Creator Support, Business Promotions, Local Business Directory, Gift & Reward Safety, Creator Revenue Reports, Audience Insights, Content Scheduling Calendar, Creator Safety Center, Notification Digest, Data & Privacy Center, Connected Apps, Family & Guardian Safety, Creator Verification, Content Translation, Media Quality & Export, Offline & Network.
- [x] Added 200 future-feature settings controls in code.
- [ ] Reconcile all repeated labels/groups and create one canonical settings registry; avoid duplicate group keys in Kotlin map (later duplicate keys override earlier ones).
- [ ] Compile and verify Android build; the settings registry currently needs a duplicate-key and Kotlin syntax audit before APK acceptance.
- [ ] Test actual control behavior. Most entries are local preference labels only, not implementations of gifts, revenue, membership, analytics, scheduling, connected apps or business services.
- [ ] Keep gifts, purchases, payouts, live chat, and other sensitive features disabled until age/guardian, legal, payment, privacy and moderation safeguards are operational.

## Settings completeness audit and duplicate consolidation (2026-12-22)
- [x] Audited the Android nested-settings registry against its own group names.
- [x] Found 7 repeated group keys: Copyright Complaints, Appeals, Fraud Detection, Monetization Approval, Recently Viewed Creators, Drafts and Search.
- [x] Consolidated repeated group keys into one canonical entry per group and merged their distinct control labels; no new feature groups were added in this pass.
- [x] Retained shared settings routing for feature screens and aliases so the same preference panel is reused.
- [ ] Audit every visible feature entry against the canonical registry; several feature screens may still route to a generic fallback panel rather than a dedicated complete settings group.
- [ ] Compile Android code and verify no Kotlin errors.
- [ ] Test all 122 unique settings groups, each control's behavior, persistence and reset on an Android device.
- [ ] Connect server-required settings to authenticated backend enforcement; local checkbox storage alone does not implement the underlying feature.
- Audit result: 122 unique groups and 764 unique listed control labels after merging duplicate group entries. This is a code inventory count, not a claim that all controls are functional or that every feature is complete.

## Duplicate and completeness verification (2026-12-22)
- [x] Verified the current Android settings registry has 122 group entries and 122 unique group names; no duplicate group keys remain.
- [x] Verified no repeated control labels occur inside the same feature group.
- [ ] 37 control labels are reused across different groups (727 distinct labels across 764 entries); these are context-specific repeats, not necessarily duplicate features. Review semantics before consolidating.
- [x] Added alias routing for the eight previously uncovered feature screen labels (Private Playlist Controls, Playlist Sorting, Shuffle Playback, Repeat Playback, Playback Quality, Subtitle Language, Clear Watch History, Search Suggestions) to their existing canonical settings groups.
- [ ] Audit every visible feature action and all future-feature ideas from the master requirements against the settings registry; this source-code pass cannot certify all feature functionality.
- [ ] Compile and run APK, then test all 122 panels and settings behavior on device.
- [ ] Backend-required functions remain unimplemented until authenticated services and safeguards are available.
- Result: no duplicate settings-group keys; no within-group duplicate controls found; 8 previously unmapped aliases now route to existing settings groups. Cross-group repeated labels remain and should only be merged if their meaning is identical.

## YouTube-style feature/settings comparison audit (2026-12-22)
- [x] Compared existing RTICPZ settings categories against official creator-platform workflows: channel dashboard/content, per-video details, analytics, community/comments, subtitles, copyright, monetization, channel customization and audio library.
- [x] Extended 18 existing RTICPZ settings groups with 153 additional setting controls; no new feature groups added.
- [x] Rechecked Kotlin settings registry after update: 122 group keys, 122 unique names, 0 duplicate group keys, 0 repeated labels within a group.
- [x] Rechecked all controls: 917 listed entries and 875 unique labels; 37 labels recur across different groups as context-specific options, not duplicated group keys.
- [ ] Compile/build and device-test all settings after this update.
- [ ] Compare every visible app feature and its actual UI against the complete feature specification; this pass covers the core creator/video-platform workflow, not every possible platform capability.
- [ ] Implement backend-dependent settings and services: upload/publishing, server comments/moderation, analytics, copyright checks/claims, revenue, permissions, ad campaigns, live moderation and account security.
- Status: the 153 additions are preference labels in local settings panels. They do not by themselves implement the underlying feature behavior. Do not call all features complete until build, device QA and backend verification pass.

## Branding and age-appropriate media audience settings (2026-12-22)
- [x] Confirmed logo asset is not currently present in the inspected app resource directory; do not fabricate or replace the approved RTICPZ logo. Add the approved logo asset to Android launcher/app icon resources after the next APK review step, using the user's agreed sequence.
- [x] Updated video upload audience fields to distinguish content classification (general / made for children / not made for children), recommended viewer age group, and minimum age restriction.
- [x] Added corresponding photo-audience, age-restriction, child-safety review, and child-account recommendation settings to the existing Upload settings group; no new feature group created.
- [ ] Add photo/image upload UI; no photo-upload flow was found in MainActivity during this inspection.
- [ ] Implement actual feed routing and age-gated playback/recommendations on the trusted backend; local selections are not enforcement.
- [ ] Add age-appropriate account setup and reliable age-assurance/guardian flows before any restricted-content access.
- [ ] Add approved logo asset to launcher icon, app icon adaptive foreground/background and in-app brand entry; run a fresh APK build and verify on device.
- Note: "Made for children" is a creator content classification, not a direct audience-targeting feature. Age restriction and age suitability are separate. Do not infer a viewer's age or expose children's identities. Restricted content must not be recommended to child accounts; actual enforcement must be server-side.

## Required acceptance rule
Before any build is called FINAL, test every checklist item and mark it:
- WORKING: end-to-end tested.
- PARTIAL/DEMO: visible or locally simulated only.
- BACKEND/EXTERNAL REQUIRED: needs server, licensed service, payment provider or operational setup.
- MISSING: not implemented.

A successful GitHub Debug build alone is not a final product acceptance test.


## Movie library and authorized offline downloads (2026-12-22)
- [x] Added Movies to the existing video upload category list; this reuses the existing Video Upload flow and does not create a duplicate upload system.
- [x] Added a Movie Library entry in More as a clearly marked planned/server-required feature.
- [x] Added an upload notice explaining that only creator-owned or properly authorized films/videos may be distributed.
- [ ] Implement Movie Library catalogue with title, synopsis, poster/thumbnail, language, genre, release year, duration, creator/rightsholder and availability metadata.
- [ ] Implement movie search, filters, detail page, playback resume, subtitles/audio tracks and age-appropriate classification.
- [ ] Implement rights verification before publishing, documented license/permission evidence, territory and time-window restrictions, complaint/takedown, counter-notice/appeal and repeat-infringer handling.
- [ ] Implement authorized offline download only when the rightsholder permits it; enforce expiry, territory, device limits, encrypted storage, playback restrictions and delete controls. Do not provide unrestricted downloads of copyrighted movies.
- [ ] Implement server-side media ingest, resumable upload, virus/file validation, transcoding/quality variants, storage quotas, CDN/streaming, bandwidth controls and monitoring.
- [ ] Add movie-specific settings by reusing canonical Upload, Playback, Download, Copyright and Safety settings groups; do not create duplicate settings groups.
- [ ] Add automated tests and device QA for selecting a long movie file, saving metadata/draft, upload retry, playback, authorized download and deletion.
- Status: Android menu/category labels added only. Movie catalogue, publishing, streaming and offline downloads are NOT implemented; backend, rights clearance and testing are required.


## Unified APK implementation batch — 2026-12-22
- [x] Add a single All Feature Settings index that opens the existing canonical settings panels; it reuses existing groups rather than cloning settings controls.
- [x] Add a dedicated Photo Upload draft screen with local image selection, title, description, category, visibility, rights confirmation and AI-content disclosure.
- [x] Add Photo Upload nested settings to the existing settings registry.
- [x] Add Movie Library nested settings requirements to the existing settings registry; the Movie Library itself remains a server-required catalogue, not a working online library.
- [ ] Complete local photo draft persistence/reopen/delete and verify image URI permissions on Android devices.
- [ ] Implement a rights-cleared movie catalogue, licensed streaming and restricted offline downloads. Never enable unrestricted downloading of copyrighted movies.
- [ ] Connect secure authentication, backend data, storage, media processing, feed, search, subscriptions, comments, reports, blocks and notifications end-to-end.
- [ ] Apply and security-test Supabase migrations, storage policies, row-level security, server roles and owner-only controls.
- [ ] Complete moderation, copyright takedown/appeal, age-appropriate feed and privacy safeguards before opening public uploads or live features.
- [ ] Integrate the approved existing RTICPZ logo asset into app icon, splash and header; do not create a replacement logo.
- [ ] Run clean Android build, automated tests, static checks and physical-device QA; verify release signing and produce a release APK only after all release gates pass.
- Status: the new screens/index are code changes only. Online services, secure backend enforcement, movie streaming/downloads, approved logo integration and final QA remain incomplete. Debug build success alone is not a release-ready app.


## Completion pass — 2026-12-22
- [x] Added in-app draft information pages for Privacy Policy, Terms & Conditions, Copyright Policy, Community Guidelines and Safety Center. These are draft summaries, not final legal documents.
- [x] Added a direct All Feature Settings index entry in More.
- [x] Hardened Android manifest defaults: disable Android backup for app data and disallow cleartext HTTP traffic.
- [x] Removed the separate QuickClips navigation destination to keep the product video-platform focused and avoid a second short-video destination; short videos remain part of the normal video upload/feed model.
- [x] Added migration 004 for movie catalogue metadata, media rights review records, offline-download entitlements and a private Supabase media bucket with per-owner object policies.
- [ ] Migration 004 is a reviewed code draft only; inspect it in the actual Supabase project, test SQL in a non-production environment, then apply migrations 001–004 in order. GitHub commit does not deploy database changes.
- [ ] Implement trusted server endpoints for media upload finalization, transcoding, feed visibility, movie publication approval, signed streaming and download links, entitlement expiry/revocation, rights territory and licence-window checks.
- [ ] Implement secure sign-in, verified account recovery, age/guardian eligibility, moderation and appeal workflows before public UGC access.
- [ ] Add end-to-end client integration for auth, posts, subscriptions, comments, BOOM/BOOMER, notifications, reports, profile, search, movie catalogue and storage; current Android screens remain partly local/demo.
- [ ] Add privacy notice, final terms, community/copyright policies, retention schedule, support contacts and required legal review for India and launch territories.
- [ ] Add approved RTICPZ logo asset to launcher icon, splash and app header after locating the already-approved source asset; no replacement logo generated.
- [ ] Add automated unit/instrumentation tests, database RLS tests, storage-policy tests, abuse tests, low-network tests, accessibility review and physical Android device QA.
- [ ] Configure a protected release signing key outside GitHub source, produce signed release APK/AAB, verify checksum, install/upgrade path and crash-free operation.
- Status: code changes have been committed; latest build must complete successfully and pass device/security/backend QA. The app is not yet production-ready. Live, direct messaging, gifts, purchases, ads and creator payouts remain disabled until safety, legal and payment gates are met.


## Additional completion pass — 2026-12-22
- [x] Added Supabase migration 005 draft for user blocks, server-created notifications, private playlists, playlist items, watch history/resume position and server-managed age/guardian safety status.
- [x] Added RLS policies so blocks, notifications, playlists and watch history are scoped to the signed-in owner; no client write policy is provided for notifications or age/guardian review status.
- [x] Tightened post/comment/reaction visibility to account for block relationships and public/private creator settings.
- [ ] Migration 005 is committed but NOT deployed. Test migrations 001–005 in a separate Supabase test project, run RLS tests with multiple accounts, and review query performance before production use.
- [ ] Add client screens and end-to-end flows for block/unblock, playlist create/edit/delete, watch-history clear/resume and notification read state; current screens are not yet connected to these new tables.
- [ ] Add trusted server-side notification creation, abuse/rate limits, reporting queue, moderation decisions and appeals; do not let clients create arbitrary notifications or grant themselves age/guardian approval.
- [ ] Complete authentication, account verification/recovery, profile and post sync, creator subscriptions, comments, BOOM/BOOMER, search, media uploads, feed and secure signed playback.
- [ ] Implement rights-verified movie catalogue, licensed streaming and restricted offline downloads using trusted server endpoints.
- [ ] Complete final logo integration, release signing, build verification, device testing, accessibility and privacy/security review.
- Status: version 0.7.0 is a development version only. Database migrations are source files, not a live backend deployment. Do not treat the app as production-ready until all unchecked gates are passed.


## Local APK settings completion phase — 2026-12-22
- [x] Confirmed 124 canonical settings groups exist and all 124 are listed in All Feature Settings; no missing or unknown index entries in this audit.
- [x] Reworked the settings renderer so controls are no longer all generic checkboxes: quality/resolution, frame rate, speed, aspect ratio, language, visibility, audience, category, date range, sorting, theme, format, frequency, retention, duration, time zone, age classification and related values use selectable dropdowns.
- [x] Added local sliders for volume controls and local text fields for editable blocked words, interests, descriptions, tags and similar preferences.
- [x] Changed default state from “first item in every group ON” to safer defaults; sensitive safety/copyright/privacy defaults start enabled while ordinary options start off unless the user previously selected them.
- [x] Server/service/provider/editor-required settings are shown as reserved and unavailable, not as misleading working switches. No server integration is part of this phase.
- [ ] Review each of the 124 groups manually for domain-specific choices and action controls; generic fallbacks still need targeted refinement.
- [ ] Add local settings export/import, per-group search, reset confirmation that reports actual affected settings, and full preference persistence tests.
- [ ] Verify all 124 groups on Android devices, accessibility, screen sizes, and clean build; fix any Kotlin compile/runtime errors found by CI.
- [ ] Keep online backend integration, database deployment and server work deferred until the APK feature/settings UI is completed as requested.
- Status: local settings UI code committed as development version 0.8.0. This does not mean all app features are implemented; it improves the feature settings controls only.


## Product-owner settings decisions — 2026-12-22
- [x] Created docs/RTICPZ_SETTINGS_DESIGN_STANDARD.md as the product-wide standard for choosing setting control types, defaults, privacy/safety behavior, feature-specific settings, navigation, persistence and release gates.
- [x] Defined that settings must use explicit metadata (stable key, type, default, allowed values, scope, dependency, validation and reset); do not infer controls from label text in the final registry.
- [x] Defined which controls should be switches, single/multi-choice lists, sliders, validated text/numeric fields, time pickers, actions or read-only locked statuses.
- [x] Set product defaults: private-by-default, no silent public publishing, no automatic ON for first list item, data-conscious playback, no local switch that grants server/admin/age/payment privileges.
- [x] Set feature-specific rules for account/privacy/security, upload/editor/publishing/movie library, player/audio/playlists/history/search, comments/reactions, creator tools and owner/admin tools.
- [ ] Convert all existing 124 groups and every control into the typed registry; current label-heuristic renderer is transitional and not the final architecture.
- [ ] Replace SharedPreferences with a robust local settings store (prefer Android Jetpack DataStore for key-value preferences) and add migration/persistence/reset tests.
- [ ] Add settings search, descriptions, current-value summaries, reliable text-field save behavior, reset group/all confirmation and accessibility review.
- [ ] Audit all screens and buttons against the same product standard; remove placeholder/demo behavior where it could be mistaken for a working feature.
- [ ] Complete clean CI build, automated tests, accessibility checks and physical-device QA before calling APK settings complete.
- Status: product decisions and design standard are documented. The current APK still requires the typed-registry conversion and verification; no server work is being performed in this APK-first phase.


## Settings batch 01 (first 50 controls) — 2026-12-22
- [x] Audited placement of the first 50 controls across Account Settings, Privacy Settings, Security & Login, Notification Controls, Language Settings, Data Saver, Playback Settings and Download Settings.
- [x] Kept controls in their existing canonical feature groups; no duplicate settings group was created.
- [x] Set English as the first/default language choice in the language preference selector.
- [x] Fixed per-feature reset to clear boolean, text, dropdown and slider values.
- [x] Added a dedicated reset-language action that restores this group's defaults.
- [ ] Run and inspect the Debug APK GitHub Actions result for the batch commit.
- [ ] Test all 50 controls on a physical Android device, including process-restart persistence, reset behavior and accessibility.
- [ ] Keep server-required items locked until their backend services are implemented and tested.
- Audit detail: `docs/RTICPZ_SETTINGS_BATCH_01_AUDIT.md`.
- Code commit: `cfe5841d211ad12ebf3dda6c9e2e7f6613d33945`.


## Settings batch 02 (controls 51–100) — 2026-12-22
- [x] Reused existing canonical groups: Comment Controls (17), Accessibility (6), Account Recovery & Deletion (5), and Upload first 22 (22); total 50 controls, no duplicate groups.
- [x] Reviewed local control types and server-locked items in the existing shared settings renderer.
- [x] Kept default audience and audience suitability at “Not set — review before publishing” until the creator makes an explicit choice.
- [x] Enabled local reminders/holding preferences for AI-content disclosure, copyright declarations, audience suitability, suspicious comments and comment links where applicable.
- [x] Kept location disclosure opt-in; precise location is not enabled by default.
- [ ] Physical-device QA for all 50 controls, persistence, reset, screen reader, contrast and touch target behavior.
- [ ] Backend implementation and server-side enforcement for comment moderation, account recovery/export/deletion, publishing, rights, age/audience and privacy controls.
- Status: local preferences only; backend-required controls remain inactive. No physical-device QA is claimed.
- Audit detail: `docs/RTICPZ_SETTINGS_BATCH_02_AUDIT.md`.
- Source correction commit: 2c7dc4b06d048b973725079ff60ba200fb69d3b9.


## Settings batch 03 (controls 101–150) — 2026-12-22
- [x] Reused existing canonical groups: End Screens & Cards (15), Clips & Highlights (7), Scheduled Content (6), Content Library (7), Creator Copyright Center (6), Creator Policy Center (6), and first 3 Creator Support controls (3); total 50.
- [x] Added a dedicated media-type choice list to Content Library filtering.
- [x] Added safer local defaults for link restrictions, attribution, pre-publish review and confirmation controls.
- [x] Marked server-dependent claim/status/scheduling/clip-removal/support actions as backend-required and locked.
- [ ] Physical-device QA for all 50 controls, accessibility, persistence and reset behavior.
- [ ] Implement secure backend services for rights claims/appeals, scheduling, clip requests, policy review and support tickets.
- Status: source-level changes and audit documentation committed; local preferences are not server enforcement. Debug APK build and device QA remain separate acceptance gates.
- Audit detail: `docs/RTICPZ_SETTINGS_BATCH_03_AUDIT.md`.
- Source commit: a3aef4311c1a88850a1f43e24bbabbcd9145c061.


## Settings batch 04 (controls 151–200) — 2026-12-22
- [x] Reused existing canonical groups: final 2 Video Player controls, Watch History (11), Playlists (7), Search (10), BOOM & BOOMER (5), Share & Save (5), Subs & Audience (4), Reports & Blocks (1), and first 5 Creator Desk controls; total 50.
- [x] Added local selectors for reaction sound, reaction animation and playlist privacy.
- [x] Added editable local text fields for selected-term/topic hiding.
- [x] Set safer confirmation defaults for removal, history clearing, external sharing and saved-item clearing.
- [ ] Physical-device QA for persistence, reset, accessibility and real user flows.
- [ ] Implement and verify underlying search, history, playlist, reactions, reporting/blocking and analytics behavior; local preferences alone do not implement those services.
- Status: source-level settings refinements committed; Debug APK build and device QA remain separate acceptance gates.
- Audit detail: `docs/RTICPZ_SETTINGS_BATCH_04_AUDIT.md`.
- Source commit: 1907b62802c628feb9ecd560c782ca8e9a6b0699.


## Media and local draft reliability batch — 2026-12-24
- [x] Persist video/photo/audio MIME type, file size and save timestamp with the corresponding local draft metadata.
- [x] Show saved media filename, MIME type and size in the unified Local Drafts screen.
- [x] Reject a selected file when its MIME type does not match the active video/photo/audio picker flow.
- [x] Clear an incompatible stale in-memory media selection before restoring the draft belonging to another media type.
- [x] Release persisted Storage Access Framework read grants when deleting an individual draft.
- [x] Release persisted media URI grants when clearing all local drafts from Settings.
- [x] Add direct navigation from Audio Upload to the unified Local Drafts screen.
- [ ] Run Android CI on the latest commits and resolve any build/test failures.
- [ ] Verify picker MIME behavior, persisted URI access, deletion and restore after force-stop/reboot on a physical Android device.
- [ ] Implement actual non-destructive video editing/render/export; current Editor still saves an edit plan only.
- Code commits: `c91784149b7b95e2914cc0c5d529fc7586ed4f24`, `3fd239ff7ce8497fd450786bc096ad887d0c2dd5`, `01c6ab908945ab03e03a79924aab8a83b8481b7a`.

## Video Editor and draft reliability batch — 2026-12-24
- [x] Local video/photo/audio drafts persist media MIME type, file size and saved timestamp and expose file details in Drafts.
- [x] Release document-provider URI read permissions when deleting an individual draft or clearing all drafts.
- [x] Correct editor source picker navigation to return to the editor.
- [x] Add native Android MP4 trim-export path using MediaExtractor/MediaMuxer, destination picker and background worker thread.
- [x] Validate trim input, clean temporary exports, reject encrypted media and map sample flags to muxer flags.
- [ ] Android CI on the corrected exporter commit must pass; the first exporter attempt failed lint on incorrect sample-flag constants and was corrected in source.
- [ ] Test export playback, audio/video sync, keyframe lead-in, rotations, codec/device compatibility, destination handling and cancellation on physical devices.
- [ ] Crop, text/emoji overlays, visual effects and background music mixing still require real rendering/transcoding and are not implemented by the trim exporter.
- [ ] Add media fixture and instrumentation tests; current Android workflow reports no unit-test source files.
- Audit details: `docs/RTICPZ_COMPLETE_APP_AUDIT_2026-12-24.md`.

## Complete source audit — 2026-12-24
- [x] Audited active Android entry points, settings screen, profile screen, cloud test screen, manifest and Gradle configuration.
- [x] Updated cloud setup/status documentation to enumerate migrations 001–008 and distinguish CI-fixture tests from live Supabase deployment.
- [x] Corrected Home/back state ordering in `MainActivity.showHome()`; `clearContent()` previously reset the Home flag immediately after it was set.
- [x] Corrected the documented active bottom-navigation list to match source: Home, Create, Music, More.
- [x] Corrected the documented current version to 0.9.0 / versionCode 9.
- [ ] Physical-device button-by-button QA, process restart/reboot tests and accessibility sweep.
- [ ] Full feature-ID-to-screen/settings crosswalk; the 124/1,037 source-count claim is not evidence that all settings are exposed in the active SettingsActivity.
- [ ] Live Supabase project setup, migration/RLS tests and private E2E data verification.
- Audit report: `docs/RTICPZ_COMPLETE_APP_AUDIT_2026-12-24.md`.
