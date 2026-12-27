BEGIN;
-- This helper only reads the caller's own users row; use invoker rights to remove exposed SECURITY DEFINER RPC.
ALTER FUNCTION public.rticpz_current_user_id() SECURITY INVOKER;
GRANT SELECT (status) ON public.users TO authenticated;
REVOKE ALL ON FUNCTION public.rticpz_current_user_id() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.rticpz_current_user_id() TO authenticated;

-- Avoid per-row auth.uid() calls in the two account policies.
DROP POLICY IF EXISTS users_select_self ON public.users;
CREATE POLICY users_select_self ON public.users
FOR SELECT TO authenticated
USING (auth_user_id = (select auth.uid()));
DROP POLICY IF EXISTS users_update_self ON public.users;
CREATE POLICY users_update_self ON public.users
FOR UPDATE TO authenticated
USING (auth_user_id = (select auth.uid()))
WITH CHECK (auth_user_id = (select auth.uid()));
COMMIT;
