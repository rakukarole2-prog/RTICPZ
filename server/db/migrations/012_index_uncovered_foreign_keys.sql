do $$
declare r record; idx text;
begin
 for r in
  select c.conrelid::regclass as tbl, c.conname, a.attname as col, t.relname as tblname
  from pg_constraint c
  join pg_class t on t.oid=c.conrelid
  join pg_namespace n on n.oid=t.relnamespace
  join unnest(c.conkey) with ordinality k(attnum,ord) on true
  join pg_attribute a on a.attrelid=t.oid and a.attnum=k.attnum
  where c.contype='f' and n.nspname='public'
    and not exists (
      select 1 from pg_index ix
      where ix.indrelid=c.conrelid and ix.indisvalid
        and ix.indkey[0]=a.attnum
    )
 loop
   idx := left('idx_'||r.tblname||'_'||r.col||'_fk', 60);
   execute format('create index if not exists %I on %s (%I)', idx, r.tbl, r.col);
 end loop;
end $$;
