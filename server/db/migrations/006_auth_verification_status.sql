-- Keep RTICPZ accounts pending until Supabase Auth confirms email/phone.
-- Apply after migrations 001–005. Fresh projects should apply all migrations in order.
CREATE OR REPLACE FUNCTION public.rticpz_sync_auth_verification()
RETURNS trigger LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
BEGIN
 UPDATE public.users
 SET status = CASE
   WHEN NEW.email_confirmed_at IS NOT NULL OR NEW.phone_confirmed_at IS NOT NULL THEN 'active'
   ELSE 'pending_verification'
 END,
 email_verified_at = NEW.email_confirmed_at,
 phone_verified_at = NEW.phone_confirmed_at,
 updated_at = now()
 WHERE auth_user_id = NEW.id;
 RETURN NEW;
END; $$;
DROP TRIGGER IF EXISTS rticpz_auth_verification_updated ON auth.users;
CREATE TRIGGER rticpz_auth_verification_updated
AFTER UPDATE OF email_confirmed_at, phone_confirmed_at ON auth.users
FOR EACH ROW EXECUTE FUNCTION public.rticpz_sync_auth_verification();

-- Reconcile existing test accounts with their current Supabase verification state.
UPDATE public.users u SET
 status = CASE WHEN a.email_confirmed_at IS NOT NULL OR a.phone_confirmed_at IS NOT NULL THEN 'active' ELSE 'pending_verification' END,
 email_verified_at=a.email_confirmed_at, phone_verified_at=a.phone_confirmed_at, updated_at=now()
FROM auth.users a WHERE u.auth_user_id=a.id;
