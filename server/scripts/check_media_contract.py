#!/usr/bin/env python3
"""Check that Android, Ktor and Supabase migrations agree on private media limits.

This is a source-contract check only; it never connects to or mutates Supabase.
"""
from pathlib import Path
import re

repo = Path(__file__).resolve().parents[2]
server = repo / "server"
android = repo / "app/src/main/java/com/rticpz/app/CloudDataActivity.kt"
api = server / "src/main/kotlin/com/rticpz/server/Application.kt"
env_example = server / ".env.example"
bucket_migration = server / "db/migrations/004_supabase_private_storage_bucket.sql"
limits_migration = server / "db/migrations/019_storage_mime_allowlist_both_private_buckets.sql"

required = [android, api, env_example, bucket_migration, limits_migration]
missing = [str(path.relative_to(repo)) for path in required if not path.is_file()]
if missing:
    raise SystemExit("Missing media contract source files: " + ", ".join(missing))

android_text = android.read_text(encoding="utf-8")
api_text = api.read_text(encoding="utf-8")
env_text = env_example.read_text(encoding="utf-8")
bucket_text = bucket_migration.read_text(encoding="utf-8")
limits_text = limits_migration.read_text(encoding="utf-8")

# 100 MiB is the currently deployed limit. Any future increase must update
# Android streaming checks, API validation and both private bucket migrations together.
limit_bytes = 104857600
checks = {
    "Android rejects files over 100 MiB": "100L*1024*1024" in android_text,
    "Android signed-upload streaming loop enforces 100 MiB": "sent>100L*1024*1024" in android_api_upload,
    "Android validates HEIC and HEIF ISO-BMFF signatures": '"image/heic","image/heif"->' in android_text and '"ftyp"' in android_text and '"mif1","msf1"' in android_text,
    "API and Storage allow HEIC and HEIF": all(mime in api_text and mime in limits_text for mime in ("image/heic", "image/heif")),
    "API upload-init enforces 100 MiB": "sizeBytes !in 1L..104857600L" in api_text,
    "API upload-complete enforces 100 MiB": api_text.count("sizeBytes !in 1L..104857600L") >= 2,
    "Bucket creation is private and 100 MiB": "false,104857600" in bucket_text,
    "Both bucket limits are 100 MiB": f"file_size_limit = {limit_bytes}" in limits_text,
    "Private bucket ID is consistent": all(
        "rticpz-private-media" in text
        for text in (android_text, api_text, bucket_text, limits_text)
    ),
    "Legacy bucket remains private and limited": "rticpz-media" in limits_text and "public = false" in limits_text,
    "Example config does not advertise unsupported 1 GiB upload": "UPLOAD_MAX_VIDEO_BYTES=1073741824" not in env_text,
    "Example config documents the enforced ceiling": "100 MiB upload ceiling" in env_text,
}

