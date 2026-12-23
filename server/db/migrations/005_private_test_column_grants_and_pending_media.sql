-- Tighten Supabase client privileges after migrations 001–004.
-- Supabase PostgREST typically exposes public tables to anon/authenticated; revoke broad writes and grant explicit column access.
REVOKE INSERT, UPDATE, DELETE ON public.users FROM anon, authenticated;
GRANT SELECT ON public.users TO authenticated;
GRANT UPDATE (username) ON public.users TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.profiles FROM anon, authenticated;
GRANT SELECT ON public.profiles TO authenticated;
GRANT INSERT (user_id,display_name,bio,visibility,discoverable,links,creator_mode,creator_badge_visible,updated_at) ON public.profiles TO authenticated;
GRANT UPDATE (display_name,bio,visibility,discoverable,links,creator_mode,creator_badge_visible,updated_at) ON public.profiles TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.user_settings FROM anon, authenticated;
GRANT SELECT ON public.user_settings TO authenticated;
GRANT INSERT (user_id,language,theme,text_scale,reduce_motion,high_contrast,data_saver,autoplay,playback_speed,captions_default,download_wifi_only,notification_preferences,privacy_preferences,updated_at) ON public.user_settings TO authenticated;
GRANT UPDATE (language,theme,text_scale,reduce_motion,high_contrast,data_saver,autoplay,playback_speed,captions_default,download_wifi_only,notification_preferences,privacy_preferences,updated_at) ON public.user_settings TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.media FROM anon, authenticated;
GRANT SELECT ON public.media TO authenticated;
GRANT INSERT (owner_id,media_type,storage_key,original_filename,mime_type,size_bytes,title,description,category,tags,language,thumbnail_storage_key,subtitle_storage_key,visibility,audience,age_restriction,comments_enabled,sharing_enabled,remix_enabled,ai_generated_label,rights_confirmed) ON public.media TO authenticated;
GRANT UPDATE (title,description,category,tags,language,visibility,comments_enabled,sharing_enabled,remix_enabled,ai_generated_label,rights_confirmed,updated_at,deleted_at) ON public.media TO authenticated;

-- Client can only read/write own reaction rows and read their own report status.
REVOKE INSERT, UPDATE, DELETE ON public.reactions FROM anon, authenticated;
GRANT SELECT ON public.reactions TO authenticated;
GRANT INSERT (user_id,media_id,reaction_type) ON public.reactions TO authenticated;
GRANT DELETE ON public.reactions TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.relationships FROM anon, authenticated;
GRANT SELECT ON public.relationships TO authenticated;
GRANT INSERT (actor_id,target_id,relationship_type) ON public.relationships TO authenticated;
GRANT DELETE ON public.relationships TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.user_blocks FROM anon, authenticated;
GRANT SELECT ON public.user_blocks TO authenticated;
GRANT INSERT (blocker_id,blocked_id) ON public.user_blocks TO authenticated;
GRANT DELETE ON public.user_blocks TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.comments FROM anon, authenticated;
GRANT SELECT ON public.comments TO authenticated;
GRANT INSERT (media_id,author_id,parent_id,body) ON public.comments TO authenticated;
GRANT UPDATE (body,updated_at) ON public.comments TO authenticated;
GRANT DELETE ON public.comments TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.reports FROM anon, authenticated;
GRANT SELECT ON public.reports TO authenticated;
GRANT INSERT (reporter_id,target_user_id,media_id,comment_id,reason,details) ON public.reports TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.notifications FROM anon, authenticated;
GRANT SELECT ON public.notifications TO authenticated;
GRANT UPDATE (read_at) ON public.notifications TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.notification_devices FROM anon, authenticated;
GRANT SELECT ON public.notification_devices TO authenticated;
GRANT INSERT (user_id,provider,token_hash,device_label,enabled) ON public.notification_devices TO authenticated;
GRANT UPDATE (enabled,last_seen_at) ON public.notification_devices TO authenticated;
GRANT DELETE ON public.notification_devices TO authenticated;

REVOKE INSERT, UPDATE, DELETE ON public.creator_daily_metrics, public.creator_eligibility, public.financial_ledger, public.payout_profiles FROM anon, authenticated;
GRANT SELECT ON public.creator_daily_metrics, public.creator_eligibility, public.financial_ledger, public.payout_profiles TO authenticated;

-- Uploaded media begins pending and remains owner-readable under policy 002.
ALTER TABLE public.media ALTER COLUMN processing_status SET DEFAULT 'pending';
DROP POLICY IF EXISTS media_select_visible ON public.media;
CREATE POLICY media_select_visible ON public.media FOR SELECT USING (
 deleted_at IS NULL AND (
   owner_id=rticpz_current_user_id() OR
   (processing_status='ready' AND visibility='public')
 )
);
-- Client cannot promote content to ready, set review decisions, or grant itself a creator payout.
