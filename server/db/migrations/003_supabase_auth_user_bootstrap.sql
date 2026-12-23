-- Supabase Auth bootstrap for RTICPZ private testing.
-- Apply after migrations 001 and 002 on a fresh Supabase project.
-- Age band is deliberately NULL until RTICPZ implements age verification; never assume an account is adult.
CREATE OR REPLACE FUNCTION public.rticpz_handle_auth_user()
RETURNS trigger LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE uname TEXT; display TEXT;
BEGIN
 uname := 'rt_' || substr(replace(NEW.id::text,'-',''),1,20);
 display := COALESCE(NULLIF(split_part(COALESCE(NEW.email,NEW.phone,'RTICPZ'),'@',1),''),'RTICPZ');
 INSERT INTO public.users(auth_user_id,email,phone_e164,username,status,email_verified_at,phone_verified_at)
 VALUES(NEW.id,NEW.email,NEW.phone,uname,CASE WHEN NEW.email_confirmed_at IS NOT NULL OR NEW.phone_confirmed_at IS NOT NULL THEN 'active' ELSE 'pending_verification' END,NEW.email_confirmed_at,NEW.phone_confirmed_at)
 ON CONFLICT(auth_user_id) DO NOTHING;
 INSERT INTO public.profiles(user_id,display_name,visibility,discoverable)
 SELECT id,left(display,80),'private',false FROM public.users WHERE auth_user_id=NEW.id
 ON CONFLICT(user_id) DO NOTHING;
 INSERT INTO public.user_settings(user_id)
 SELECT id FROM public.users WHERE auth_user_id=NEW.id
 ON CONFLICT(user_id) DO NOTHING;
 RETURN NEW;
END; $$;
DROP TRIGGER IF EXISTS rticpz_auth_user_created ON auth.users;
CREATE TRIGGER rticpz_auth_user_created AFTER INSERT ON auth.users
FOR EACH ROW EXECUTE FUNCTION public.rticpz_handle_auth_user();
