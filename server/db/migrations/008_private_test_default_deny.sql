-- RTICPZ private-test default-deny database surface.
-- Apply after migrations 001-007. All client-facing table access is re-granted explicitly below.
BEGIN;

DO $rticpz$
DECLARE r record;
BEGIN
  FOR r IN
    SELECT schemaname, tablename
    FROM pg_tables
    WHERE schemaname='public'
  LOOP
    EXECUTE format('ALTER TABLE %I.%I ENABLE ROW LEVEL SECURITY', r.schemaname, r.tablename);
  END LOOP;
END
$rticpz$;

REVOKE ALL PRIVILEGES ON ALL TABLES IN SCHEMA public FROM PUBLIC, anon, authenticated;
REVOKE ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC, anon, authenticated;

GRANT USAGE ON SCHEMA public TO authenticated;

-- Restore only the minimum private-test operations needed by the Android cloud screen.
GRANT SELECT ON public.users TO authenticated;
GRANT UPDATE (username) ON public.users TO authenticated;

GRANT SELECT ON public.profiles TO authenticated;
GRANT INSERT (user_id,display_name,bio,visibility,discoverable,links,creator_mode,creator_badge_visible,updated_at) ON public.profiles TO authenticated;
GRANT UPDATE (display_name,bio,visibility,discoverable,links,creator_mode,creator_badge_visible,updated_at) ON public.profiles TO authenticated;

GRANT SELECT ON public.user_settings TO authenticated;
GRANT INSERT (user_id,language,theme,text_scale,reduce_motion,high_contrast,data_saver,autoplay,playback_speed,captions_default,download_wifi_only,notification_preferences,privacy_preferences,updated_at) ON public.user_settings TO authenticated;
GRANT UPDATE (language,theme,text_scale,reduce_motion,high_contrast,data_saver,autoplay,playback_speed,captions_default,download_wifi_only,notification_preferences,privacy_preferences,updated_at) ON public.user_settings TO authenticated;

GRANT SELECT ON public.media TO authenticated;
GRANT INSERT (owner_id,media_type,storage_key,original_filename,mime_type,size_bytes,title,description,category,tags,language,thumbnail_storage_key,subtitle_storage_key,visibility,audience,age_restriction,comments_enabled,sharing_enabled,remix_enabled,ai_generated_label) ON public.media TO authenticated;
GRANT UPDATE (title,description,category,tags,language,visibility,comments_enabled,sharing_enabled,remix_enabled,ai_generated_label,updated_at,deleted_at) ON public.media TO authenticated;
REVOKE INSERT (rights_confirmed) ON public.media FROM authenticated;
REVOKE UPDATE (rights_confirmed,processing_status,published_at) ON public.media FROM authenticated;

GRANT SELECT ON public.reactions, public.relationships, public.user_blocks, public.comments TO authenticated;
GRANT INSERT (user_id,media_id,reaction_type) ON public.reactions TO authenticated;
GRANT DELETE ON public.reactions TO authenticated;
GRANT INSERT (actor_id,target_id,relationship_type) ON public.relationships TO authenticated;
GRANT DELETE ON public.relationships TO authenticated;
GRANT INSERT (blocker_id,blocked_id) ON public.user_blocks TO authenticated;
GRANT DELETE ON public.user_blocks TO authenticated;
GRANT INSERT (media_id,author_id,parent_id,body) ON public.comments TO authenticated;
GRANT UPDATE (body,updated_at) ON public.comments TO authenticated;
GRANT DELETE ON public.comments TO authenticated;

GRANT SELECT ON public.reports TO authenticated;
GRANT INSERT (reporter_id,target_user_id,media_id,comment_id,reason,details) ON public.reports TO authenticated;
GRANT SELECT ON public.notifications TO authenticated;
GRANT UPDATE (read_at) ON public.notifications TO authenticated;
GRANT SELECT ON public.notification_devices TO authenticated;
GRANT INSERT (user_id,provider,token_hash,device_label,enabled) ON public.notification_devices TO authenticated;
GRANT UPDATE (enabled,last_seen_at) ON public.notification_devices TO authenticated;
GRANT DELETE ON public.notification_devices TO authenticated;

GRANT SELECT ON public.creator_daily_metrics, public.creator_eligibility, public.financial_ledger, public.payout_profiles TO authenticated;

-- admin_roles, audit_log, appeals, moderation_actions and ad_campaigns intentionally
-- have no client grants or client policies during the owner-only test phase.
COMMIT;
