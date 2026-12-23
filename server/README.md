# RTICPZ Backend — private free-tier testing phase

This backend is for the owner's own development/testing only. No public accounts, ads, payments, gifts or payouts are enabled.

## Local development (free)
Requires Docker Engine and Compose on a development computer:
1. Copy `.env.example` to `.env` and set a strong local-only `DATABASE_PASSWORD`.
2. Run `docker compose up --build -d` from this directory.
3. Check `http://127.0.0.1:8080/health/live` (API process) and `http://127.0.0.1:8080/health/ready` (API + PostgreSQL connection).
4. The SQL migration is mounted into Postgres' first-run initialization folder. It runs automatically only when the database volume is created for the first time. For an existing volume, apply migrations manually; never delete a volume without a backup.

The API binds to localhost only, so it is not exposed to the public internet. Keep the database port private. Do not commit passwords or Supabase service-role keys.

## Current implementation
- PostgreSQL schema and local database container.
- Minimal Ktor runtime API with live and database-readiness checks.
- API container build via Docker Compose.

## Honest limitations
This is an initial server runtime smoke-test, not the full RTICPZ online product. Login, user/profile CRUD, settings sync, private media upload/storage, feed, comments/reactions/Connect, privacy authorization, account recovery, push, moderation and creator analytics are still not implemented. The Android app is not connected to these endpoints yet. Do not enter real personal content or describe it as production-ready.
