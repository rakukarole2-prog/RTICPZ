# RTICPZ Next Quality Pass — 2026-12-26

## Live checks performed
- Supabase project RTICPZ is ACTIVE_HEALTHY on PostgreSQL 17.12.
- Live migration ledger lists versions through 016, including live 010–015 and two private-media owner-grant patches.
- Supabase security issue scan currently reports zero security issues (security checks completed). This is not equivalent to passing app-level authorization tests.
- GitHub Android CI run #345 was triggered for source commit 214faee225a16067ed2a1165b797b1837a60778; it was still in progress at the time of this audit. Do not mark it successful until GitHub reports completed/success.
- Repository contains server/db migrations 001–009 and 016, while 010–015 plus two live patch migration sources are absent. The separate supabase/migrations folder contains a different 001–005 set. This is migration-source drift and must be resolved before clean re-deploy or release.

## Newly identified issues to fix
1. Reconcile the two migration directories and establish one canonical migration source.
2. Recover or safely recreate missing 010–015 and owner-grant SQL from reviewed schema/policy state; never fabricate historical migration bodies.
3. Add a CI guard that compares expected migration filenames/version coverage and fails if gaps are present.
4. Add a policy audit report to server CI (RLS enabled, policy existence, role coverage).
5. Add test SQL for private media owner insert/select and cross-user denial.
6. Add test SQL for reaction duplicate prevention and owner scope.
7. Ensure private storage paths always begin with authenticated UID.
8. Ensure media metadata owner_id matches resolved authenticated account.
9. Add client-facing upload failure/retry messages for auth expiry and policy rejection.
10. Add a build status checkpoint after CI #345 completes.

## Safe completed source correction
The video-create screen was renamed to “Video Create & Local Draft”; related button and note now clearly say local draft/private cloud test only and public feed publishing is not yet live. Commit: 214faee225a16067ed2a1165b797b1837a60778.

## 30 further work chapters (not falsely marked complete)
1–5 migration source recovery and parity.
6–10 CI migration and RLS guards.
11–15 auth/session tests.
16–20 private upload and storage authorization tests.
21–25 real feed/search/comments integration.
26–30 BOOM/BOOMER, creator metrics, moderation, owner admin, final device/release checks.

## Release truth
No app-level live signup/login/private upload/other-user denial test has been performed on a physical phone in this session. Final APK is not release-approved. No public publishing, creator analytics, or owner control room should be represented as complete until implemented and tested.
