# RTICPZ Master Gap Register & Original Server Build Plan

**Purpose:** This is the single source of truth for unfinished RTICPZ work. Existing features must be audited before adding anything. Do not create duplicate screens, settings, or controls. A setting is complete only when it changes real app behavior and, for online features, the server validates and enforces it.

**Current verified state:** The Android project is a local-first draft/preview build. File selection, local previews, local draft records and some device preferences work. It does not yet provide a production account, cloud upload, public feed or server-enforced privacy. Some preferences are stored but their app-wide effect is not implemented (language/theme/accessibility/data saver/online playback quality/push notification choices). The Video Editor currently saves an edit plan but does not render/export a changed video. Do not describe these as fully functional.

## Status labels

- **LOCAL WORKING:** tested device-side behavior with a real local effect.
- **LOCAL PARTIAL:** preference/draft is saved, but the actual feature effect is incomplete.
- **SERVER REQUIRED:** needs a live secure API/database/storage and server enforcement.
- **MEDIA ENGINE REQUIRED:** needs real editing/transcoding/export implementation.
- **LEGAL / SAFETY GATE:** must remain disabled until rights, age-safety, moderation, payments or legal review is ready.
- **NOT IMPLEMENTED:** no functioning feature yet.

## A. Current app-side gaps to close

| Area | Missing or incomplete work | Required genuine completion |
|---|---|---|
| App language | English/Hindi preference is saved, app resources are not fully localized | Apply selected locale across all screens, dialogs, errors and accessibility labels; persist and test restart |
| Appearance | Dark/Light/device choice is stored, not applied throughout app | Apply theme to all app screens and controls, survive restart, test contrast |
| Accessibility | Text size, high contrast and reduce motion are mostly preference records | Apply app-wide font scaling, contrast, motion reduction, labels/focus order and test with Android accessibility tools |
| Playback | Default speed/captions/autoplay/quality preferences are partly local only | Use values in local player; online quality/autoplay/captions wait for server/media pipeline |
| Data saver | Preference only | Actually choose lower-resolution/thumbnail delivery, avoid prefetch, expose current data-saving behavior after server integration |
| Download | Preference only | Real download queue, permission/license checks, storage location/space, Wi-Fi restriction, resume/cancel/delete and expiry rules |
| Local drafts | Only latest records per media type; local URI/provider permissions may expire | Durable draft index, recoverable permission handling, multiple drafts, rename/edit/delete, missing-file recovery, safe cleanup |
| Profile | Local name/username/bio/photo/cover/creator flags | Account-backed profile, uniqueness and validation, profile visibility enforced on server, discovery controls, blocked list, badge visibility, privacy controls |
| Video upload | Form and local draft only | Resumable secure upload, progress/cancel/retry, metadata validation, server-side processing, thumbnail generation, publish/unpublish/delete |
| Photo upload | Form and local draft only | Real upload, image validation/resizing, privacy, AI label and rights metadata enforcement |
| Audio upload | Form and local draft only | Secure upload, format/length/size checks, audio metadata, rights declaration and review/report/takedown path |
| Video editor | Trim/crop/text/emoji/music/volume choices save as plan; no rendered output | Real trim, crop/aspect conversion, text/sticker overlays, audio mixing, original-audio control, preview, render progress, export/share and failed-export recovery |
| Music library | Local file picker only; no catalog | User-owned/licensed tracks, search/category/preview/favorites/playlist only after licensing and server catalog exist; no fake tracks |
| Draft defaults | Visibility/comments/sharing values are draft metadata | Use defaults when creating each new draft; server must enforce them after publishing |
| Creator Desk | Entry point only; no real metrics | Verified account data for uploads, views, watch time/retention, audience, BOOM/BOOMER, comments, moderation status and eligible earnings; no fabricated numbers |
| Watch history | Local only | Account sync/privacy controls and server deletion/export, if enabled |
| Notifications | Preferences stored, no push service | Server event rules, device token registration, delivery, per-category opt-out, account/safety alerts and notification history |
| Account/security | No sign-up/login, sessions, recovery or remote deletion | Secure identity, verified recovery, session list/revoke, password/passkey policy, account export/deletion and anti-abuse controls |
| Search/feed | No online search or personalized/public feed | API-backed pagination, ranking rules, content eligibility, age/privacy filtering, blocked-user exclusion, reporting and empty/error states |
| Social actions | No real comments/reactions/Connect/following system | Authenticated server mutations, rate limits, idempotency, undo/unlike, moderation and privacy checks |
| Safety | Policy text is draft information only | Report categories, block/mute, review queue, evidence retention limits, decision notices, appeals, urgent escalation and moderator audit trail |
| Admin | No secure server admin/moderator console | Role-based access, least privilege, audit log, account/content review, abuse controls and no client-side admin secret |
| Ads/monetization | Not active | Consent/age/region controls, advertiser review, targeting limits, fraud protection, transparent creator eligibility and revenue accounting |
| Gifts/rewards/payouts | Not active | Ledger-backed balances, anti-fraud, limits, age/legal/payment checks, refund/chargeback handling, tax/legal review and payout verification |
| Live/video chat | Not active | Keep disabled until age safety, moderation, abuse prevention, reporting and operational support are ready |
| Legal | Policy screens are draft summaries | Professionally reviewed privacy notice, terms, retention/deletion schedule, copyright complaint/counter-notice and appeals before public launch |

## B. Settings inventory — no duplicates

Settings should be grouped under the one canonical Settings center, with a feature-specific “manage” entry that opens the same settings record rather than a second copy.

