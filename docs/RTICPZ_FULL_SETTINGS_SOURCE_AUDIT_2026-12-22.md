# RTICPZ Full Settings Source Audit — 2026-12-22

## Scope and verified source
- Repository: https://github.com/rakukarole2-prog/RTICPZ
- Branch: main
- Source: `app/src/main/java/com/rticpz/app/MainActivity.kt`
- Source blob at audit: `e7d9520a5abc6fbd3332d2871a9807915c6ce9a0`
- Profile source: `app/src/main/java/com/rticpz/app/ProfileHubActivity.kt`

## Count reconciliation (important)
- The current Kotlin settings registry contains **124 unique feature-setting groups** and **1037 setting entries**.
- The registry count was obtained by parsing the balanced Kotlin `mapOf(...)` and every `listOf(...)` entry, including the final Admin Control Room group.
- The old **391** figure is an earlier numbered checkpoint (settings 1–391), not the current complete source registry count. It must not be presented as the total current settings count.
- The 124 group names are unique. No duplicate group keys were found.
- No repeated setting label was found within the same group. Labels repeated across different groups are contextual and must be reviewed rather than automatically deleted.

## Feature groups and current source counts
- Account Settings: 6
- Privacy Settings: 6
- Security & Login: 6
- Notification Controls: 9
- Language Settings: 5
- Data Saver: 5
- Playback Settings: 7
- Download Settings: 6
- Comment Controls: 17
- Accessibility: 6
- Account Recovery & Deletion: 5
- Upload: 26
- Thumbnail: 5
- Captions: 15
- Drafts: 10
- Publishing: 15
- Video Editor: 7
- Music & Audio: 7
- Stickers & Text Effects: 5
- Voice-over: 5
- Trim & Crop: 5
- Video Player: 17
- Watch History: 11
- Playlists: 7
- Search: 10
- BOOM & BOOMER: 6
- Share & Save: 5
- Subs & Audience: 5
- Reports & Blocks: 5
- Creator Desk: 7
- Creator Profile: 13
- Podcast Episodes: 14
- Live: 13
- Ads and payments: 14
- Advertiser Campaign: 7
- Home Feed: 8
- Recommendations: 7
- Categories: 6
- Movie Library: 10
- Creator Discovery: 5
- Video Details: 5
- Video Queue: 5
- Audio Player: 6
- Music Library: 14
- Sound Search: 5
- Music Playlists: 6
- Audio Details: 6
- Audio Rights: 5
- Podcast Show: 7
- Podcast Player: 6
- Live Safety: 6
- Moderation Queue: 7
- Appeals: 11
- Copyright Complaints: 10
- Fraud Detection: 12
- Monetization Approval: 12
- Ad Review: 6
- Admin Roles: 15
- Help & Support: 5
- Storage & Cache: 5
- App Appearance: 5
- Find creators: 6
- My profile: 10
- Photo Upload: 9
- Audio Upload: 9
- Live Settings: 8
- User Management: 6
- Creator Approval: 6
- Advertiser Approval: 6
- Ad Campaign Management: 7
- Content Reports: 7
- Admin Activity Logs: 6
- SoundBox: 6
- Creator Lounge: 5
- FanCircle: 5
- QuickClips: 6
- LiveZone: 5
- Continue Watching: 5
- Recently Viewed Creators: 4
- Blocked Accounts: 4
- Quiet Mode: 5
- Caption Appearance: 5
- Account Session Review: 5
- Download and Storage Manager: 6
- Search History: 5
- Report History: 5
- Saved Posts: 4
- Notifications: 5
- Video Manager: 31
- Per-video Analytics: 32
- Channel Customization: 7
- Creator Tasks: 20
- Digital Gifts: 21
- Creator Promotions: 20
- Channel Membership: 18
- Brand Sponsorships: 7
- Revenue Share: 7
- Creator Eligibility: 13
- Community Posts: 21
- Video Chapters: 12
- End Screens & Cards: 15
- Clips & Highlights: 7
- Scheduled Content: 6
- Content Library: 7
- Creator Copyright Center: 14
- Creator Policy Center: 6
- Creator Support: 6
- Business Promotions: 7
- Local Business Directory: 6
- Gift & Reward Safety: 7
- Creator Revenue Reports: 6
- Audience Insights: 6
- Content Scheduling Calendar: 6
- Creator Safety Center: 6
- Notification Digest: 5
- Data & Privacy Center: 6
- Connected Apps: 5
- Family & Guardian Safety: 5
- Creator Verification: 5
- Content Translation: 5
- Media Quality & Export: 7
- Offline & Network: 6
- Owner Control Room: 6
- Admin Control Room: 6

