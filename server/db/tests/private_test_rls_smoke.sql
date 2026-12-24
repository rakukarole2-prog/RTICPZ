-- Two-user RLS isolation smoke test for the owner-only Supabase fixture.
-- Run after migrations 001-008 as the database owner.
INSERT INTO auth.users(id,email,email_confirmed_at)
VALUES
 ('11111111-1111-4111-8111-111111111111','owner-one@example.invalid',now()),
 ('22222222-2222-4222-8222-222222222222','owner-two@example.invalid',now());

SELECT set_config('rticpz.test.owner_two_internal_id', (SELECT id::text FROM public.users WHERE auth_user_id='22222222-2222-4222-8222-222222222222'), false);

SET ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-4111-8111-111111111111',false);

DO $rticpz$
DECLARE
  n integer;
  affected integer;
BEGIN
  SELECT count(id) INTO n FROM public.users;
  IF n <> 1 THEN RAISE EXCEPTION 'RLS leak: owner one sees % user rows, expected exactly 1', n; END IF;

  SELECT count(*) INTO n FROM public.user_settings;
  IF n <> 1 THEN RAISE EXCEPTION 'RLS leak: owner one sees % settings rows, expected exactly 1', n; END IF;

  BEGIN
    INSERT INTO public.profiles(user_id,display_name)
    VALUES (current_setting('rticpz.test.owner_two_internal_id')::uuid,'Cross-account write attempt');
    GET DIAGNOSTICS affected = ROW_COUNT;
  EXCEPTION WHEN insufficient_privilege THEN
    affected := -1; -- Expected: RLS WITH CHECK rejects a known other-account ID.
  END;
  IF affected <> -1 THEN
    RAISE EXCEPTION 'RLS failure: cross-account profile insert was not rejected (row count %)', affected;
  END IF;

  IF has_table_privilege(current_user,'public.audit_log','SELECT')
     OR has_table_privilege(current_user,'public.admin_roles','SELECT') THEN
    RAISE EXCEPTION 'RLS failure: client can read admin/audit data';
  END IF;
END
$rticpz$;

RESET ROLE;
