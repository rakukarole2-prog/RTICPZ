# RTICPZ Master Feature Checklist

This is the project acceptance checklist. A feature is not considered complete because a screen or button exists; it must work end-to-end, be tested, and have the required backend, security rules, moderation and operational support.

## Current build baseline
- [x] Android project builds a Debug APK in GitHub Actions.
- [x] Main navigation: Home, Subs, Music, Live, Podcasts, More.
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

## Required acceptance rule
Before any build is called FINAL, test every checklist item and mark it:
- WORKING: end-to-end tested.
- PARTIAL/DEMO: visible or locally simulated only.
- BACKEND/EXTERNAL REQUIRED: needs server, licensed service, payment provider or operational setup.
- MISSING: not implemented.

A successful GitHub Debug build alone is not a final product acceptance test.
