-- RTICPZ security hardening migration 007.
-- Apply after migrations 001-006. Preserve authenticated execution for the RLS helper.
BEGIN;

-- Schema-qualify Supabase auth.uid() because the function uses a restricted search_path.
CREATE OR REPLACE FUNCTION public.rticpz_current_user_id()
RETURNS UUID
LANGUAGE SQL STABLE SECURITY DEFINER
SET search_path = pg_catalog, public
AS $rticpz$ SELECT id FROM public.users WHERE auth_user_id = auth.uid() AND status = 'active' LIMIT 1 $rticpz$;

REVOKE ALL ON FUNCTION public.rticpz_current_user_id() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.rticpz_current_user_id() TO authenticated;

REVOKE ALL ON FUNCTION public.rticpz_handle_auth_user() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION public.rticpz_sync_auth_verification() FROM PUBLIC, anon, authenticated;

ALTER FUNCTION public.rticpz_current_user_id() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_handle_auth_user() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_sync_auth_verification() SET search_path = pg_catalog, public;

COMMIT;
