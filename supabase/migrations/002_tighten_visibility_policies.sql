-- RTICPZ migration 002: tighten visibility checks for comments and reactions.
-- Apply after 001_initial_schema.sql.

drop policy if exists "comments read authenticated" on public.comments;
create policy "comments read authenticated" on public.comments
for select to authenticated using (
  author_id = auth.uid() or exists (
    select 1 from public.posts p
    join public.profiles owner_profile on owner_profile.user_id = p.owner_id
    where p.id = comments.post_id and (
      p.owner_id = auth.uid()
      or (p.visibility = 'public' and owner_profile.is_private = false)
      or (p.visibility = 'subs' and owner_profile.is_private = false and exists (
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
    select 1 from public.posts p
    join public.profiles owner_profile on owner_profile.user_id = p.owner_id
    where p.id = comments.post_id and (
      p.owner_id = auth.uid()
      or (p.visibility = 'public' and owner_profile.is_private = false)
      or (p.visibility = 'subs' and owner_profile.is_private = false and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = auth.uid() and s.creator_id = p.owner_id
      ))
    )
  )
);

drop policy if exists "reactions insert self" on public.reactions;
create policy "reactions insert self" on public.reactions
for insert to authenticated with check (
  user_id = auth.uid() and exists (
    select 1 from public.posts p
    join public.profiles owner_profile on owner_profile.user_id = p.owner_id
    where p.id = reactions.post_id and (
      p.owner_id = auth.uid()
      or (p.visibility = 'public' and owner_profile.is_private = false)
      or (p.visibility = 'subs' and owner_profile.is_private = false and exists (
        select 1 from public.subscriptions s
        where s.subscriber_id = auth.uid() and s.creator_id = p.owner_id
      ))
    )
  )
);
