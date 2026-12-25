# RTICPZ 50-Item Quality Fix & Completion Batch — 2026-12-26

## Working rules
- Make real repository changes and validate each batch with GitHub CI.
- No fake/demo content, no service-role key in Android, no public claims until end-to-end tests pass.
- Keep existing user-approved RCP logo and black/white brand styling.
- Treat Supabase schema presence as infrastructure progress, not proof that user-facing online features work.

## Source corrections already committed in this session
1. MainActivity video screen heading corrected from "Video Upload & Publishing" to "Video Create & Local Draft" so local draft is not misrepresented as online public publishing.
2. More screen label corrected to "Create Video / Save Draft".
3. More screen status note now explicitly says public feed and publishing are not live.
4. Video screen helper note now explains private cloud transfer is possible, but public post/feed publishing is not enabled.

Commit: 214faee225a16067ed2a1165b797b1837a60778e

## 50 grouped tasks — prioritized work plan
### Migration integrity / backend safety
1. Recover exact live SQL migration sources 006–016.
2. Recover owner-grant patch SQLs and timestamps.
3. Store SQL sources under canonical Supabase migration names.
4. Compare repo migration files to live migration history.
5. Produce schema snapshot for drift comparison.
6. Check every public table's RLS setting.
7. Inventory RLS policy predicates and policy coverage.
8. Verify private media bucket name and privacy settings.
9. Confirm Android includes only publishable/anon key, never service role.
10. Document privileged admin-only tables and deny-by-default access.
### Auth and account correctness
11. Test real signup with email verification.
12. Test successful login.
13. Test wrong password and unverified-account states.
14. Test refresh token success and expiration.
15. Test logout and server-side revocation.
16. Test password reset request.
17. Verify Auth UID maps to RTICPZ internal user ID.
18. Verify profile bootstrap is safe to repeat.
19. Verify username uniqueness and validation.
20. Check blocked/suspended/deactivated account behavior.
### Private upload and media metadata
21. Require explicit rights confirmation before transfer.
22. Verify storage object insert is authenticated and owner-scoped.
23. Verify other user cannot upload into another user's storage path.
24. Validate file MIME allowlist and reject spoofed extensions.
25. Check empty and over-limit file rejection.
26. Check stream copy and network failure behavior.
27. Verify media metadata row owner matches authenticated user.
28. Verify uploaded object is not public by default.
29. Verify list-media returns only current user's rows.
30. Verify delete/unpublish removes or safely retains object per policy.
### Online social services
31. Connect/Disconnect idempotency.
32. Prevent self-connect and duplicate relationships.
33. Blocked users excluded from connection/feed surfaces.
34. Comment insert requires authenticated identity.
35. Comment edit/delete restricted to author or moderator.
36. BOOM duplicate toggle and ownership checks.
37. BOOMER duplicate toggle and ownership checks.
38. Reaction counts distinguish user's own reaction vs community totals.
39. Search results obey visibility and block policies.
40. Feed pagination is stable and excludes private/pending media.
### Creator / moderation / owner workflows
41. Creator Desk metrics sourced from real events only.
42. No invented view, watch-time or payout values.
43. Report intake stores reporter, target and reason safely.
44. Moderation queue requires authorized staff role.
45. Appeals are private to submitter and authorized reviewer.
46. Owner Control Room endpoints require server-verified role.
47. Audit log write path is protected and tamper-resistant.
48. Ads and payout tables stay inaccessible to ordinary clients.
### Release / device checks
49. Run Android CI, lint, unit tests, APK artifact and signature checks on final source.
50. Test on real Android device: signup/login, private upload, list own file, cross-account denial, logout; then document remaining release blockers.

## Current truthful status
Live Supabase project and migrations through 016 are confirmed. The GitHub repository migration sources lag the live history. Current Android has local creation/drafts and a private cloud test activity, but public feed/publishing and most social/creator/admin features are not yet complete. The source wording fix above is not a full feature implementation. Build and phone verification are pending for the new commit.


