#!/usr/bin/env python3
"""Static contract guard for owner-only, short-lived private media playback."""
from pathlib import Path

source = Path("src/main/kotlin/com/rticpz/server/Application.kt").read_text(encoding="utf-8")
start = source.index('get("/media/{mediaId}/playback-url")')
end = source.index('post("/media/{mediaId}/reports")', start)
route = source[start:end]
gateway_start = source.index("fun absoluteStorageSignedUrl(")
gateway_end = source.index("fun request(path:", gateway_start)
gateway = source[gateway_start:gateway_end]

checks = {
    "playback route requires authenticated identity": "authenticatedIdentity(call)" in route,
    "media lookup is restricted to the authenticated internal owner": "owner_id=eq.${identity.internalId}" in route,
    "deleted media is excluded": "deleted_at=is.null" in route,
    "only private media is eligible": 'row.optString("visibility") != "private"' in route,
    "only processed-ready media is eligible": 'row.optString("processing_status") != "ready"' in route,
    "storage path is tied to authenticated Supabase UID": 'storageKey.startsWith("${identity.authUserId}/")' in route,
    "nested and traversal paths are rejected": "objectName.contains('/')" in route and 'storageKey.contains("..")' in route,
    "signing uses the private bucket": '"/storage/v1/object/sign/rticpz-private-media/$storageKey"' in route,
    "signed link lifetime is five minutes": 'put("expiresIn", 300)' in route and 'put("expires_in_seconds", 300)' in route,
    "signed URL is validated before response": "absoluteStorageSignedUrl(signedRelative, storageKey)" in route,
    "signed URL path must match exact private object": "uri.rawPath != expectedPath" in gateway,
    "external authorities and fragments are rejected": "uri.rawAuthority != null" in gateway and "uri.rawFragment != null" in gateway,
    "signed query is required and bounded": "uri.rawQuery.isNullOrBlank()" in gateway and "uri.rawQuery.length > 4096" in gateway,
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
if failed:
    raise SystemExit(f"{len(failed)} playback contract checks failed")
print(f"Private playback contract verified: {len(checks)} checks")
