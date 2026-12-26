#!/usr/bin/env python3
"""Static source-contract checks for owner-only media publishing."""
from pathlib import Path

repo = Path(__file__).resolve().parents[2]
api = (repo / "server/src/main/kotlin/com/rticpz/server/Application.kt").read_text(encoding="utf-8")
schema = (repo / "server/db/migrations/001_initial_schema.sql").read_text(encoding="utf-8")
rls = (repo / "server/db/migrations/002_supabase_private_test_rls.sql").read_text(encoding="utf-8")
openapi = (repo / "server/openapi.yaml").read_text(encoding="utf-8")

publish = api.split('post("/media/{mediaId}/publish")', 1)[1].split('post("/media/{mediaId}/reports")', 1)[0]
checks = {
    "Publish requires authenticated user identity": "authenticatedIdentity(call)" in publish,
    "Publish validates media UUID": "UUID.fromString(mediaId)" in publish,
    "Publish limits request body": "call.receiveBoundedText(4096)" in publish,
    "Publish only permits public or unlisted visibility": 'setOf("public", "unlisted")' in publish,
    "Publish scopes media to current internal owner": "owner_id=eq.${identity.internalId}" in publish,
    "Publish requires ready processing state": "processing_status=eq.ready" in publish,
    "Publish requires rights confirmation": "rights_confirmed=eq.true" in publish,
    "Publish excludes deleted media": "deleted_at=is.null" in publish,
    "Publish sets server timestamp": 'put("published_at", java.time.Instant.now().toString())' in publish,
    "Publish rejects no-row ownership or readiness cases": "media_not_owned_or_not_publishable" in publish,
    "Media schema stores rights and processing gates": "rights_confirmed BOOLEAN" in schema and "processing_status TEXT" in schema,
    "Media owner update policy enforces owner": "CREATE POLICY media_update_self ON media FOR UPDATE USING (owner_id = rticpz_current_user_id())" in rls,
    "OpenAPI documents publish UUID and visibility": "/media/{mediaId}/publish:" in openapi and "enum: [public, unlisted]" in openapi,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if failed:
    raise SystemExit(f"{len(failed)} publish contract check(s) failed")
print(f"Publish API contract verified: {len(checks)} checks.")