## Follow-up CI hardening — 2026-12-26
- Updated `.github/workflows/rticpz-server-ci.yml` to apply `db/migrations/017_private_storage_mime_allowlist.sql` in the clean PostgreSQL CI fixture.
- Added a CI assertion that the private bucket's MIME allowlist exactly matches migration 017, alongside its private visibility and 100 MiB size cap.
- Workflow change commit: `0cad5a05974faff57d5e28fee9064b5239fac62c`.
- This push should trigger Server CI. The migration is tested in the isolated CI fixture only; this does **not** apply migration 017 to the live Supabase project.
- Android build #346 for MIME client validation: SUCCESS. Server CI #84 for the earlier migration source: SUCCESS, but it did not execute migration 017 before this workflow correction.
- Next: verify the new Server CI run, then continue migration-source reconciliation and owner-only real-device E2E. Do not mark public upload/publishing or release complete.

## Upload failure cleanup hardening — 2026-12-26
- Updated `CloudDataActivity.kt`: when Storage accepts a private object but the following `public.media` metadata insert fails, the client now attempts an authenticated DELETE of that exact owner-scoped object path.
- UI reports whether cleanup succeeded; if cleanup fails it retains the object path and HTTP result for manual review rather than claiming success.
- Commit: `0f0f719356ad360b475598783f8b3a8dbedcd92d`.
- Android CI is expected to run for this source change. This is not yet device-verified; confirm the Storage DELETE policy allows the authenticated owner to remove only their own object.


## 30-work continuation batch — 2026-12-26

This batch records the next 30 release-gate tasks. A checked source change is not a claim that its live/device integration has passed.

1. [x] Profile avatar/cover picker copies selected image bytes into app-private storage, avoiding reliance on provider URI persistence.
2. [x] Reject non-image selections for profile avatar/cover.
3. [x] Enforce a 10 MiB profile image size ceiling during copy.
4. [x] Remove the previously stored app-managed avatar/cover file after a successful replacement.
5. [x] Correct timestamp-based profile image filenames after source review.
6. [ ] Add a local image decode/size sanity check before accepting the copied file. (still pending)
7. [x] Add explicit remove-avatar and remove-cover actions with confirmation.
8. [x] Remove the app-managed image file when the user explicitly removes avatar or cover. Account-wide reset cleanup remains pending.
9. [ ] Verify avatar/cover preview after process death and device reboot.
10. [ ] Connect avatar/cover to private Storage and persist media IDs only after successful upload.
11. [ ] Verify profile sync against the live profile schema and exact column names.
12. [ ] Add safe handling for duplicate username conflicts and display a useful message.
13. [ ] Verify private/public profile policy with two independent accounts.
14. [ ] Verify Connect cannot create duplicate relationships.
15. [ ] Verify Disconnect removes only the caller's relationship.
16. [ ] Add a safe account search/lookup path instead of requiring users to know UUIDs.
17. [ ] Verify BOOM uniqueness and concurrent duplicate prevention at database level.
18. [ ] Verify BOOMER rules and allowed state transitions.
19. [ ] Add server-backed reaction counts that do not leak private media.
20. [ ] Verify reaction removal is restricted to the authenticated actor.
21. [ ] Verify media upload MIME and file-size validation at both client and Storage layers.
22. [ ] Verify upload cancellation and cleanup of partial objects.
23. [x] Add best-effort orphan cleanup if Storage upload succeeds but metadata insertion fails.
24. [ ] Verify Storage DELETE owner policy on a real authenticated account.
25. [ ] Add retry/backoff for transient upload failures without duplicating media rows.
26. [ ] Add upload progress and cancellation UI.
27. [ ] Restore selected media and rights confirmation safely after activity recreation.
28. [ ] Verify logout revokes server session and clears local session material on every failure path.
29. [ ] Verify token refresh and expired-session recovery against live Supabase.
30. [ ] Run Android Build #348+ and physical-device smoke tests for profile, auth, upload, Connect and reactions.

### Changes in this continuation
- Profile image persistence improvement committed: `793caef16c53ee90d07056ac81e4078a922568e4`.
- Filename interpolation correction committed: `468a2a5657d0d67838d3bc39d7c34675552a1c51`.
- Android CI must validate the final source commit. Profile images remain device-local until private cloud media upload is separately completed.

