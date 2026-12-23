-- RTICPZ private-test hardening for Supabase/PostgreSQL.
-- Apply only after migration 001. Never use service-role credentials in Android.
ALTER TABLE users ADD COLUMN IF NOT EXISTS auth_user_id UUID UNIQUE REFERENCES auth.users(id) ON DELETE CASCADE;

CREATE OR REPLACE FUNCTION rticpz_current_user_id() RETURNS UUID
LANGUAGE SQL STABLE SECURITY DEFINER SET search_path = public
AS $$ SELECT id FROM users WHERE auth_user_id = auth.uid() AND status = 'active' LIMIT 1 $$;

ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE media ENABLE ROW LEVEL SECURITY;
ALTER TABLE relationships ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_blocks ENABLE ROW LEVEL SECURITY;
ALTER TABLE comments ENABLE ROW LEVEL SECURITY;
ALTER TABLE reactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE media_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification_devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE creator_daily_metrics ENABLE ROW LEVEL SECURITY;
ALTER TABLE creator_eligibility ENABLE ROW LEVEL SECURITY;
ALTER TABLE financial_ledger ENABLE ROW LEVEL SECURITY;
ALTER TABLE payout_profiles ENABLE ROW LEVEL SECURITY;

-- Account: users may read/update only their own mapped row; never change status/roles from client.
DROP POLICY IF EXISTS users_select_self ON users;
CREATE POLICY users_select_self ON users FOR SELECT USING (auth_user_id = auth.uid());
DROP POLICY IF EXISTS users_update_self ON users;
CREATE POLICY users_update_self ON users FOR UPDATE USING (auth_user_id = auth.uid()) WITH CHECK (auth_user_id = auth.uid());

DROP POLICY IF EXISTS profiles_select_visible ON profiles;
CREATE POLICY profiles_select_visible ON profiles FOR SELECT USING (
  visibility = 'public' OR user_id = rticpz_current_user_id()
);
DROP POLICY IF EXISTS profiles_update_self ON profiles;
CREATE POLICY profiles_update_self ON profiles FOR UPDATE USING (user_id = rticpz_current_user_id()) WITH CHECK (user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS profiles_insert_self ON profiles;
CREATE POLICY profiles_insert_self ON profiles FOR INSERT WITH CHECK (user_id = rticpz_current_user_id());

DROP POLICY IF EXISTS settings_self ON user_settings;
CREATE POLICY settings_self ON user_settings FOR ALL USING (user_id = rticpz_current_user_id()) WITH CHECK (user_id = rticpz_current_user_id());

DROP POLICY IF EXISTS media_select_visible ON media;
CREATE POLICY media_select_visible ON media FOR SELECT USING (
  deleted_at IS NULL AND processing_status = 'ready' AND
  (visibility = 'public' OR owner_id = rticpz_current_user_id())
);
DROP POLICY IF EXISTS media_insert_self ON media;
CREATE POLICY media_insert_self ON media FOR INSERT WITH CHECK (owner_id = rticpz_current_user_id() AND visibility = 'private');
DROP POLICY IF EXISTS media_update_self ON media;
CREATE POLICY media_update_self ON media FOR UPDATE USING (owner_id = rticpz_current_user_id()) WITH CHECK (owner_id = rticpz_current_user_id());
DROP POLICY IF EXISTS media_delete_self ON media;
CREATE POLICY media_delete_self ON media FOR DELETE USING (owner_id = rticpz_current_user_id());

DROP POLICY IF EXISTS relationships_actor ON relationships;
CREATE POLICY relationships_actor ON relationships FOR ALL USING (actor_id = rticpz_current_user_id()) WITH CHECK (actor_id = rticpz_current_user_id());
DROP POLICY IF EXISTS blocks_actor ON user_blocks;
CREATE POLICY blocks_actor ON user_blocks FOR ALL USING (blocker_id = rticpz_current_user_id()) WITH CHECK (blocker_id = rticpz_current_user_id());

DROP POLICY IF EXISTS comments_read_visible ON comments;
CREATE POLICY comments_read_visible ON comments FOR SELECT USING (
  status = 'visible' AND EXISTS (SELECT 1 FROM media m WHERE m.id = media_id AND m.processing_status='ready' AND m.visibility='public' AND m.deleted_at IS NULL)
  OR author_id = rticpz_current_user_id()
);
DROP POLICY IF EXISTS comments_insert_self ON comments;
CREATE POLICY comments_insert_self ON comments FOR INSERT WITH CHECK (
  author_id = rticpz_current_user_id() AND status = 'visible' AND EXISTS (
    SELECT 1 FROM media m WHERE m.id = media_id AND m.comments_enabled AND m.visibility='public' AND m.processing_status='ready' AND m.deleted_at IS NULL
  )
);
DROP POLICY IF EXISTS comments_delete_self ON comments;
CREATE POLICY comments_delete_self ON comments FOR DELETE USING (author_id = rticpz_current_user_id());

DROP POLICY IF EXISTS reactions_self ON reactions;
CREATE POLICY reactions_self ON reactions FOR ALL USING (user_id = rticpz_current_user_id()) WITH CHECK (user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS events_self ON media_events;
CREATE POLICY events_self ON media_events FOR ALL USING (viewer_id = rticpz_current_user_id()) WITH CHECK (viewer_id = rticpz_current_user_id());
DROP POLICY IF EXISTS reports_self ON reports;
CREATE POLICY reports_self ON reports FOR INSERT WITH CHECK (reporter_id = rticpz_current_user_id());
CREATE POLICY reports_read_self ON reports FOR SELECT USING (reporter_id = rticpz_current_user_id());
DROP POLICY IF EXISTS notifications_self ON notifications;
CREATE POLICY notifications_self ON notifications FOR SELECT USING (user_id = rticpz_current_user_id());
CREATE POLICY notifications_update_self ON notifications FOR UPDATE USING (user_id = rticpz_current_user_id()) WITH CHECK (user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS devices_self ON notification_devices;
CREATE POLICY devices_self ON notification_devices FOR ALL USING (user_id = rticpz_current_user_id()) WITH CHECK (user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS metrics_self ON creator_daily_metrics;
CREATE POLICY metrics_self ON creator_daily_metrics FOR SELECT USING (creator_id = rticpz_current_user_id());
DROP POLICY IF EXISTS eligibility_self ON creator_eligibility;
CREATE POLICY eligibility_self ON creator_eligibility FOR SELECT USING (user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS ledger_self ON financial_ledger;
CREATE POLICY ledger_self ON financial_ledger FOR SELECT USING (account_user_id = rticpz_current_user_id());
DROP POLICY IF EXISTS payout_self ON payout_profiles;
CREATE POLICY payout_self ON payout_profiles FOR SELECT USING (user_id = rticpz_current_user_id());

-- No client policy is granted for moderation, audit, ad campaign, or payout writes.
-- Keep privileged service credentials server-side only. Review policies before public launch.
