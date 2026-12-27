begin;
alter table public.reactions drop constraint if exists reactions_type_allowed;
drop index if exists public.reactions_user_media_type_uidx;
commit;
