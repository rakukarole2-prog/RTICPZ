# Owner Control Room — backend setup and security

## What is added
- Role table with separate owner, admin, moderator and ads-reviewer roles.
- Server-side role-check helper used by Row Level Security.
- Work queue for creator/advertiser applications, ad campaigns, reports, copyright cases, appeals, fraud reviews, monetization applications and user reviews.
- Restricted audit-log table. Client apps cannot write, update or delete audit entries.

## Required setup — not automatic
1. Create and verify the owner's account through the chosen authentication provider.
2. In Supabase Dashboard, open SQL Editor and apply migrations 001, 002, then 003 in order.
3. From Authentication > Users, copy the verified owner's UUID.
4. Run the one-time owner grant statement at the bottom of migration 003, replacing the placeholder UUID. Do not grant owner to any other account.
5. Test with a normal account and confirm it cannot read admin queues or role records.
6. Implement trusted server/API functions for every decision. Those functions must verify the actor's role, validate the requested transition, store the decision reason and append an audit event in one transaction.
7. Add MFA for owner/admin accounts, recovery controls, rate limits, alerts and independent security review before production.

## Current app status
The Android Owner Control Room is a setup-preview UI only. It is not yet connected to Supabase authentication or the admin work queue. Do not treat preview buttons as completed workflows. No service-role key or database password belongs in the APK or Git repository.

## Safety and launch gates
- Fraud signals must go to human review; do not auto-suspend or publicly label a person based only on a score.
- Copyright cases need a documented notice, evidence, response and appeal process.
- Ad campaigns require identity/business verification, clear ad labels, suitability checks and frequency limits.
- Keep ads, live gifts, paid memberships and payouts disabled until legal, age/guardian, tax, payment-provider, fraud and moderation reviews are complete.
- Never expose identity documents, precise location, private contact details or case evidence to ordinary users.
