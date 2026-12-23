# RTICPZ Backend Foundation

The server is separate from the Android app. This folder starts the original backend data model and local development database.

## Local database
1. Install Docker Engine/Desktop and Compose.
2. From this folder run: `docker compose up -d postgres`
3. Apply schema to a fresh database: `docker compose exec -T postgres psql -U rticpz -d rticpz < db/migrations/001_initial_schema.sql`
4. Replace local environment values in `.env.example`; production secrets belong in a secret manager, never Git.
5. Do not expose the development database publicly.

## Added now
- Initial PostgreSQL tables for accounts/sessions, profiles/settings, video/photo/audio metadata, privacy, comments, BOOM/BOOMER, Connect/block, view events, reports/moderation/appeals, notifications, creator metrics, ad campaigns, eligibility, financial ledger and payout verification.
- Docker Compose development database and environment template.
- OpenAPI route contract for auth, profile/settings, upload/publish, feed/search, comments/reactions/Connect, reports/appeals, notifications, Creator Desk, ads and ledger.
- Security and release checklist.

## Not yet a live service
The SQL schema, Compose file and OpenAPI contract are foundation artifacts—not runtime API handlers or a deployed server. Authentication, authorization, object storage, resumable upload, media processing/export, feed/social, moderation workflows, push notifications, analytics, ads/payments and deployment still need implementation and tests. Do not call the app server-connected or production-ready until those gates pass.

## Safe implementation order
Auth/session/recovery → server-enforced profile and media privacy → private storage/upload/transcoding → feed/search/social → report/block/moderation/appeals → notifications → verified Creator Desk metrics → monetization only after legal, age, fraud and payment safeguards.
