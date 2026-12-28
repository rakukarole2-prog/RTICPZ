-- Move the RLS identity helper out of the exposed public RPC schema.
-- RLS policies keep the function dependency by OID after ALTER FUNCTION SET SCHEMA.
-- The private schema must remain absent from Supabase exposed API schemas.
BEGIN;

ALTER FUNCTION public.rticpz_current_user_id() SET SCHEMA private;

REVOKE ALL ON FUNCTION private.rticpz_current_user_id() FROM PUBLIC;
REVOKE ALL ON FUNCTION private.rticpz_current_user_id() FROM anon, authenticated;
GRANT USAGE ON SCHEMA private TO anon, authenticated;
GRANT EXECUTE ON FUNCTION private.rticpz_current_user_id() TO anon, authenticated;

ALTER FUNCTION private.rticpz_current_user_id()
  SET search_path = pg_catalog, public;

COMMIT;
