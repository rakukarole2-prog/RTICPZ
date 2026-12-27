-- Restore safe caller-identity lookup for anonymous public-content RLS policies.
-- The function has no parameters and returns only the caller's own active internal UUID.
-- Anonymous requests have auth.uid() = NULL, so the result is NULL and public-read
-- branches of media/profile/comment policies remain usable.
BEGIN;
CREATE OR REPLACE FUNCTION public.rticpz_current_user_id()
RETURNS UUID
LANGUAGE SQL
STABLE
SECURITY DEFINER
SET search_path = pg_catalog, public
AS $rticpz$
  SELECT u.id
  FROM public.users AS u
  WHERE u.auth_user_id = auth.uid()
    AND u.status = 'active'
  LIMIT 1
$rticpz$;

REVOKE ALL ON FUNCTION public.rticpz_current_user_id() FROM PUBLIC;
REVOKE ALL ON FUNCTION public.rticpz_current_user_id() FROM anon, authenticated;
GRANT EXECUTE ON FUNCTION public.rticpz_current_user_id() TO anon, authenticated;
COMMIT;
