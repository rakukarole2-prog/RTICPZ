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
    "Android streaming loop enforces 100 MiB": "streamedBytes>100L*1024*1024" in android_text,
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
failed = [label for label, passed in checks.items() if not passed]
for label, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + label)
if failed:
    raise SystemExit(f"{len(failed)} media contract check(s) failed")
print(f"Private media contract verified: {len(checks)} checks, limit={limit_bytes} bytes.")
