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

  -- Refresh-token hashes and revocation state are server-only. The client must
  -- have no table privileges and no permissive RLS policy on user_sessions.
  IF has_table_privilege(current_user,'public.user_sessions','SELECT')
     OR has_table_privilege(current_user,'public.user_sessions','INSERT')
     OR has_table_privilege(current_user,'public.user_sessions','UPDATE')
     OR has_table_privilege(current_user,'public.user_sessions','DELETE') THEN
    RAISE EXCEPTION 'Session security failure: authenticated client has user_sessions privileges';
  END IF;
  IF EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='public' AND tablename='user_sessions'
  ) THEN
    RAISE EXCEPTION 'Session security failure: user_sessions must remain default-deny for clients';
  END IF;

  -- Rights confirmation is required for owner-only private media inserts.
  BEGIN
    INSERT INTO public.media(
      owner_id, media_type, storage_key, mime_type, size_bytes, title,
      visibility, rights_confirmed
    ) VALUES (
      (SELECT id FROM public.users WHERE auth_user_id='11111111-1111-4111-8111-111111111111'),
      'video', '11111111-1111-4111-8111-111111111111/ci-no-rights.mp4',
      'video/mp4', 1024, 'CI media without rights', 'private', false
    );
    RAISE EXCEPTION 'Rights gate failure: upload without rights confirmation was accepted';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL; -- Expected: RLS rejects unconfirmed media.
  END;

  INSERT INTO public.media(
    owner_id, media_type, storage_key, mime_type, size_bytes, title,
    visibility, rights_confirmed
  ) VALUES (
    (SELECT id FROM public.users WHERE auth_user_id='11111111-1111-4111-8111-111111111111'),
    'video', '11111111-1111-4111-8111-111111111111/ci-rights-confirmed.mp4',
    'video/mp4', 1024, 'CI confirmed private media', 'private', true
  );

  SELECT count(*) INTO n FROM public.media
  WHERE storage_key='11111111-1111-4111-8111-111111111111/ci-rights-confirmed.mp4';
  IF n <> 1 THEN
    RAISE EXCEPTION 'Rights gate failure: confirmed private media row was not inserted';
  END IF;

END
$rticpz$;

-- Simulate the trusted media-processing worker. The authenticated client must
-- not receive UPDATE permission on media merely to change processing state.
RESET ROLE;
UPDATE public.media
SET visibility='public', processing_status='ready'
WHERE storage_key='11111111-1111-4111-8111-111111111111/ci-rights-confirmed.mp4';

-- Re-enter the authenticated client role to verify comment ownership policies.
SET ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','11111111-1111-4111-8111-111111111111',false);

DO $rticpz$
DECLARE
  n integer;
BEGIN
  -- Owner one creates a comment on their own media.
  INSERT INTO public.comments(media_id,author_id,body)
  SELECT m.id, u.id, 'CI owner-only comment'
  FROM public.media m
  JOIN public.users u ON u.auth_user_id='11111111-1111-4111-8111-111111111111'
  WHERE m.storage_key='11111111-1111-4111-8111-111111111111/ci-rights-confirmed.mp4';

  -- Owner two must not be able to delete owner one's comment.
  PERFORM set_config('request.jwt.claim.sub','22222222-2222-4222-8222-222222222222',false);
  DELETE FROM public.comments WHERE body='CI owner-only comment';
  SELECT count(*) INTO n FROM public.comments WHERE body='CI owner-only comment';
  IF n <> 1 THEN
    RAISE EXCEPTION 'RLS failure: another account deleted owner one comment';
  END IF;

  -- The author can delete their own comment.
  PERFORM set_config('request.jwt.claim.sub','11111111-1111-4111-8111-111111111111',false);
  DELETE FROM public.comments WHERE body='CI owner-only comment';
  SELECT count(*) INTO n FROM public.comments WHERE body='CI owner-only comment';
  IF n <> 0 THEN
    RAISE EXCEPTION 'RLS failure: comment author could not delete own comment';
  END IF;
END
$rticpz$;

RESET ROLE;
