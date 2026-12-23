# RTICPZ Feature-to-Settings Integration Map
Updated: 2026-12-24
Purpose: map the RTICPZ product feature plan to the existing canonical settings registry without creating duplicate screens or controls.

## Important count reconciliation
- The product target discussed with the owner is 124 major features.
- A fresh source inspection of MainActivity.kt finds 124 declared settings-group keys, with no duplicate group keys. A syntax-aware count must include the final Admin Control Room group; the captured groups contain 1,031 entries plus its 6 controls, for 1,037 setting entries in the current registry.
- This verifies 124 settings groups in code, but does not by itself prove that the separate 124 product-feature IDs have been matched one-by-one. The authoritative numbered feature register still needs to be reconciled by stable feature ID.
- The old 391-control count is an earlier partial checkpoint and is not the current complete settings inventory.
- Repeated labels across different groups may be valid contextual controls; do not delete them automatically. Duplicate group keys and repeated labels within one group must be eliminated.

## One canonical settings rule
Each major feature owns one canonical settings group (or explicitly reuses a shared canonical group). The feature screen and central Settings index must route to the same stored values. Never create a second copy of a setting just because the same feature is reachable from another screen.

## Feature-to-settings crosswalk

| Product area / feature family | Feature screens and functions | Canonical settings group(s) to reuse |
|---|---|---|
| App shell & navigation | Home, Subs, Music, Live, Podcasts, More, app appearance | App Appearance, Language Settings, Accessibility, Help & Support |
| Account & profile | Sign up/in/out, profile, creator profile, account recovery, sessions | Account Settings, Profile, Security & Login, Account Recovery & Deletion, Data & Privacy Center, Connected Apps |
| Home & discovery | Home feed, recommendations, categories, creator discovery, search, search history | Home Feed, Recommendations, Categories, Creator Discovery, Search, Search History |
| Video publishing | Video upload, drafts, scheduled content, visibility, audience, AI label, thumbnails, captions | Upload, Video Manager, Video Details, Drafts, Scheduled Content, Thumbnail, Captions, Media Quality & Export |
| Video editor | Trim/crop, music, stickers, text/effects, filters, voice-over, export | Video Editor, Music/SoundBox, Stickers/Emoji, Text/Effects, Filters, Voice-over, Trim/Crop, Speed, Export |
| Video viewing | Video feed/player, queue, continue watching, watch history, playback speed/quality, subtitles | Playback Settings, Video Queue, Video Player, Watch History, Continue Watching, Playback Quality, Subtitle Language, Caption Appearance |
| Channel & library | Channel customization, content library, playlists, saved posts, categories | Channel Customization, Content Library, Playlists, Private Playlist Controls, Playlist Sorting, Storage & Cache |
| Community | BOOM, BOOMER, comments, replies, share/save, subscriptions, blocks, reports | BOOM/BOOMER, Comments, Comment Controls, Subs/Audience, Notifications, Blocked Accounts, Reports/Blocks, Moderation Queue |
| Music & audio | Audio upload, SoundBox, music catalogue/search, audio details/rights, playlists | Audio Upload, Music Library, Sound Search, Audio Player, Audio Details, Audio Rights, Music Playlists |
| Podcasts | Podcast show, episodes, podcast upload and playback | Podcast Show, Podcast Episodes, Podcast Upload, Podcast Player |
| Creator Desk | Dashboard, per-video analytics, audience insights, creator tasks, creator verification/support, creator safety | Creator Desk, Per-video Analytics, Audience Insights, Creator Tasks, Creator Eligibility, Creator Verification, Creator Support, Creator Safety Center |
| Creator growth & revenue | Promotions, gifts, membership, sponsorships, revenue share/reports | Creator Promotions, Digital Gifts, Channel Membership, Brand Sponsorships, Revenue Share, Creator Revenue Reports, Gift & Reward Safety |
| Live | Live setup, stream health, chat/moderation, replay, access controls | Live, Live Safety |
| Ads & business | Advertiser requests, campaigns, business promotions, local directory, ad review | Ads, Ad Review, Business Promotions, Local Business Directory |
| Trust, copyright & admin | Copyright center/complaints, policy, appeals, fraud, moderation, admin roles, owner control room | Creator Copyright Center, Copyright Complaints, Creator Policy Center, Appeals, Fraud Detection, Admin Roles, Moderation Queue, Owner Control Room |
| Safety & privacy | Age/guardian, teen privacy, data export/delete, family safety, content labels | Family & Guardian Safety, Data & Privacy Center, Account Recovery & Deletion, Creator Safety Center |
| Network & offline | Downloads, offline access, data saver, storage, cache, network preferences | Download Settings, Offline & Network, Data Saver, Storage & Cache |

