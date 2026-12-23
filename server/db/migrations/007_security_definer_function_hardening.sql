-- RTICPZ security hardening migration 007.
-- Apply after migrations 001-006. The RLS identity helper MUST remain executable
-- by authenticated because PostgreSQL evaluates it while enforcing owner-scoped RLS.
BEGIN;

-- Recreate the helper with schema-qualified references: a locked search_path must
-- not make auth.uid() unresolvable or permit object-shadowing.
CREATE OR REPLACE FUNCTION public.rticpz_current_user_id()
RETURNS UUID
LANGUAGE SQL STABLE SECURITY DEFINER
SET search_path = pg_catalog, public
AS $ SELECT id FROM public.users WHERE auth_user_id = auth.uid() AND status = 'active' LIMIT 1 $;

REVOKE ALL ON FUNCTION public.rticpz_current_user_id() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.rticpz_current_user_id() TO authenticated;

-- Trigger functions are invoked by PostgreSQL triggers and must not be callable
-- directly by anonymous or authenticated API clients.
REVOKE ALL ON FUNCTION public.rticpz_handle_auth_user() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION public.rticpz_sync_auth_verification() FROM PUBLIC, anon, authenticated;

ALTER FUNCTION public.rticpz_current_user_id() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_current_user_id() STABLE;
ALTER FUNCTION public.rticpz_handle_auth_user() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_sync_auth_verification() SET search_path = pg_catalog, public;

COMMIT;
