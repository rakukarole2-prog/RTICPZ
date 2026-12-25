-- RTICPZ 019: restrict both private media buckets to supported media types.
-- The app uses the private bucket; the legacy bucket remains private and constrained.
UPDATE storage.buckets
SET public = false,
    file_size_limit = 104857600,
    allowed_mime_types = ARRAY[
      'video/mp4','video/webm','video/quicktime','video/3gpp',
      'image/jpeg','image/png','image/webp','image/heic','image/heif',
      'audio/mpeg','audio/mp4','audio/aac','audio/wav','audio/x-wav',
      'audio/ogg','audio/flac'
    ]
WHERE id IN ('rticpz-private-media','rticpz-media');

DO $$
BEGIN
  IF (SELECT count(*) FROM storage.buckets
      WHERE id IN ('rticpz-private-media','rticpz-media')
        AND public = false
        AND file_size_limit = 104857600
        AND allowed_mime_types IS NOT NULL) <> 2 THEN
    RAISE EXCEPTION 'Expected both RTICPZ private media buckets to exist and remain private';
  END IF;
END $$;
