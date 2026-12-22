-- RTICPZ initial backend schema (reviewed blueprint; not deployed automatically).
-- Run only in the project's Supabase SQL editor after reviewing project ownership/settings.
-- RLS is enabled on every user-facing table. No service-role secret belongs in the Android app.

create extension if not exists pgcrypto;

create table if not exists public.profiles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  handle text unique,
  display_name text not null default 'RTICPZ User',
  bio text not null default '',
  is_private boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint profiles_handle_format check (handle is null or handle ~ '^[A-Za-z0-9_]{3,24}$'),
  constraint profiles_bio_length check (char_length(bio) <= 160)
);

create table if not exists public.posts (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles(user_id) on delete cascade,
  caption text not null default '',
  media_path text,
  media_type text not null check (media_type in ('text','image','video','audio')),
  visibility text not null default 'private' check (visibility in ('private','subs','public')),
  created_at timestamptz not null default now(),
  constraint posts_caption_length check (char_length(caption) <= 3000)
);

create table if not exists public.subscriptions (
  subscriber_id uuid not null references public.profiles(user_id) on delete cascade,
  creator_id uuid not null references public.profiles(user_id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (subscriber_id, creator_id),
  constraint subscriptions_no_self check (subscriber_id <> creator_id)
);

create table if not exists public.comments (
  id uuid primary key default gen_random_uuid(),
  post_id uuid not null references public.posts(id) on delete cascade,
  author_id uuid not null references public.profiles(user_id) on delete cascade,
  body text not null,
  created_at timestamptz not null default now(),
  constraint comments_body_length check (char_length(body) between 1 and 2000)
);

create table if not exists public.reactions (
  post_id uuid not null references public.posts(id) on delete cascade,
  user_id uuid not null references public.profiles(user_id) on delete cascade,
  reaction text not null check (reaction in ('boom','boomer')),
  created_at timestamptz not null default now(),
  primary key (post_id, user_id, reaction)
);

create table if not exists public.reports (
  id uuid primary key default gen_random_uuid(),
  reporter_id uuid not null references public.profiles(user_id) on delete cascade,
  target_type text not null check (target_type in ('profile','post','comment')),
  target_id uuid not null,
  reason text not null check (char_length(reason) between 3 and 500),
  status text not null default 'open' check (status in ('open','reviewing','resolved','dismissed')),
  created_at timestamptz not null default now()
);

create index if not exists posts_owner_created_idx on public.posts(owner_id, created_at desc);
create index if not exists posts_visibility_created_idx on public.posts(visibility, created_at desc);
create index if not exists comments_post_created_idx on public.comments(post_id, created_at);
create index if not exists subscriptions_creator_idx on public.subscriptions(creator_id);

alter table public.profiles enable row level security;
alter table public.posts enable row level security;
alter table public.subscriptions enable row level security;
alter table public.comments enable row level security;
alter table public.reactions enable row level security;
alter table public.reports enable row level security;

-- Profiles default to private. Public discovery is opt-in by the account owner.
drop policy if exists "profile read own or opted-in public" on public.profiles;
create policy "profile read own or opted-in public" on public.profiles
for select to authenticated
using (user_id = auth.uid() or is_private = false);

drop policy if exists "profile insert self" on public.profiles;
create policy "profile insert self" on public.profiles
for insert to authenticated with check (user_id = auth.uid());

drop policy if exists "profile update self" on public.profiles;
create policy "profile update self" on public.profiles
for update to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());

drop policy if exists "posts read owner or opted-in public" on public.posts;
create policy "posts read owner or opted-in public" on public.posts
for select to authenticated
using (
  owner_id = auth.uid()
  or (
    visibility = 'public'
    and exists (
      select 1 from public.profiles p
      where p.user_id = posts.owner_id and p.is_private = false
    )
  )
  or (
    visibility = 'subs'
    and exists (
      select 1 from public.subscriptions s
      where s.subscriber_id = auth.uid() and s.creator_id = posts.owner_id
    )
  )
);

drop policy if exists "posts insert self" on public.posts;
create policy "posts insert self" on public.posts
for insert to authenticated with check (owner_id = auth.uid());

drop policy if exists "posts update self" on public.posts;
create policy "posts update self" on public.posts
for update to authenticated using (owner_id = auth.uid()) with check (owner_id = auth.uid());

drop policy if exists "posts delete self" on public.posts;
create policy "posts delete self" on public.posts
for delete to authenticated using (owner_id = auth.uid());

-- A user can manage only their own subscription rows.
drop policy if exists "subscriptions read involved" on public.subscriptions;
create policy "subscriptions read involved" on public.subscriptions
for select to authenticated
using (subscriber_id = auth.uid() or creator_id = auth.uid());

drop policy if exists "subscriptions insert self" on public.subscriptions;
create policy "subscriptions insert self" on public.subscriptions
for insert to authenticated with check (subscriber_id = auth.uid() and subscriber_id <> creator_id);

drop policy if exists "subscriptions delete self" on public.subscriptions;
create policy "subscriptions delete self" on public.subscriptions
for delete to authenticated using (subscriber_id = auth.uid());

-- Comments/reactions are restricted to authenticated users. The client must
-- fetch them only alongside posts the viewer is allowed to see.
drop policy if exists "comments read authenticated" on public.comments;
create policy "comments read authenticated" on public.comments
for select to authenticated using (
  author_id = auth.uid() or exists (
    select 1 from public.posts p
    where p.id = comments.post_id and (
      p.owner_id = auth.uid()
      or p.visibility = 'public'
      or (p.visibility = 'subs' and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = auth.uid() and s.creator_id = p.owner_id
      ))
    )
  )
);

drop policy if exists "comments insert self" on public.comments;
create policy "comments insert self" on public.comments
for insert to authenticated with check (
  author_id = auth.uid() and exists (
    select 1 from public.posts p where p.id = comments.post_id
    and (p.visibility = 'public' or p.owner_id = auth.uid()
      or (p.visibility = 'subs' and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = auth.uid() and s.creator_id = p.owner_id
      )))
  )
);

drop policy if exists "comments delete author" on public.comments;
create policy "comments delete author" on public.comments
for delete to authenticated using (author_id = auth.uid());

drop policy if exists "reactions read authenticated" on public.reactions;
create policy "reactions read authenticated" on public.reactions
for select to authenticated using (user_id = auth.uid());

drop policy if exists "reactions insert self" on public.reactions;
create policy "reactions insert self" on public.reactions
for insert to authenticated with check (user_id = auth.uid());

drop policy if exists "reactions delete self" on public.reactions;
create policy "reactions delete self" on public.reactions
for delete to authenticated using (user_id = auth.uid());

-- Reports are private to their reporter. Admin review is a later, separately
-- permissioned server-side workflow; never expose reports to ordinary clients.
drop policy if exists "reports insert self" on public.reports;
create policy "reports insert self" on public.reports
for insert to authenticated with check (reporter_id = auth.uid());

drop policy if exists "reports read own" on public.reports;
create policy "reports read own" on public.reports
for select to authenticated using (reporter_id = auth.uid());

-- IMPORTANT: Storage bucket policies, account verification, moderation queues,
-- rate limits, notifications, live streaming and admin role grants are not
-- configured by this schema. Do not enable public media buckets by default.
