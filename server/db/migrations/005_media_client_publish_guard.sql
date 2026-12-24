-- RTICPZ migration 005: keep client media uploads private and moderation-controlled.
-- Apply after migrations 001-004. Public publication/status changes must be server-controlled.
BEGIN;
DROP POLICY IF EXISTS media_update_self ON public.media;
DROP POLICY IF EXISTS media_insert_self ON public.media;
CREATE POLICY media_insert_self ON public.media FOR INSERT TO authenticated WITH CHECK (owner_id = rticpz_current_user_id() AND visibility = 'private' AND processing_status = 'pending' AND published_at IS NULL AND deleted_at IS NULL);
CREATE POLICY media_update_self ON public.media FOR UPDATE TO authenticated USING (owner_id = rticpz_current_user_id() AND visibility = 'private' AND processing_status IN ('pending','failed') AND deleted_at IS NULL) WITH CHECK (owner_id = rticpz_current_user_id() AND visibility = 'private' AND processing_status IN ('pending','failed') AND published_at IS NULL AND deleted_at IS NULL);
REVOKE INSERT, UPDATE ON TABLE public.media FROM anon, authenticated;
GRANT INSERT (owner_id, storage_key, original_filename, mime_type, size_bytes, title, description, category, tags, language, thumbnail_storage_key, subtitle_storage_key, visibility, audience, age_restriction, comments_enabled, sharing_enabled, remix_enabled, ai_generated_label, rights_confirmed, processing_status) ON TABLE public.media TO authenticated;
GRANT UPDATE (title, description, category, tags, language, comments_enabled, sharing_enabled, remix_enabled, ai_generated_label, rights_confirmed) ON TABLE public.media TO authenticated;
-- Client cannot set public/unlisted visibility, ready status, publication/deletion timestamps or change ownership/storage identity after upload.
COMMIT;