Note: names above are canonical labels or feature families already recorded in the project requirements. Where an exact label differs in the Kotlin registry, map by stable key rather than creating a new group.

## Gaps to close before calling the 124 features matched
1. Produce the authoritative numbered 1–124 feature register with a stable feature ID, feature name, screen/entry point, canonical settings key, and implementation status. The current checklist is comprehensive but is not a numbered 124-row register.
2. Reconcile the 124 major feature IDs against the 124 declared settings groups; some features may intentionally share a group, and count equality alone does not prove one-to-one mapping. Some features should intentionally share a settings group; do not add two groups merely to make the counts equal. Any feature without a clear settings owner must be assigned one.
3. Audit the actual Kotlin registry for duplicate keys, missing keys, generic fallback routes, and orphaned settings groups. The source audit records 124 declared unique groups and 1,037 setting entries; build/device verification is still pending.
4. For every setting, record control type, default, allowed values, validation, scope (device/draft/account/server), dependency, persistence, reset behavior, and test result.
5. Distinguish UI/local preference from real feature behavior. A local switch cannot enforce privacy, account security, age restrictions, moderation, copyright, ad delivery, analytics, or owner permissions.
6. Complete upload reliability: resumable upload, progress, retry, failed-upload recovery, file validation, processing/transcoding status, thumbnail generation, and publish confirmation.
7. Complete creator analytics with truthful server metrics: views, watch time, retention, traffic sources, audience, per-video performance, and export; never show fabricated demo data.
8. Complete community operations: comment filters, spam/rate limits, report queue, block/mute enforcement, appeals, and moderation audit history.
9. Complete copyright operations: ownership/license evidence, matching/claims where lawful, takedown, counter-notice/appeal, repeat-infringer handling, and rights-aware music/movie use.
10. Complete platform operations: secure authentication/recovery, role-based owner/admin access, MFA, audit logs, backups, incident response, monitoring, privacy/deletion, and accessibility.
11. Keep live chat, gifts, memberships, purchases, ads and creator payouts locked until age/guardian safeguards, moderation, legal/tax/payment-provider requirements, fraud controls and operational review are implemented.
12. Complete final release checks: clean CI build, automated tests, database/RLS/storage tests, low-network tests, accessibility, physical-device QA, signed release build and install/upgrade test.

## Suggested additional features (only add after checking the 124 register)
These are candidates to consider if they are not already covered by an existing feature ID. Reuse existing settings groups where possible:
- Upload processing center: upload queue, progress, retry, failed uploads and processing status.
- Thumbnail experiment tool: compare thumbnail/title variants using privacy-safe, statistically meaningful results.
- Creator content bulk manager: bulk visibility changes, playlist assignment, archive/delete with confirmation.
- Analytics traffic-source report: search, recommendations, subscriptions, external shares and notifications.
- Channel home layout preview: arrange featured video, playlists and channel sections.
- Caption/transcript quality review and multi-language subtitle management.
- Scheduled premiere/event page with reminders and moderation controls.
Do not add these as duplicate feature groups if the 124 register already contains them or an equivalent feature.

## Acceptance status
- Mapping document created: yes.
- 124 numbered feature rows matched one-by-one: not yet verified; authoritative numbered list is required.
- Settings registry source audit: 124 declared groups / 1,037 setting entries; duplicate group keys not found. Exact 124 product-feature ID crosswalk remains unverified.
- Settings compile/device behavior: pending.
- Online/backend functions: pending and intentionally separate from the APK-first local UI phase.
- Release APK: do not produce until the feature/settings map, build, tests and release gates pass.


## UI routing corrections applied (2026-12-22)
- [x] Profile screen now opens the dedicated "My profile" settings group rather than sending the user to the general Settings landing page.
- [x] The "My profile" group now contains profile identity, username/profile URL, bio, profile photo/cover, visibility, creator badge, discovery, links and public preview controls.
- [x] "Account Settings" now contains account-level actions and verified-contact/account lifecycle items; profile presentation controls were removed from this group.
- [x] Removed the separate global quick-toggle block from the central Settings landing page. It had stored parallel values outside the canonical feature panels.
- [x] Removed generic fallback settings. An unconfigured feature now reports that its dedicated settings panel is not configured instead of showing unrelated placeholder toggles.
- [x] Source correction: ProfileHubActivity and MainActivity both use the `rticpz_profile` SharedPreferences namespace, so the earlier note claiming a separate namespace was stale and is removed. They share the namespace, but full field-by-field parity, image URI persistence, and process-restart behavior still require device testing.
- [ ] Audit every feature screen's settings shortcut and connect it to the matching canonical group, including small settings embedded in feature screens.
- [ ] Replace label-based control inference with explicit setting metadata (control type, default, validation, scope, dependency and reset behavior).
- [ ] Run build and device tests; local preference toggles are not proof of server-side enforcement.
