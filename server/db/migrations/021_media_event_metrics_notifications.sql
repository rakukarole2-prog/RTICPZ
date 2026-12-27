-- Authenticated media event intake, creator daily aggregation, and activity notifications.
-- Event rows are append-only for clients; only the caller's identity and event fields are insertable.
BEGIN;

CREATE SCHEMA IF NOT EXISTS private AUTHORIZATION postgres;
REVOKE ALL ON SCHEMA private FROM PUBLIC, anon, authenticated;

DO $check$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conrelid = 'public.media_events'::regclass
      AND conname = 'media_events_watch_seconds_range'
  ) THEN
    ALTER TABLE public.media_events
      ADD CONSTRAINT media_events_watch_seconds_range
      CHECK (watch_seconds BETWEEN 0 AND 3600) NOT VALID;
    ALTER TABLE public.media_events
      VALIDATE CONSTRAINT media_events_watch_seconds_range;
  END IF;
END
$check$;

REVOKE ALL ON TABLE public.media_events FROM anon, authenticated;
GRANT INSERT (media_id, viewer_id, event_type, watch_seconds)
  ON TABLE public.media_events TO authenticated;
GRANT USAGE ON SEQUENCE public.media_events_id_seq TO authenticated;

CREATE OR REPLACE FUNCTION private.rticpz_update_creator_metrics_from_media_event()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = pg_catalog, public
AS $function$
DECLARE
  v_creator_id uuid;
  v_metric_date date;
BEGIN
  IF NEW.event_type NOT IN ('play_start', 'watch_progress', 'complete') THEN
    RETURN NEW;
  END IF;

  SELECT m.owner_id
    INTO v_creator_id
    FROM public.media AS m
   WHERE m.id = NEW.media_id
     AND m.deleted_at IS NULL;

  IF v_creator_id IS NULL THEN
    RETURN NEW;
  END IF;

  v_metric_date := (NEW.created_at AT TIME ZONE 'UTC')::date;

  INSERT INTO public.creator_daily_metrics (
    creator_id, media_id, metric_date, views, watch_seconds, completions, booms, boomers, comments
  ) VALUES (
    v_creator_id,
    NEW.media_id,
    v_metric_date,
    CASE WHEN NEW.event_type = 'play_start' THEN 1 ELSE 0 END,
    CASE WHEN NEW.event_type = 'watch_progress' THEN NEW.watch_seconds ELSE 0 END,
    CASE WHEN NEW.event_type = 'complete' THEN 1 ELSE 0 END,
    0, 0, 0
  )
  ON CONFLICT (creator_id, media_id, metric_date)
  DO UPDATE SET
    views = public.creator_daily_metrics.views + EXCLUDED.views,
    watch_seconds = public.creator_daily_metrics.watch_seconds + EXCLUDED.watch_seconds,
    completions = public.creator_daily_metrics.completions + EXCLUDED.completions;

  RETURN NEW;
END;
$function$;

CREATE OR REPLACE FUNCTION private.rticpz_notify_comment_or_reaction()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = pg_catalog, public
AS $function$
DECLARE
  v_media_id uuid;
  v_actor_id uuid;
  v_owner_id uuid;
  v_category text;
  v_title text;
  v_body text;
  v_payload jsonb;
  v_created_at timestamptz;
BEGIN
  IF TG_TABLE_NAME = 'comments' THEN
    IF NEW.status <> 'visible' THEN
      RETURN NEW;
    END IF;
    v_media_id := NEW.media_id;
    v_actor_id := NEW.author_id;
    v_category := 'comment';
    v_title := 'New comment';
    v_body := 'Someone commented on your media.';
    v_payload := jsonb_build_object('media_id', NEW.media_id, 'comment_id', NEW.id);
    v_created_at := NEW.created_at;
  ELSIF TG_TABLE_NAME = 'reactions' THEN
    IF NEW.reaction_type NOT IN ('boom', 'boomer') THEN
      RETURN NEW;
    END IF;
    v_media_id := NEW.media_id;
    v_actor_id := NEW.user_id;
    v_category := NEW.reaction_type;
    v_title := CASE WHEN NEW.reaction_type = 'boom' THEN 'New BOOM' ELSE 'New BOOMER' END;
    v_body := CASE WHEN NEW.reaction_type = 'boom' THEN 'Someone sent a BOOM.' ELSE 'Someone sent a BOOMER.' END;
    v_payload := jsonb_build_object('media_id', NEW.media_id, 'reaction_type', NEW.reaction_type);
    v_created_at := NEW.created_at;
  ELSE
    RETURN NEW;
  END IF;

  SELECT m.owner_id
    INTO v_owner_id
    FROM public.media AS m
   WHERE m.id = v_media_id
     AND m.deleted_at IS NULL;

  IF v_owner_id IS NULL OR v_owner_id = v_actor_id THEN
    RETURN NEW;
  END IF;

  INSERT INTO public.notifications (user_id, category, title, body, payload, created_at)
  VALUES (v_owner_id, v_category, v_title, v_body, v_payload, v_created_at);

  INSERT INTO public.creator_daily_metrics (
    creator_id, media_id, metric_date, views, watch_seconds, completions, booms, boomers, comments
  ) VALUES (
    v_owner_id, v_media_id, (v_created_at AT TIME ZONE 'UTC')::date,
    0, 0, 0,
    CASE WHEN v_category = 'boom' THEN 1 ELSE 0 END,
    CASE WHEN v_category = 'boomer' THEN 1 ELSE 0 END,
    CASE WHEN v_category = 'comment' THEN 1 ELSE 0 END
  )
  ON CONFLICT (creator_id, media_id, metric_date)
  DO UPDATE SET
    booms = public.creator_daily_metrics.booms + EXCLUDED.booms,
    boomers = public.creator_daily_metrics.boomers + EXCLUDED.boomers,
    comments = public.creator_daily_metrics.comments + EXCLUDED.comments;

  RETURN NEW;
END;
$function$;

DROP TRIGGER IF EXISTS media_events_metrics_after_insert ON public.media_events;
CREATE TRIGGER media_events_metrics_after_insert
AFTER INSERT ON public.media_events
FOR EACH ROW EXECUTE FUNCTION private.rticpz_update_creator_metrics_from_media_event();

DROP TRIGGER IF EXISTS comments_notify_creator_after_insert ON public.comments;
CREATE TRIGGER comments_notify_creator_after_insert
AFTER INSERT ON public.comments
FOR EACH ROW EXECUTE FUNCTION private.rticpz_notify_comment_or_reaction();

DROP TRIGGER IF EXISTS reactions_notify_creator_after_insert ON public.reactions;
CREATE TRIGGER reactions_notify_creator_after_insert
AFTER INSERT ON public.reactions
FOR EACH ROW EXECUTE FUNCTION private.rticpz_notify_comment_or_reaction();

REVOKE ALL ON FUNCTION private.rticpz_update_creator_metrics_from_media_event() FROM PUBLIC, anon, authenticated;
REVOKE ALL ON FUNCTION private.rticpz_notify_comment_or_reaction() FROM PUBLIC, anon, authenticated;

COMMIT;
