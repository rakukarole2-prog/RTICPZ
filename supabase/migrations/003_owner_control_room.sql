-- RTICPZ Owner Control Room backend foundation.
-- Apply after migrations 001 and 002 in the Supabase SQL editor.
-- IMPORTANT: no owner is automatically granted. After a verified owner account exists,
-- grant the owner role manually from the Supabase SQL editor using that auth.users UUID.
-- Never place a service-role key in the Android app.

create table if not exists public.app_admin_roles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  role text not null check (role in ('owner','admin','moderator','ads_reviewer')),
  granted_by uuid references auth.users(id),
  granted_at timestamptz not null default now()
);

create or replace function public.rticpz_has_admin_role(allowed_roles text[])
returns boolean
language sql stable security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.app_admin_roles r
    where r.user_id = (select auth.uid()) and r.role = any(allowed_roles)
  );
$$;

revoke all on function public.rticpz_has_admin_role(text[]) from public;
grant execute on function public.rticpz_has_admin_role(text[]) to authenticated;

create table if not exists public.admin_work_items (
  id uuid primary key default gen_random_uuid(),
  item_type text not null check (item_type in (
    'creator_application','advertiser_application','ad_campaign','content_report',
    'copyright_complaint','appeal','fraud_review','monetization_application','user_review'
  )),
  subject_user_id uuid references auth.users(id) on delete set null,
  related_id uuid,
  status text not null default 'pending' check (status in (
    'pending','under_review','approved','rejected','resolved','dismissed','escalated'
  )),
  summary text not null check (char_length(summary) between 1 and 2000),
  decision_reason text,
  assigned_to uuid references auth.users(id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  decided_by uuid references auth.users(id) on delete set null,
  decided_at timestamptz
);

create index if not exists admin_work_items_queue_idx
  on public.admin_work_items(item_type, status, created_at desc);
create index if not exists admin_work_items_subject_idx
  on public.admin_work_items(subject_user_id, created_at desc);

create table if not exists public.admin_audit_logs (
  id bigint generated always as identity primary key,
  actor_user_id uuid references auth.users(id) on delete set null,
  action text not null check (char_length(action) between 1 and 120),
  target_type text not null check (char_length(target_type) between 1 and 80),
  target_id text,
  reason text,
  created_at timestamptz not null default now()
);
create index if not exists admin_audit_logs_created_idx
  on public.admin_audit_logs(created_at desc);

alter table public.app_admin_roles enable row level security;
alter table public.admin_work_items enable row level security;
alter table public.admin_audit_logs enable row level security;

drop policy if exists "admin roles owner read" on public.app_admin_roles;
create policy "admin roles owner read" on public.app_admin_roles
for select to authenticated using (public.rticpz_has_admin_role(array['owner']));

drop policy if exists "admin work items authorized read" on public.admin_work_items;
create policy "admin work items authorized read" on public.admin_work_items
for select to authenticated using (
  public.rticpz_has_admin_role(array['owner','admin','moderator','ads_reviewer'])
);

drop policy if exists "admin work items authorized insert" on public.admin_work_items;
create policy "admin work items authorized insert" on public.admin_work_items
for insert to authenticated with check (
  public.rticpz_has_admin_role(array['owner','admin','moderator','ads_reviewer'])
);

drop policy if exists "admin work items authorized update" on public.admin_work_items;
create policy "admin work items authorized update" on public.admin_work_items
for update to authenticated
using (public.rticpz_has_admin_role(array['owner','admin','moderator','ads_reviewer']))
with check (public.rticpz_has_admin_role(array['owner','admin','moderator','ads_reviewer']));

drop policy if exists "audit logs admin read" on public.admin_audit_logs;
create policy "audit logs admin read" on public.admin_audit_logs
for select to authenticated using (
  public.rticpz_has_admin_role(array['owner','admin'])
);

-- Audit records are intentionally read-only to app clients. A trusted server-side
-- function/service must write them after verifying the actor and action.
comment on table public.admin_audit_logs is
'Append-only audit trail. Do not grant client UPDATE or DELETE. Write only from trusted server-side code.';

-- No user-facing policies are created for role grants or audit-log writes.
-- The owner grant is a one-time manual operation in Supabase SQL editor:
-- insert into public.app_admin_roles(user_id, role)
-- values ('VERIFIED_AUTH_USER_UUID', 'owner');
-- Replace the placeholder with the UUID from Authentication > Users.
-- Never run this with an unverified account or expose the UUID publicly.

-- Ad delivery, creator payouts and monetization remain disabled until legal,
-- age/guardian, tax, fraud, moderation and payment-provider checks are complete.
