# RTICPZ — Next Exact 50 Work Batch — 2026-12-26

Rule: exactly 50 numbered tasks in this batch. Do not count documentation items as implementation completion. A task is checked only when the source change is committed or a verifiable test passes.

## Android private cloud client hardening
1. [x] Validate Connect target as a canonical UUID before sending a request.
2. [x] Validate reaction media IDs as canonical UUIDs before sending a request.
3. [x] Scope displayed reaction counts to the signed-in user's own reactions; do not label community totals as personal totals.
4. [x] Restrict selected upload MIME category to video, image, or audio before upload.
5. [x] Count actual streamed upload bytes and stop streams above 100 MiB.
6. [x] Reject upload if actual streamed byte count differs from the selected-file size metadata.
7. [x] Ensure upload stream is closed and HTTP connection disconnected on every exception path.
8. [x] Ensure a failed/partial Storage upload never proceeds to metadata insertion.
9. [x] Ensure the exact object path is retained for cleanup after an ambiguous network response.
10. [ ] Add upload cancellation without leaving an orphan object.
11. [ ] Add upload progress reporting from streamed byte counts.
12. [x] Re-read MIME type and display name immediately before upload.
13. [x] Verify actual file signature against declared MIME type.
14. [ ] Handle providers that report unknown file size without silently accepting it.
15. [ ] Add bounded retry only for safe transient failures; never blindly retry object creation.
16. [ ] Ensure retry cannot create duplicate media metadata rows.
17. [ ] Verify media metadata uses actual transferred byte count.
18. [x] Verify unsupported MIME types fail before opening a network connection.
19. [ ] Verify empty files are rejected even when provider metadata claims a positive size.
20. [ ] Verify over-limit streams are terminated and partial objects are cleaned.

## Authentication and session handling
21. [ ] Verify signup response with and without email confirmation.
22. [x] Verify login failure does not retain stale access/refresh tokens.
23. [x] Verify refresh failure clears invalid session material safely.
24. [x] Verify refresh-token rotation is persisted atomically.
25. [x] Verify logout clears local session even when server is unreachable.
26. [ ] Verify logout server revocation against a real test account.
27. [x] Ensure password fields are cleared after every auth outcome.
28. [x] Prevent multiple concurrent auth actions from racing the session store.
29. [ ] Verify account identity returned by Auth matches stored internal user mapping.
30. [x] Add user-facing recovery state for expired or revoked sessions.

## Database and authorization correctness
31. [ ] Recover exact live migration SQL sources 006–016.
32. [ ] Recover exact owner-grant patch SQL and timestamps.
33. [ ] Compare repo migration history with live Supabase migration history.
34. [ ] Confirm canonical profile schema before changing profile sync payload.
35. [ ] Confirm live private bucket name and exact bucket configuration.
36. [ ] Verify RLS enabled on every exposed application table.
37. [ ] Verify no client role can read owner-only or admin-only records.
38. [ ] Verify Storage object policies enforce authenticated owner paths.
39. [ ] Verify metadata owner_id is server-derived or constrained to authenticated identity.
40. [ ] Verify private media cannot be fetched by a second account.

## Social and release readiness
41. [ ] Verify Connect idempotency with two independent test accounts.
42. [ ] Verify Disconnect only removes the caller's relationship.
43. [ ] Verify blocked accounts cannot be connected or surfaced in search.
44. [ ] Verify BOOM uniqueness under concurrent requests.
45. [ ] Verify BOOMER state transitions and authorization.
46. [ ] Verify community reaction counts separately from own-reaction state.
47. [ ] Verify creator analytics are sourced only from recorded server events.
48. [ ] Verify owner/moderator endpoints require server-verified roles.
49. [ ] Run Android lint, unit tests, APK packaging, archive checks and signing checks on final source.
50. [ ] Run physical-device two-account private-upload, access-denial, logout and session-refresh tests.

## Source changes in this batch
- Commit `458a7b8f9b7f082b9c49506a3e2ebdab28b86b29`: canonical UUID validation for Connect/reaction IDs and reaction count filtering by current internal user ID.
- Commit `823a0af815800a42996f67907e5668851d8a3a64`: private upload category guard, streamed-byte 100 MiB cap, and streamed-size consistency check.
- Android Build #351 for the previous profile-image validation commit passed.
- Android Build #352 was observed running after commit 458a7b8; its result must be checked.
- Android CI for commit 823a0af must be checked separately.
- No live Supabase or physical-device verification is claimed by these source changes.


## Follow-up implementation record
- Commit `85244512c35973477941d938ff3464c361f8f00b`: upload worker now disconnects the HTTP connection in a finally block and attempts authenticated cleanup of the exact owner-scoped object path after an interrupted/failed stream. This is client-side best effort; a network timeout can still make cleanup outcome uncertain.
- Commit `0efb1a1f2a20d52047fa1fe67878817f3267ea7a`: failed password login clears stale local session values, invalid refresh responses (HTTP 400/401) clear local session values, and password input is cleared after auth completion.
- Android CI for these commits must pass before these changes are considered build-verified. No live backend or device tests are implied.


## Further authentication hardening
- Commit `43e4368071c3e3eefcbcca51588404538f230e28`: refresh response now requires a valid access token, rotated refresh token and UUID user identity; account identity must match the stored identity; token rotation is committed synchronously as one encrypted-preferences edit, and local session is cleared if the save fails.
- Commit `120de8544cd9feb5e97385553d474d2b6408f5bd`: login now validates the returned Auth user UUID and requires both access and refresh tokens before saving the session; the complete session is committed synchronously, and a failed save clears partial session state.
- These are source-level safeguards. They still require CI and live Supabase Auth/device verification.


## Session lifecycle and network cleanup follow-up
- Commit `77ff94a74dbf2ac0ecf32c055fc5fcfcc272a597`: serialize login, refresh and logout operations with a shared in-flight guard; authenticated API HTTP 401 clears the local session and surfaces a re-login message.
- Commit `1444741fec2539089036ea4bf0c7599ca3916794`: central REST request helper now disconnects its HTTP connection in a finally block on success and exceptions; authenticated 401 responses clear the local session.
- Local logout clears the session after the server request callback, including server/network failure responses. Real server revocation still needs a test account.
- CI results for commits `77ff94a` and `1444741` must be checked. No live Supabase or physical-device validation is claimed.


## Selected-file verification follow-up
- Commit `96a3af637990ce17c4c20db60325b1a9d33b9c83`: before upload, re-query the selected document's MIME type, display name and size, then compare supported media types with file-signature headers (JPEG, PNG, WebP, MP4/QuickTime/3GP, WebM, MP3, AAC, WAV, OGG, FLAC).
- Commit `0c6316ab0fb9be0adf7a0196dca9fa7ddd1b5769`: use an Android-compatible bounded header read rather than a newer InputStream convenience method.
- Signature validation is a lightweight header check, not full malware scanning or complete media decoding. CI and device verification are still required.