- Profile UI follow-up commit: `0cdf309cbfbe9d5b977bc20f3a80c270c7fe12d5` adds confirmed avatar/cover removal and reads app-private image files directly for preview. Physical reboot/restore testing remains pending.


## Next exact 50-work batch — 2026-12-26

Rules: this batch contains exactly 50 numbered tasks. A task is checked only after source change or a verifiable test result; planned and live-device checks remain unchecked.

### Profile image reliability
1. [x] Delete partially copied profile image when copy, size, or validation fails.
2. [x] Reject files that do not decode as a valid raster image or exceed 40 megapixels.
3. [x] Downsample app-private profile image previews to a bounded decode size.
4. [ ] Verify image replacement preserves the previous image if the new image fails validation.
5. [ ] Verify profile image cleanup after account reset.
6. [ ] Verify profile image behavior after process death.
7. [ ] Verify profile image behavior after device reboot.
8. [ ] Verify corrupt stored image produces a recoverable UI state.
9. [ ] Verify storage directory creation failure is shown safely.
10. [ ] Add automated tests for profile image validation and file cleanup.

### Profile/account server integration
11. [ ] Confirm canonical live profile table and exact column names from migration history.
12. [ ] Recover missing migration SQL sources 006–016 into repository.
13. [ ] Recover owner-grant patch SQL and execution order.
14. [ ] Compare repository migrations against live migration history.
15. [ ] Verify Auth UID to internal user ID mapping.
16. [ ] Verify profile bootstrap is idempotent.
17. [ ] Implement authenticated profile read using the canonical schema.
18. [ ] Implement authenticated profile update using allowlisted fields.
19. [ ] Ensure client cannot set privileged profile flags.
20. [ ] Handle username uniqueness conflicts without overwriting another profile.

### Private media upload safety
21. [ ] Confirm the actual live private bucket name and settings.
22. [ ] Ensure Android uses only publishable/anon credentials.
23. [ ] Verify Storage insert policy binds object owner to authenticated UID.
24. [ ] Verify Storage read policy prevents cross-account private reads.
25. [ ] Verify Storage delete policy permits only owner-scoped deletes.
26. [ ] Enforce server-side MIME allowlist for all upload paths.
27. [ ] Enforce server-side size limit for all upload paths.
28. [ ] Verify MIME spoofing is rejected.
29. [ ] Verify empty and truncated uploads are rejected.
30. [ ] Verify interrupted upload cleanup and retry behavior.

### Media metadata and publishing truthfulness
31. [ ] Ensure media metadata owner matches authenticated user.
32. [ ] Ensure uploaded objects remain private until explicit publication.
33. [ ] Ensure pending/failed media is excluded from public discovery.
34. [ ] Ensure media listing returns only authorized rows.
35. [ ] Ensure metadata insert failure does not leave an untracked object.
36. [ ] Ensure object delete failure is reported without false success.
37. [ ] Add upload progress reporting.
38. [ ] Add upload cancellation with safe cleanup.
39. [ ] Persist draft state safely across activity recreation.
40. [ ] Keep public publishing disabled until moderation and policy gates are implemented.

### Social, creator, release validation
41. [ ] Verify Connect/Disconnect database uniqueness and idempotency.
42. [ ] Prevent self-connect and blocked-account relationships.
43. [ ] Verify comment author-only edit/delete enforcement.
44. [ ] Verify BOOM uniqueness under concurrent requests.
45. [ ] Verify BOOMER state transitions and duplicate prevention.
46. [ ] Ensure reaction totals exclude inaccessible private media.
47. [ ] Ensure creator analytics use real event records only.
48. [ ] Ensure moderation and owner endpoints require server-verified roles.
49. [ ] Run final Android build, lint, unit tests, artifact and signing checks after code changes.
50. [ ] Perform physical-device account, private upload, cross-account denial and logout smoke tests.

### Work completed in this batch so far
- Commit `a960649fba9d32cf1f1baa2778dcba5d6c0bf9e8`: failed/oversized/invalid profile image copies are cleaned up; image dimensions are validated before saving; preview decoding is downsampled.
- Android CI result for this commit must be checked before treating the change as build-verified.
- This batch does not claim live Supabase profile sync, public publishing, or physical-device validation.