1. **Account & Security:** account identity, verified recovery, password/passkey, active sessions, revoke sessions, account export, deletion request, privacy/security alerts. SERVER REQUIRED.
2. **Profile & Discovery:** public/private, discoverability, creator profile, badge visibility, profile photo/cover, bio/link controls, blocked accounts, profile-content visibility. Server enforcement required.
3. **Privacy & Audience:** post visibility defaults, audience classification, age suitability, comments, sharing, remix, download permission, personal-data controls. Server enforcement and age filtering required.
4. **Playback & Accessibility:** default speed, captions, autoplay, quality, text scaling, contrast, reduced motion, screen-reader labels. App-wide behavior must be implemented; online media options need server delivery.
5. **Data & Downloads:** data saver, Wi-Fi-only, download quality, storage location, available space, download queue, resume/cancel, remove expired/offline media. Server/licensing required for online media.
6. **Creator & Upload:** upload defaults, draft privacy, category/language/tags, thumbnail/subtitle, AI label, copyright declaration, publish notification, processing status. Existing form controls must be reused; no duplicate upload settings page.
7. **Editor & Audio:** trim, crop, rotation, aspect ratio, text/stickers, music selection, music/original volume, fades, speed, captions, export resolution/frame rate, file size estimate and export location. MEDIA ENGINE REQUIRED for actual output.
8. **Comments & Community:** allow comments, filter/block words, review/approval controls, replies, mention settings, report, block/mute, appeal status. Server moderation required.
9. **Notifications:** creator activity, replies/comments, Connect updates, safety/security alerts, processing completion, notification channel/category opt-out. Push server required.
10. **Creator Desk & Monetization:** analytics date range, metric definitions, task eligibility, gifts, promotion, ad revenue eligibility, payout profile/status and transaction history. Server/legal/payment required; hide until real data exists.
11. **Storage & Drafts:** draft autosave, restore, file-missing warning, clear cache, remove downloaded media, delete drafts, confirmation, history retention. Local behaviors first; account sync later.
12. **Language, Appearance & About:** app language, theme, app version, privacy/terms/community rules, support/report a bug, data export/deletion route. Locale/theme must affect the whole app.

## C. Original backend architecture to implement

Keep Android client and server separate. Suggested server project is an original RTICPZ API service with:
- Kotlin/JVM + Ktor REST API (or another selected maintained stack after a compatibility review)
- PostgreSQL for accounts, profiles, media metadata, privacy rules, comments, reactions, reports, moderation cases and transactional ledgers
- Private object storage for original media; signed upload/download URLs, resumable multipart upload and controlled CDN delivery
- Short-lived access tokens, rotating refresh/session tokens, password hashing with a modern adaptive algorithm, rate limits, device/session revocation and audit logs
- Server-side authorization on every private profile/media/comment/creator/financial request; never trust app-only visibility switches
- Background worker for media validation, thumbnail generation, transcoding, captions/metadata and editor exports
- Push provider integration with opt-out and token lifecycle
- Role-based moderation/admin APIs, human review and appeals
- Observability: structured logs without passwords/OTP/private media, health checks, metrics, backups and restore drills
- Environment-based secrets; no API keys, DB credentials or signing secrets committed to GitHub
- API versioning, request validation, pagination, idempotency, abuse controls and migration scripts

## D. API domains to build and test

- Auth: register, verify, login, refresh, logout, sessions, recovery, account export/delete
- Profile: read/update, visibility, discoverability, creator mode, block/mute
- Media: initiate upload, upload parts, finalize, processing status, metadata, publish, visibility change, unpublish/delete, signed playback
- Feed/search: safe eligible feed, category, search, pagination, blocked/privacy/age filtering
- Social: comments/replies, BOOM/BOOMER, Connect relationships, sharing, report, block
- Creator: real analytics, audience/retention, upload status, tasks and eligibility
- Safety: report intake, review, decision, appeal, user notice, moderator audit
- Notifications: preferences, registration, event delivery and history
- Monetization: ad campaign approval, eligible views, fraud review, creator ledger, gifts, payout verification and reconciliation; remain disabled until legal/payment/age checks pass
- Admin: tightly scoped role-based moderation and operations endpoints

## E. Release gates (must all pass before calling server-connected install “final”)

- Android build succeeds and APK artifact is retrievable; install/launch tested on a real Android device
- Backend deploys from clean configuration without secrets in source; health and DB migration pass
- Account creation/login/recovery/logout and session revocation pass
- Upload, processing, playback, publish/unpublish and deletion pass for video/photo/audio
- Private/unlisted content is inaccessible to unauthorized accounts even if URL is guessed/shared
- Comments/reactions/feed/search honor block, visibility, age suitability and moderation decisions
- Report/block/appeal workflows persist and notify correctly
- Account export/deletion and media deletion meet retention rules
- All settings tested against their actual effect; server-only controls fail safely if service unavailable
- No fake/sample metrics, fake catalog items, fake online states, placeholder buttons or unimplemented “success” messages
- Privacy/legal, copyright, child/teen safety, moderation staffing, payments and launch operations reviewed before public launch

## F. Work order

1. Audit and complete genuine local Android behavior; remove or clearly mark preference-only controls.
2. Implement real editor rendering/export and robust local draft lifecycle.
3. Create server project, database migrations, secure auth and deployment configuration.
4. Implement private media storage/upload/processing and privacy enforcement.
5. Implement feed/search/social/safety/moderation/notifications.
6. Implement Creator Desk with verified server analytics.
7. Add ads/gifts/monetization only after legal, age, fraud and payment safeguards.
8. Run end-to-end security, privacy, usability and real-device QA; then produce signed release APK.

**Rule:** Do not mark a row complete merely because its screen exists, a preference is saved, or GitHub Actions compiles. Completion requires its real behavior and appropriate tests.