# Authentication and ownership checks for both the Android owner-test client
# and the Ktor signed-upload API. These are source checks, not live upload tests.
api_init = api_text.split('post("/media/uploads")', 1)[1].split('post("/media/uploads/complete")', 1)[0]
api_complete = api_text.split('post("/media/uploads/complete")', 1)[1].split('post("/media/{mediaId}/reports")', 1)[0]
search_route = api_text.split('get("/search")', 1)[1].split('post("/media/uploads")', 1)[0]
android_api_upload = android_text.split("private fun uploadViaRticpzApi()", 1)[1].split("private fun listCloudMedia()", 1)[0]
android_upload = android_api_upload
checks.update({
    "Search requires authenticated access": "authenticated(call)" in search_route,
    "Search bounds query length and pagination": "query.length !in 2..80" in search_route and "limit !in 1..50" in search_route and "offset !in 0..10_000" in search_route,
    "Search limits results to ready public media": "visibility=eq.public" in search_route and "processing_status=eq.ready" in search_route and "deleted_at=is.null" in search_route,
    "Search uses a fixed allowlisted title/description filter": "title.ilike.*$query*" in search_route and "description.ilike.*$query*" in search_route,
    "Ktor upload initialization requires authenticated identity": "authenticatedIdentity(call)" in api_init,
    "Ktor upload initialization binds object path to Auth UID": '${identity.authUserId}/$mediaId.' in api_init,
    "Ktor upload initialization uses private signed-upload endpoint": "/storage/v1/object/upload/sign/rticpz-private-media/" in api_init,
    "Ktor upload initialization returns a bounded expiry": '"expires_in_seconds", 7200' in api_init,
    "Ktor completion requires authenticated identity": "authenticatedIdentity(call)" in api_complete,
    "Ktor completion confines object path to current Auth UID": 'storageKey.startsWith("${identity.authUserId}/")' in api_complete,
    "Ktor completion rejects nested or traversal object paths": 'storageKey.contains("..")' in api_complete and "storageKey.contains('\\\\')" in api_complete,
    "Ktor completion verifies object exists before metadata insert": '"/storage/v1/object/info/rticpz-private-media/$storageKey", "HEAD"' in api_complete,
    "Ktor completion requires explicit rights confirmation": 'input.opt("rights_confirmed") != true' in api_complete,
    "Ktor completion creates private pending media metadata": '.put("visibility", "private")' in api_complete and '"processing_status", "pending"' in api_complete,
    "Android validates media signature before upload": "verifySelectedMedia(uri)" in android_upload,
    "Android API upload requires a signed-in bearer token": 'setRequestProperty("Authorization","Bearer "+access)' in android_upload,
    "Android upload disables object overwrite": 'setRequestProperty("x-upsert","false")' in android_upload,
    "Android upload writes only to the private media bucket": '/storage/v1/object/upload/sign/rticpz-private-media/' in android_api_upload,
    "Android metadata records explicit rights confirmation": '.put("rights_confirmed",true)' in android_upload,
    "Android private upload calls the Ktor upload-init route": '/v1/media/uploads' in android_api_upload,
    "Android private upload calls the Ktor completion route": '/v1/media/uploads/complete' in android_api_upload,
    "Android private upload requires explicit title and description bounds": 'title.length>120' in android_api_upload and 'description.length>5000' in android_api_upload,
    "Android API request sends the current Supabase bearer token": 'setRequestProperty("Authorization","Bearer "+access)' in android_api_upload,
    "Android API request sends the publishable key, not a service secret": 'setRequestProperty("apikey",clientKey)' in android_api_upload,
    "Android signed upload rejects non-HTTPS URL": '!uploadUrl.startsWith("https://")' in android_api_upload,
    "Android signed upload validates configured Supabase host": 'signedUri.host!=projectUri.host' in android_api_upload,
    "Android signed upload confines URL to private bucket endpoint": '/storage/v1/object/upload/sign/rticpz-private-media/' in android_api_upload,
    "Android streams selected bytes and checks exact size": 'sent!=pickedSize' in android_api_upload,
    "Android uses Supabase signed-upload POST with returned token and no service secret": 'requestMethod="POST"' in android_api_upload and 'upload_token' in android_api_upload and 'token="+encodedUploadToken' in android_api_upload and 'service_role' not in android_api_upload.lower(),
    "Android completion sends rights confirmation": '.put("rights_confirmed",true)' in android_api_upload,
    "Android signed-upload token is URL-encoded before use": 'URLEncoder.encode(uploadToken,"UTF-8")' in android_api_upload,
    "Android signed-upload disables redirects": "instanceFollowRedirects=false" in android_api_upload,
    "Android API base URL fails closed when unset": 'RTICPZ API is not deployed/configured' in android_text,
    "Android API base URL must be HTTPS and a bare origin": 'uri.scheme=="https"' in android_text and 'uri.rawPath.isNullOrEmpty()' in android_text,
    "Android no longer invokes direct Storage upload from the UI": 'touchItem("Upload selected file privately to cloud"){save();uploadViaRticpzApi()}' in android_text,
    "Android API success reads server-created media ID": 'result.optString("media_id")' in android_api_upload,
    "Android cloud upload does not embed a service-role key": "service_role" not in android_text.lower(),
})

failed = [label for label, passed in checks.items() if not passed]
for label, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + label)
if failed:
    raise SystemExit(f"{len(failed)} media contract check(s) failed")
print(f"Private media contract verified: {len(checks)} checks, limit={limit_bytes} bytes.")
