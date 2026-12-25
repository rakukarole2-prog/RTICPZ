-- RTICPZ migration 017: narrow private media Storage MIME allowlist.
-- Additive live-safe change: updates the existing private bucket config only.
-- Does not change object visibility or existing object policies.
UPDATE storage.buckets
SET public = false,
    file_size_limit = 104857600,
    allowed_mime_types = ARRAY[
      'video/mp4','video/webm','video/quicktime','video/3gpp',
      'image/jpeg','image/png','image/webp','image/heic','image/heif',
      'audio/mpeg','audio/mp4','audio/aac','audio/wav','audio/x-wav',
      'audio/ogg','audio/flac'
    ]
WHERE id = 'rticpz-private-media';

-- Fail the migration if the expected bucket was not provisioned by migration 004.
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM storage.buckets
    WHERE id = 'rticpz-private-media'
      AND public = false
      AND file_size_limit = 104857600
      AND allowed_mime_types IS NOT NULL
  ) THEN
    RAISE EXCEPTION 'RTICPZ private media bucket missing or configuration invalid; review migration 004 before applying 017';
  END IF;
END $$;
