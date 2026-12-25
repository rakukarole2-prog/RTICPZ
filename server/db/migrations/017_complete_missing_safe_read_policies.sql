-- RTICPZ migration 017: restore narrow owner/staff read paths for private workflows.
-- These policies intentionally grant no broad table access and keep user_sessions default-deny.
DROP POLICY IF EXISTS ad_campaigns_read_own ON public.ad_campaigns;
CREATE POLICY ad_campaigns_read_own ON public.ad_campaigns
  FOR SELECT TO authenticated
  USING (advertiser_id = public.rticpz_current_user_id());

DROP POLICY IF EXISTS admin_roles_read_self ON public.admin_roles;
CREATE POLICY admin_roles_read_self ON public.admin_roles
  FOR SELECT TO authenticated
  USING (user_id = public.rticpz_current_user_id());

DROP POLICY IF EXISTS appeals_read_own ON public.appeals;
CREATE POLICY appeals_read_own ON public.appeals
  FOR SELECT TO authenticated
  USING (appellant_id = public.rticpz_current_user_id());

DROP POLICY IF EXISTS appeals_create_own_report ON public.appeals;
CREATE POLICY appeals_create_own_report ON public.appeals
  FOR INSERT TO authenticated
  WITH CHECK (
    appellant_id = public.rticpz_current_user_id()
    AND status = 'open'
    AND EXISTS (
      SELECT 1 FROM public.reports r
      WHERE r.id = appeals.report_id
        AND r.reporter_id = public.rticpz_current_user_id()
    )
  );

DROP POLICY IF EXISTS audit_log_admin_read ON public.audit_log;
CREATE POLICY audit_log_admin_read ON public.audit_log
  FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.admin_roles ar
      WHERE ar.user_id = public.rticpz_current_user_id()
        AND ar.role = 'admin'
    )
  );

DROP POLICY IF EXISTS moderation_actions_staff_read ON public.moderation_actions;
CREATE POLICY moderation_actions_staff_read ON public.moderation_actions
  FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.admin_roles ar
      WHERE ar.user_id = public.rticpz_current_user_id()
        AND ar.role IN ('admin', 'moderator', 'trust_safety')
    )
  );
