-- Restore the least-privilege private media insert path used by the Android owner-test client.
-- This is a new migration; it does not rewrite or replay live migrations 001-015.
-- Uploads must stay private and must carry an explicit rights attestation.

REVOKE INSERT ON public.media FROM anon, authenticated;
GRANT INSERT (
  owner_id, media_type, storage_key, original_filename, mime_type,
  size_bytes, title, description, visibility, rights_confirmed
) ON public.media TO authenticated;

DROP POLICY IF EXISTS media_insert_self ON public.media;
CREATE POLICY media_insert_self ON public.media
FOR INSERT TO authenticated
WITH CHECK (
  owner_id = rticpz_current_user_id()
  AND visibility = 'private'
  AND rights_confirmed IS TRUE
);

