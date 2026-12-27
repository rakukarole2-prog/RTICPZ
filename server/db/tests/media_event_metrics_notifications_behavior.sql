-- Behavioral tests for migration 021, using only disposable CI fixture rows.
-- Run after private_test_rls_smoke.sql has created two active users and one public ready media row.
-- This test never connects to the live Supabase project.

SELECT set_config(
  'rticpz.test.media_id',
  (SELECT id::text FROM public.media
   WHERE storage_key='11111111-1111-4111-8111-111111111111/ci-rights-confirmed.mp4'),
  false
);
SELECT set_config(
  'rticpz.test.owner_one_id',
  (SELECT id::text FROM public.users
   WHERE auth_user_id='11111111-1111-4111-8111-111111111111'),
  false
);
SELECT set_config(
  'rticpz.test.owner_two_id',
  (SELECT id::text FROM public.users
   WHERE auth_user_id='22222222-2222-4222-8222-222222222222'),
  false
);

DO $fixture$
BEGIN
  IF current_setting('rticpz.test.media_id', true) IS NULL
     OR current_setting('rticpz.test.owner_one_id', true) IS NULL
     OR current_setting('rticpz.test.owner_two_id', true) IS NULL THEN
    RAISE EXCEPTION 'Migration 021 behavior fixture is incomplete';
  END IF;
END
$fixture$;

-- Viewer two records real client-shaped event inserts and creator interactions.
SET ROLE authenticated;
SELECT set_config('request.jwt.claim.sub','22222222-2222-4222-8222-222222222222',false);

INSERT INTO public.media_events(media_id,viewer_id,event_type,watch_seconds)
VALUES
  (current_setting('rticpz.test.media_id')::uuid,current_setting('rticpz.test.owner_two_id')::uuid,'play_start',0),
  (current_setting('rticpz.test.media_id')::uuid,current_setting('rticpz.test.owner_two_id')::uuid,'watch_progress',37),
  (current_setting('rticpz.test.media_id')::uuid,current_setting('rticpz.test.owner_two_id')::uuid,'complete',0),
  (current_setting('rticpz.test.media_id')::uuid,current_setting('rticpz.test.owner_two_id')::uuid,'share',0);

INSERT INTO public.comments(media_id,author_id,body)
VALUES (
  current_setting('rticpz.test.media_id')::uuid,
  current_setting('rticpz.test.owner_two_id')::uuid,
  'CI migration 021 behavior comment'
);

INSERT INTO public.reactions(user_id,media_id,reaction_type)
VALUES
  (current_setting('rticpz.test.owner_two_id')::uuid,current_setting('rticpz.test.media_id')::uuid,'boom'),
  (current_setting('rticpz.test.owner_two_id')::uuid,current_setting('rticpz.test.media_id')::uuid,'boomer');

-- A creator reacting to their own media must not create a notification or inflate creator engagement metrics.
SELECT set_config('request.jwt.claim.sub','11111111-1111-4111-8111-111111111111',false);
INSERT INTO public.reactions(user_id,media_id,reaction_type)
VALUES
  (current_setting('rticpz.test.owner_one_id')::uuid,current_setting('rticpz.test.media_id')::uuid,'boom');

-- Viewer two cannot read creator one's metrics or notifications.
SELECT set_config('request.jwt.claim.sub','22222222-2222-4222-8222-222222222222',false);
DO $viewer_isolation$
DECLARE n integer;
BEGIN
  SELECT count(*) INTO n FROM public.creator_daily_metrics
   WHERE creator_id=current_setting('rticpz.test.owner_one_id')::uuid;
  IF n <> 0 THEN
    RAISE EXCEPTION 'Metrics RLS leak: viewer two can read creator one metrics';
  END IF;
  SELECT count(*) INTO n FROM public.notifications
   WHERE user_id=current_setting('rticpz.test.owner_one_id')::uuid;
  IF n <> 0 THEN
    RAISE EXCEPTION 'Notification RLS leak: viewer two can read creator one notifications';
  END IF;
END
$viewer_isolation$;

-- Creator one sees exactly the expected aggregation and three activity notifications.
SELECT set_config('request.jwt.claim.sub','11111111-1111-4111-8111-111111111111',false);
DO $creator_assertions$
DECLARE
  metric public.creator_daily_metrics%ROWTYPE;
  n integer;
BEGIN
  SELECT * INTO metric
    FROM public.creator_daily_metrics
   WHERE creator_id=current_setting('rticpz.test.owner_one_id')::uuid
     AND media_id=current_setting('rticpz.test.media_id')::uuid
     AND metric_date=(now() AT TIME ZONE 'UTC')::date;

  IF NOT FOUND THEN
    RAISE EXCEPTION 'Media event trigger did not create creator metrics';
  END IF;
  IF metric.views <> 1 OR metric.watch_seconds <> 37 OR metric.completions <> 1 THEN
    RAISE EXCEPTION 'Unexpected event metrics: views %, watch_seconds %, completions %',
      metric.views, metric.watch_seconds, metric.completions;
  END IF;
  IF metric.booms <> 1 OR metric.boomers <> 1 OR metric.comments <> 1 THEN
    RAISE EXCEPTION 'Unexpected engagement metrics: booms %, boomers %, comments %',
      metric.booms, metric.boomers, metric.comments;
  END IF;

  SELECT count(*) INTO n FROM public.notifications
   WHERE user_id=current_setting('rticpz.test.owner_one_id')::uuid
     AND category IN ('comment','boom','boomer');
  IF n <> 3 THEN
    RAISE EXCEPTION 'Expected exactly 3 creator activity notifications, found %', n;
  END IF;

  IF EXISTS (
    SELECT 1 FROM public.notifications
    WHERE user_id=current_setting('rticpz.test.owner_one_id')::uuid
      AND category='share'
  ) THEN
    RAISE EXCEPTION 'Share event must not create a comment/reaction notification';
  END IF;
END
$creator_assertions$;

RESET ROLE;
