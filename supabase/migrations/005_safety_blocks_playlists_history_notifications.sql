-- RTICPZ migration 005: account safety, blocks, private playlists, watch history and notifications.
-- Apply only after migrations 001-004 have been reviewed and tested in a non-production Supabase project.
-- Notifications are server-created; no client insert policy is intentionally provided.
-- Age/guardian eligibility is server-reviewed; do not trust a client-side age toggle for restricted features.

create table if not exists public.user_blocks (
  blocker_id uuid not null references auth.users(id) on delete cascade,
  blocked_id uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (blocker_id, blocked_id),
  constraint user_blocks_no_self check (blocker_id <> blocked_id)
);

create table if not exists public.user_notifications (
  id uuid primary key default gen_random_uuid(),
  recipient_id uuid not null references auth.users(id) on delete cascade,
  notification_type text not null check (notification_type in (
    'new_subscriber','new_comment','new_reaction','content_update','security_alert','moderation_update','system'
  )),
  title text not null check (char_length(title) between 1 and 160),
  body text not null default '' check (char_length(body) <= 1000),
  related_post_id uuid references public.posts(id) on delete set null,
  read_at timestamptz,
  created_at timestamptz not null default now()
);

create index if not exists user_notifications_recipient_created_idx
  on public.user_notifications(recipient_id, created_at desc);
create index if not exists user_notifications_unread_idx
  on public.user_notifications(recipient_id, read_at) where read_at is null;

create table if not exists public.private_playlists (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  title text not null check (char_length(title) between 1 and 120),
  description text not null default '' check (char_length(description) <= 1000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.private_playlist_items (
  playlist_id uuid not null references public.private_playlists(id) on delete cascade,
  post_id uuid not null references public.posts(id) on delete cascade,
  position integer not null default 0 check (position >= 0),
  added_at timestamptz not null default now(),
  primary key (playlist_id, post_id)
);

create index if not exists private_playlist_items_order_idx
  on public.private_playlist_items(playlist_id, position, added_at);

create table if not exists public.watch_history (
  user_id uuid not null references auth.users(id) on delete cascade,
  post_id uuid not null references public.posts(id) on delete cascade,
  last_position_seconds integer not null default 0 check (last_position_seconds >= 0),
  watched_at timestamptz not null default now(),
  primary key (user_id, post_id)
);

create index if not exists watch_history_user_watched_idx
  on public.watch_history(user_id, watched_at desc);

-- Private safety/age status is server-managed. No client write policy is created.
create table if not exists public.account_safety_status (
  user_id uuid primary key references auth.users(id) on delete cascade,
  age_band text not null default 'unknown' check (age_band in ('unknown','under_13','13_15','16_17','18_plus')),
  age_review_status text not null default 'pending' check (age_review_status in ('pending','verified','restricted','rejected')),
  guardian_review_status text not null default 'not_required' check (guardian_review_status in ('not_required','pending','verified','rejected')),
  restricted_features_enabled boolean not null default false,
  reviewed_at timestamptz,
  updated_at timestamptz not null default now()
);

alter table public.user_blocks enable row level security;
alter table public.user_notifications enable row level security;
alter table public.private_playlists enable row level security;
alter table public.private_playlist_items enable row level security;
alter table public.watch_history enable row level security;
alter table public.account_safety_status enable row level security;

drop policy if exists "blocks read own" on public.user_blocks;
create policy "blocks read own" on public.user_blocks
for select to authenticated using (blocker_id = (select auth.uid()));

drop policy if exists "blocks create own" on public.user_blocks;
create policy "blocks create own" on public.user_blocks
for insert to authenticated with check (
  blocker_id = (select auth.uid()) and blocker_id <> blocked_id
);

drop policy if exists "blocks delete own" on public.user_blocks;
create policy "blocks delete own" on public.user_blocks
for delete to authenticated using (blocker_id = (select auth.uid()));

drop policy if exists "notifications read own" on public.user_notifications;
create policy "notifications read own" on public.user_notifications
for select to authenticated using (recipient_id = (select auth.uid()));

drop policy if exists "notifications mark read own" on public.user_notifications;
create policy "notifications mark read own" on public.user_notifications
for update to authenticated using (recipient_id = (select auth.uid()))
with check (recipient_id = (select auth.uid()));

drop policy if exists "playlists read own" on public.private_playlists;
create policy "playlists read own" on public.private_playlists
for select to authenticated using (owner_id = (select auth.uid()));

drop policy if exists "playlists insert own" on public.private_playlists;
create policy "playlists insert own" on public.private_playlists
for insert to authenticated with check (owner_id = (select auth.uid()));

drop policy if exists "playlists update own" on public.private_playlists;
create policy "playlists update own" on public.private_playlists
for update to authenticated using (owner_id = (select auth.uid()))
with check (owner_id = (select auth.uid()));

drop policy if exists "playlists delete own" on public.private_playlists;
create policy "playlists delete own" on public.private_playlists
for delete to authenticated using (owner_id = (select auth.uid()));

drop policy if exists "playlist items read own playlist" on public.private_playlist_items;
create policy "playlist items read own playlist" on public.private_playlist_items
for select to authenticated using (exists (
  select 1 from public.private_playlists p
  where p.id = playlist_id and p.owner_id = (select auth.uid())
));

drop policy if exists "playlist items insert own accessible post" on public.private_playlist_items;
create policy "playlist items insert own accessible post" on public.private_playlist_items
for insert to authenticated with check (
  exists (select 1 from public.private_playlists p
    where p.id = playlist_id and p.owner_id = (select auth.uid()))
  and exists (select 1 from public.posts p
    where p.id = post_id and (
      p.owner_id = (select auth.uid())
      or (p.visibility = 'public' and exists (
        select 1 from public.profiles pr where pr.user_id = p.owner_id and pr.is_private = false
      ))
      or (p.visibility = 'subs' and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = (select auth.uid()) and s.creator_id = p.owner_id
      ))
    ))
);

drop policy if exists "playlist items delete own playlist" on public.private_playlist_items;
create policy "playlist items delete own playlist" on public.private_playlist_items
for delete to authenticated using (exists (
  select 1 from public.private_playlists p
  where p.id = playlist_id and p.owner_id = (select auth.uid())
));

drop policy if exists "watch history read own" on public.watch_history;
create policy "watch history read own" on public.watch_history
for select to authenticated using (user_id = (select auth.uid()));

drop policy if exists "watch history insert own accessible post" on public.watch_history;
create policy "watch history insert own accessible post" on public.watch_history
for insert to authenticated with check (
  user_id = (select auth.uid()) and exists (
    select 1 from public.posts p where p.id = post_id and (
      p.owner_id = (select auth.uid())
      or (p.visibility = 'public' and exists (
        select 1 from public.profiles pr where pr.user_id = p.owner_id and pr.is_private = false
      ))
      or (p.visibility = 'subs' and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = (select auth.uid()) and s.creator_id = p.owner_id
      ))
    )
  )
);

