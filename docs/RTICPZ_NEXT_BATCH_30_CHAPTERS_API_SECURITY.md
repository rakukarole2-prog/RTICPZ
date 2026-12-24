# RTICPZ Next 30-Chapter Batch — API Ownership & Cloud Safety

Date: 2026-12-24  
Branch: `rticpz-new-batch-12-chapters`

## Implementation completed in this batch
- Reaction DELETE now includes the authenticated internal `user_id` in its PostgREST filter. This prevents the route from requesting deletion of every user's matching reaction on a media item; RLS remains an additional required control.
- Code change: `Application.kt`, commit `2a130e0022fe4c97bbb9ed2d5b6d248eb5eb874e`.
- Prior branch CI for migrations 009/010 passed at commit `3f3222dd8f53c5544f7cf3fac4a7532edcc68810`. This does NOT certify the latest Kotlin change; a new run is required.

## 30 review chapters (implementation/release gates)
1. Authentication token must be present on every private API route.
2. Reject malformed bearer tokens before upstream calls.
3. Verify token against Supabase Auth rather than trusting client identity.
4. Map auth subject to one internal account; reject absent/duplicate mappings.
5. Keep service-role/database secrets out of Android and public repo.
6. Restrict Supabase project URL to HTTPS project host; reject redirects.
7. Use bounded connection/read timeouts for upstream requests.
8. Bound upstream response bodies to avoid uncontrolled memory growth.
9. Profile writes must derive user_id server-side, not from client JSON.
10. Profile fields use allow-list validation and bounded text lengths.
11. Settings values use enums/ranges and explicit Boolean type checks.
12. Never expose account verification, age, deletion or status fields via client profile writes.
13. Media upload begins private and pending; client cannot self-publish.
14. Processing, publish and delete timestamps stay server-controlled.
15. Media ownership/storage identity must not be client-editable after creation.
16. Feed query filters public, ready and non-deleted items.
17. Public feed still requires live RLS/privacy/block/moderation checks.
18. Comment reads must respect media visibility and account blocks.
19. Comment writes derive author ID from validated session.
20. Comment body length is bounded; add abuse throttling before public launch.
21. Reaction type is allow-listed to BOOM/BOOMER.
22. Reaction creation is idempotent on user/media/type.
23. Reaction deletion is scoped to the current user (fixed in this batch).
24. Reaction and comment routes still require RLS and cross-account integration tests.
25. UUID path parameters are validated before building upstream query strings.
26. Error responses should not leak raw upstream details or tokens.
27. Request bodies need size limits and JSON content-type enforcement.
28. Add rate limits to login-adjacent, comments, reactions and upload routes before public launch.
29. Server readiness should distinguish configuration from actual database reachability.
30. Live Supabase, two-account isolation, Android network behavior and device QA are release gates—not documentation claims.

## Status
- [x] Owner-scoped reaction DELETE query correction committed.
- [x] Migrations 009/010 and privilege regression SQL previously committed.
- [x] CI success confirmed for migration batch at commit 3f3222dd.
- [ ] CI on latest Kotlin commit 2a130e0.
- [ ] Execute real PostgreSQL/Supabase policy tests with two distinct accounts.
- [ ] Add automated server route tests for invalid token, no account mapping, own/other user's reaction delete, invalid JSON, and oversized body.
- [ ] Provision and configure owner's private cloud project; no live migration was applied by this batch.
- [ ] Install APK and verify actual Android-to-cloud flow on the user's phone.

This document is a checklist and evidence record, not a declaration that all 30 gates are complete.
