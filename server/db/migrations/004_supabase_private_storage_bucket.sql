-- Private-only RTICPZ owner test media bucket. Apply after 001–003.
-- Supabase Storage objects are private; no public URL or public read policy.
INSERT INTO storage.buckets (id,name,public,file_size_limit,allowed_mime_types)
VALUES ('rticpz-private-media','rticpz-private-media',false,104857600,
 ARRAY['video/mp4','video/webm','video/quicktime','video/3gpp','image/jpeg','image/png','image/webp','image/heic','image/heif','audio/mpeg','audio/mp4','audio/aac','audio/wav','audio/x-wav','audio/ogg','audio/flac'])
ON CONFLICT (id) DO UPDATE SET public=false,file_size_limit=104857600,
 allowed_mime_types=ARRAY['video/mp4','video/webm','video/quicktime','video/3gpp','image/jpeg','image/png','image/webp','image/heic','image/heif','audio/mpeg','audio/mp4','audio/aac','audio/wav','audio/x-wav','audio/ogg','audio/flac'];

ALTER TABLE storage.objects ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS rticpz_private_media_insert_owner ON storage.objects;
CREATE POLICY rticpz_private_media_insert_owner ON storage.objects
FOR INSERT TO authenticated
WITH CHECK (bucket_id='rticpz-private-media' AND (storage.foldername(name))[1]=auth.uid()::text);
DROP POLICY IF EXISTS rticpz_private_media_select_owner ON storage.objects;
CREATE POLICY rticpz_private_media_select_owner ON storage.objects
FOR SELECT TO authenticated
USING (bucket_id='rticpz-private-media' AND (storage.foldername(name))[1]=auth.uid()::text);
DROP POLICY IF EXISTS rticpz_private_media_delete_owner ON storage.objects;
CREATE POLICY rticpz_private_media_delete_owner ON storage.objects
FOR DELETE TO authenticated
USING (bucket_id='rticpz-private-media' AND (storage.foldername(name))[1]=auth.uid()::text);
-- No public access and no client-side update/upsert policy. Test access with a second account before trusting.