drop policy if exists "watch history update own" on public.watch_history;
create policy "watch history update own" on public.watch_history
for update to authenticated using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));

drop policy if exists "watch history delete own" on public.watch_history;
create policy "watch history delete own" on public.watch_history
for delete to authenticated using (user_id = (select auth.uid()));

drop policy if exists "account safety read own" on public.account_safety_status;
create policy "account safety read own" on public.account_safety_status
for select to authenticated using (user_id = (select auth.uid()));

-- Block enforcement: users cannot discover, comment on, or react to accounts
-- that have blocked them or whom they have blocked.
drop policy if exists "posts read owner or opted-in public" on public.posts;
create policy "posts read owner or opted-in public" on public.posts
for select to authenticated using (
  owner_id = (select auth.uid())
  or (
    not exists (select 1 from public.user_blocks b
      where (b.blocker_id = (select auth.uid()) and b.blocked_id = posts.owner_id)
         or (b.blocker_id = posts.owner_id and b.blocked_id = (select auth.uid())))
    and (
      (visibility = 'public' and exists (
        select 1 from public.profiles p where p.user_id = posts.owner_id and p.is_private = false
      ))
      or (visibility = 'subs' and exists (
        select 1 from public.profiles p where p.user_id = posts.owner_id and p.is_private = false
      ) and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = (select auth.uid()) and s.creator_id = posts.owner_id
      ))
    )
  )
);

drop policy if exists "comments read authenticated" on public.comments;
create policy "comments read authenticated" on public.comments
for select to authenticated using (
  author_id = (select auth.uid()) or exists (
    select 1 from public.posts p
    join public.profiles pr on pr.user_id = p.owner_id
    where p.id = comments.post_id
      and not exists (select 1 from public.user_blocks b
        where (b.blocker_id = (select auth.uid()) and b.blocked_id = p.owner_id)
           or (b.blocker_id = p.owner_id and b.blocked_id = (select auth.uid())))
      and (p.owner_id = (select auth.uid())
        or (p.visibility = 'public' and pr.is_private = false)
        or (p.visibility = 'subs' and pr.is_private = false and exists (
          select 1 from public.subscriptions s
          where s.subscriber_id = (select auth.uid()) and s.creator_id = p.owner_id
        )))
  )
);

drop policy if exists "comments insert self" on public.comments;
create policy "comments insert self" on public.comments
for insert to authenticated with check (
  author_id = (select auth.uid()) and exists (
    select 1 from public.posts p
    join public.profiles pr on pr.user_id = p.owner_id
    where p.id = comments.post_id
      and not exists (select 1 from public.user_blocks b
        where (b.blocker_id = (select auth.uid()) and b.blocked_id = p.owner_id)
           or (b.blocker_id = p.owner_id and b.blocked_id = (select auth.uid())))
      and (p.owner_id = (select auth.uid())
        or (p.visibility = 'public' and pr.is_private = false)
        or (p.visibility = 'subs' and pr.is_private = false and exists (
          select 1 from public.subscriptions s
          where s.subscriber_id = (select auth.uid()) and s.creator_id = p.owner_id
        )))
  )
);

drop policy if exists "reactions insert self" on public.reactions;
create policy "reactions insert self" on public.reactions
for insert to authenticated with check (
  user_id = (select auth.uid()) and exists (
    select 1 from public.posts p
    join public.profiles pr on pr.user_id = p.owner_id
    where p.id = reactions.post_id
      and not exists (select 1 from public.user_blocks b
        where (b.blocker_id = (select auth.uid()) and b.blocked_id = p.owner_id)
           or (b.blocker_id = p.owner_id and b.blocked_id = (select auth.uid())))
      and (p.owner_id = (select auth.uid())
        or (p.visibility = 'public' and pr.is_private = false)
        or (p.visibility = 'subs' and pr.is_private = false and exists (
          select 1 from public.subscriptions s
          where s.subscriber_id = (select auth.uid()) and s.creator_id = p.owner_id
        )))
  )
);

-- Age/guardian status can only be set by a trusted review service or SQL admin.
-- Until independently verified, keep restricted features off. Live, direct messages,
-- gifts, purchases, ads and creator payouts must remain unavailable to unverified accounts.
comment on table public.account_safety_status is
'Server-managed age and guardian review status. Do not allow client-side writes or rely on client age claims for restricted feature access.';
