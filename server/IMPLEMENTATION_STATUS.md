# RTICPZ Server / Cloud Integration Status

## Implemented in repository
- PostgreSQL schema migration 001; Supabase owner-only starter RLS 002; Supabase Auth signup bootstrap 003; private 100 MB media bucket and folder-owner policies 004.
- Ktor local server health and database readiness endpoints; local Docker Compose.
- Android CloudDataActivity registered and reachable from More. Supabase URL/client-key config, Auth health, email signup/login, profile/settings sync, own profile read, file picker for video/photo/audio, private Storage upload and own media list are implemented in code.
- Cloud profile/settings calls resolve RTICPZ's internal user UUID from the Auth UUID before writing rows.
- Android and server CI workflows are present.

## Still requires real external setup and end-to-end validation
- Owner must create/select a free Supabase project and enter its URL and publishable/anon key into the app. No cloud credentials/project have been provided to this repository, so I cannot claim a live connection yet.
- Apply migrations 001, 002, 003, 004 in order to a fresh Supabase project. Verify migration 002's RLS policies in a real project; test one own account and cross-account denial.
- Auth email verification may require provider configuration and checking inbox. Auth signup bootstrap runs on new Auth users.
- Test upload to the private bucket, metadata insertion, list operation, download permission, and deletion/cleanup.
- Session tokens are stored in app-private preferences for this owner-only test screen; not production-grade encrypted token management.
- Media uploads are limited to 100 MB, selected MIME types, and private ownership. No transcoding, thumbnail generation, streaming CDN or public publishing.
- Full feed/search, comments/reactions/Connect, moderation, push, analytics, account recovery/deletion/export, and Ktor business endpoints are not fully implemented. Monetization remains disabled.
- Never claim full online service or production readiness until cloud project setup and automated/manual end-to-end tests pass.
