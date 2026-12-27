begin;
alter table public.reactions add constraint reactions_type_allowed check (reaction_type in ('boom','boomer'));
create unique index if not exists reactions_user_media_type_uidx on public.reactions(user_id,media_id,reaction_type);
grant insert on table public.reactions to authenticated;
commit;
