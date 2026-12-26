#!/usr/bin/env python3
"""Static source-contract checks for authenticated notification inbox routes."""
from pathlib import Path

repo = Path(__file__).resolve().parents[2]
api = (repo / "server/src/main/kotlin/com/rticpz/server/Application.kt").read_text(encoding="utf-8")
openapi = (repo / "server/openapi.yaml").read_text(encoding="utf-8")

listing = api.split('get("/notifications")', 1)[1].split('patch("/notifications/{notificationId}/read")', 1)[0]
mark_read = api.split('patch("/notifications/{notificationId}/read")', 1)[1].split('get("/feed")', 1)[0]
checks = {
    "Notification inbox requires authentication": "authenticated(call)" in listing,
    "Notification inbox selects only own user rows": 'user_id=eq.$uid' in listing,
    "Notification inbox uses bounded pagination": "limit !in 1..50" in listing and "offset !in 0..10_000" in listing,
    "Notification inbox has stable newest-first order": "order=created_at.desc,id.desc" in listing,
    "Mark-read route requires authentication": "authenticated(call)" in mark_read,
    "Mark-read route validates UUID": "UUID.fromString(notificationId)" in mark_read,
    "Mark-read route scopes update to own user": 'user_id=eq.$uid' in mark_read,
    "Mark-read route only updates unread rows": "read_at=is.null" in mark_read,
    "Mark-read route sets server timestamp": 'put("read_at", java.time.Instant.now().toString())' in mark_read,
    "OpenAPI documents authenticated notification inbox": "summary: Read own notification list with bounded pagination" in openapi,
    "OpenAPI documents mark-read route": "/notifications/{notificationId}/read:" in openapi,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if failed:
    raise SystemExit(f"{len(failed)} notification contract check(s) failed")
print(f"Notification contract verified: {len(checks)} checks.")
