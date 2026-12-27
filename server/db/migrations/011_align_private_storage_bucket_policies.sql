begin;
drop policy if exists "RTICPZ authenticated users read own media" on storage.objects;
drop policy if exists "RTICPZ authenticated users upload own media" on storage.objects;
create policy "RTICPZ authenticated users read own media" on storage.objects
for select to authenticated
using (
  bucket_id in ('rticpz-media','rticpz-private-media')
  and (select auth.uid())::text = (storage.foldername(name))[1]
);
create policy "RTICPZ authenticated users upload own media" on storage.objects
for insert to authenticated
with check (
  bucket_id in ('rticpz-media','rticpz-private-media')
  and (select auth.uid())::text = (storage.foldername(name))[1]
);
create policy "RTICPZ authenticated users update own media" on storage.objects
for update to authenticated
using (
  bucket_id in ('rticpz-media','rticpz-private-media')
  and (select auth.uid())::text = (storage.foldername(name))[1]
)
with check (
  bucket_id in ('rticpz-media','rticpz-private-media')
  and (select auth.uid())::text = (storage.foldername(name))[1]
);
commit;
