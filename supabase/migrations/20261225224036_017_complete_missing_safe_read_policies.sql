-- RTICPZ: close remaining missing client-read policies while keeping
-- privileged writes server-only. Applied to production Supabase as
-- 20261225224036 / 017_complete_missing_safe_read_policies.

CREATE POLICY admin_roles_read_self
ON public.admin_roles
FOR SELECT TO authenticated
USING (user_id = public.rticpz_current_user_id());

CREATE POLICY appeals_read_own
ON public.appeals
FOR SELECT TO authenticated
USING (appellant_id = public.rticpz_current_user_id());

CREATE POLICY appeals_create_own_report
ON public.appeals
FOR INSERT TO authenticated
WITH CHECK (
  appellant_id = public.rticpz_current_user_id()
  AND status = 'open'
  AND EXISTS (
    SELECT 1 FROM public.reports r
    WHERE r.id = report_id
      AND r.reporter_id = public.rticpz_current_user_id()
  )
);

CREATE POLICY audit_log_admin_read
ON public.audit_log
FOR SELECT TO authenticated
USING (
  EXISTS (
    SELECT 1 FROM public.admin_roles ar
    WHERE ar.user_id = public.rticpz_current_user_id()
      AND ar.role = 'admin'
  )
);

CREATE POLICY moderation_actions_staff_read
ON public.moderation_actions
FOR SELECT TO authenticated
USING (
  EXISTS (
    SELECT 1 FROM public.admin_roles ar
    WHERE ar.user_id = public.rticpz_current_user_id()
      AND ar.role IN ('admin', 'moderator', 'trust_safety')
  )
);

CREATE POLICY ad_campaigns_read_own
ON public.ad_campaigns
FOR SELECT TO authenticated
USING (advertiser_id = public.rticpz_current_user_id());

-- user_sessions intentionally has no client policy. Session token hashes
-- and session lifecycle remain service-controlled.
