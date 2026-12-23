-- RTICPZ security hardening migration 007.
-- Apply after migrations 001-006 on a fresh or existing private-test database.
-- Keep helper functions out of client-executable schemas where possible; pin search_path
-- and remove PUBLIC execution from every SECURITY DEFINER function used by the app.
BEGIN;

DO $$
DECLARE r record;
BEGIN
  FOR r IN
    SELECT n.nspname AS schema_name, p.proname AS function_name,
           pg_get_function_identity_arguments(p.oid) AS identity_args
    FROM pg_proc p
    JOIN pg_namespace n ON n.oid = p.pronamespace
    WHERE n.nspname = 'public'
      AND p.prosecdef = true
      AND p.proname IN (
        'rticpz_current_user_id',
        'rticpz_handle_auth_user',
        'rticpz_sync_auth_verification'
      )
  LOOP
    EXECUTE format('REVOKE ALL ON FUNCTION %I.%I(%s) FROM PUBLIC',
      r.schema_name, r.function_name, r.identity_args);
    EXECUTE format('REVOKE ALL ON FUNCTION %I.%I(%s) FROM anon, authenticated',
      r.schema_name, r.function_name, r.identity_args);
  END LOOP;
END $$;

-- The identity lookup is used by RLS policies and is safe only as a narrowly scoped,
-- read-only helper. Its owner must remain a trusted migration/database owner.
ALTER FUNCTION public.rticpz_current_user_id() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_current_user_id() STABLE;

-- Trigger functions are invoked by their triggers, not directly by client roles.
ALTER FUNCTION public.rticpz_handle_auth_user() SET search_path = pg_catalog, public;
ALTER FUNCTION public.rticpz_sync_auth_verification() SET search_path = pg_catalog, public;

COMMIT;