## UI and touch behavior found in source
- Settings category rows are touch-clickable, focusable and have a minimum height of 56 dp.
- The feature settings renderer uses Android CheckBox controls for boolean preferences, Spinner controls for single-choice preferences, EditText for text-entry preferences, and SeekBar for volume-like values.
- Each control is rendered inside its feature's own settings screen; the settings landing page routes through category rows and feature rows.
- Local preferences are stored in SharedPreferences. This is device-local behavior only; it does not implement server-side account privacy, security, moderation, analytics, ads, payments, or other online enforcement.
- A generic “Save settings” button is still shown even though most controls save immediately on interaction. This is unnecessary UI and should be removed or replaced with a genuinely required explicit-save flow.
- Control types are still inferred from label text (`optionsFor`, `isTextEntry`, `isServerLocked`, `isSafetyDefault`) rather than explicit typed setting metadata. This is a maintainability and correctness gap against `RTICPZ_SETTINGS_DESIGN_STANDARD.md`.

## Profile routing check
- `MainActivity.kt` routes the Profile screen to the canonical “My profile” settings group.
- `ProfileHubActivity.kt` reads and writes the same `rticpz_profile` SharedPreferences namespace used by the canonical profile settings screen. The previous note claiming a separate preference namespace is stale and should be removed.
- Physical-device testing is still needed to confirm both screens show identical saved values and survive process restart.

## Build verification
- GitHub Actions run #131: **SUCCESS** (Debug APK build and artifact upload).
- Run URL: https://github.com/rakukarole2-prog/RTICPZ/actions/runs/50979661262
- APK artifact: `RTICPZ-APK` (artifact ID `17514262987`).
- CI build success proves compilation/package creation only. It does not prove every setting is correctly classified, persists across a real device restart, has accessible labels/touch behavior, or is wired to its intended product feature.

## Remaining work before declaring complete
1. Create and reconcile the authoritative numbered 1–124 product-feature register against these 124 settings groups by stable feature ID and actual screen entry point.
2. Replace label-based control inference with explicit metadata for all 1037 entries: control type, default, options/range, validation, scope, dependency, reset behavior and locked reason.
3. Review every repeated label across groups for intentional shared semantics versus duplicate storage keys. Do not delete contextual controls blindly.
4. Remove generic save buttons where controls auto-save; retain action buttons only for real actions such as reset, clear, export or confirmed deletion.
5. Verify every feature screen's small setting shortcut opens the same canonical group and uses the same stored key.
6. Run automated tests for defaults, each control type, persistence, reset, migration and navigation; then perform physical Android touch/accessibility QA.
7. Keep backend-required functions locked until server enforcement and safety/legal controls are actually implemented.
8. Run a clean build after any code changes and complete install/upgrade testing on a physical Android device.

## Audit verdict
**Source registry count and unique group keys: verified.**  
**Touch-first settings navigation: present in source; physical-device QA pending.**  
**All 124 product feature IDs matched one-by-one: not yet verified.**  
**All 1037 controls correctly typed and fully tested: not yet verified.**  
**Production/release readiness: not approved.**
