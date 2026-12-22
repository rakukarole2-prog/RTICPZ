-- RTICPZ migration 004: private media storage, movie metadata, rights review and offline entitlements.
-- Apply only after migrations 001-003 have been reviewed in the owned Supabase project.
-- This file is NOT deployed by a GitHub commit. Never put a service-role key in Android.

create table if not exists public.media_rights (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  post_id uuid references public.posts(id) on delete cascade,
  asset_kind text not null check (asset_kind in ('video','movie','photo','audio')),
  rights_basis text not null check (rights_basis in ('created_by_me','owned_by_me','licensed','public_domain','permission_granted')),
  rights_holder_name text,
  evidence_storage_path text,
  territory_codes text[] not null default '{}',
  license_starts_at timestamptz,
  license_ends_at timestamptz,
  allows_streaming boolean not null default false,
  allows_offline_download boolean not null default false,
  review_status text not null default 'pending' check (review_status in ('pending','approved','rejected','expired')),
  created_at timestamptz not null default now(),
  constraint media_rights_license_window check (
    license_ends_at is null or license_starts_at is null or license_ends_at > license_starts_at
  )
);

create index if not exists media_rights_owner_created_idx
  on public.media_rights(owner_id, created_at desc);
create index if not exists media_rights_post_status_idx
  on public.media_rights(post_id, review_status);

create table if not exists public.movie_catalog (
  id uuid primary key default gen_random_uuid(),
  post_id uuid not null unique references public.posts(id) on delete cascade,
  owner_id uuid not null references auth.users(id) on delete cascade,
  title text not null check (char_length(title) between 1 and 180),
  synopsis text not null default '' check (char_length(synopsis) <= 5000),
  poster_storage_path text,
  language_code text,
  genres text[] not null default '{}',
  release_year integer check (release_year is null or release_year between 1888 and 2200),
  duration_seconds integer check (duration_seconds is null or duration_seconds > 0),
  age_rating text not null default 'unrated' check (age_rating in ('unrated','all_ages','13_plus','16_plus','18_plus')),
  catalogue_status text not null default 'draft' check (catalogue_status in ('draft','under_review','published','removed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists movie_catalog_status_created_idx
  on public.movie_catalog(catalogue_status, created_at desc);
create index if not exists movie_catalog_title_idx
  on public.movie_catalog using gin (to_tsvector('simple', title));

create table if not exists public.offline_download_entitlements (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  post_id uuid not null references public.posts(id) on delete cascade,
  device_reference_hash text not null,
  expires_at timestamptz not null,
  territory_code text,
  created_at timestamptz not null default now(),
  revoked_at timestamptz,
  unique(user_id, post_id, device_reference_hash)
);

alter table public.media_rights enable row level security;
alter table public.movie_catalog enable row level security;
alter table public.offline_download_entitlements enable row level security;

drop policy if exists "media rights read own" on public.media_rights;
create policy "media rights read own" on public.media_rights
for select to authenticated using (owner_id = (select auth.uid()));

drop policy if exists "media rights submit own pending" on public.media_rights;
create policy "media rights submit own pending" on public.media_rights
for insert to authenticated with check (
  owner_id = (select auth.uid()) and review_status = 'pending'
);

drop policy if exists "movie catalogue read published rights-cleared" on public.movie_catalog;
create policy "movie catalogue read published rights-cleared" on public.movie_catalog
for select to authenticated using (
  owner_id = (select auth.uid())
  or (
    catalogue_status = 'published'
    and exists (
      select 1 from public.media_rights r
      where r.post_id = movie_catalog.post_id
        and r.owner_id = movie_catalog.owner_id
        and r.review_status = 'approved'
        and r.allows_streaming = true
        and (r.license_starts_at is null or r.license_starts_at <= now())
        and (r.license_ends_at is null or r.license_ends_at > now())
    )
  )
);

drop policy if exists "movie catalogue insert own draft" on public.movie_catalog;
create policy "movie catalogue insert own draft" on public.movie_catalog
for insert to authenticated with check (
  owner_id = (select auth.uid()) and catalogue_status = 'draft'
);

drop policy if exists "movie catalogue update own draft" on public.movie_catalog;
create policy "movie catalogue update own draft" on public.movie_catalog
for update to authenticated using (
  owner_id = (select auth.uid()) and catalogue_status in ('draft','under_review')
) with check (
  owner_id = (select auth.uid()) and catalogue_status in ('draft','under_review')
);

-- No client-facing policies are granted for download entitlements. A trusted server
-- must check the approved rights, region, expiry, device limit and account state
-- before issuing a time-limited signed download URL.

-- Keep the media bucket private. All objects must be stored under <auth-user-uuid>/...
insert into storage.buckets (id, name, public)
values ('rticpz-media', 'rticpz-media', false)
on conflict (id) do update set public = false;

drop policy if exists "RTICPZ upload own media objects" on storage.objects;
create policy "RTICPZ upload own media objects" on storage.objects
for insert to authenticated with check (
  bucket_id = 'rticpz-media'
  and (storage.foldername(name))[1] = (select auth.uid())::text
);

drop policy if exists "RTICPZ read own media objects" on storage.objects;
create policy "RTICPZ read own media objects" on storage.objects
for select to authenticated using (
  bucket_id = 'rticpz-media'
  and (storage.foldername(name))[1] = (select auth.uid())::text
);

drop policy if exists "RTICPZ update own media objects" on storage.objects;
create policy "RTICPZ update own media objects" on storage.objects
for update to authenticated using (
  bucket_id = 'rticpz-media'
  and (storage.foldername(name))[1] = (select auth.uid())::text
) with check (
  bucket_id = 'rticpz-media'
  and (storage.foldername(name))[1] = (select auth.uid())::text
);

drop policy if exists "RTICPZ delete own media objects" on storage.objects;
create policy "RTICPZ delete own media objects" on storage.objects
for delete to authenticated using (
  bucket_id = 'rticpz-media'
  and (storage.foldername(name))[1] = (select auth.uid())::text
);

-- Public catalogue playback and offline delivery must use a trusted API that
-- verifies visibility, age eligibility, rights, territory, licence window and revocation.
-- Do not make this bucket public to simplify playback.
