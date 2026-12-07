alter table public.profiles enable row level security;
alter table public.subjects enable row level security;
alter table public.entries enable row level security;
alter table public.follows enable row level security;
alter table public.reactions enable row level security;
alter table public.study_guides enable row level security;
alter table public.reviews enable row level security;

create policy reviews_read on public.reviews for select to authenticated using (user_id = (select auth.uid()));
create policy reviews_insert on public.reviews for insert to authenticated with check (true); -- the trigger sets user_id and validates the entry

create policy profiles_read on public.profiles for select to authenticated using (true);
create policy profiles_insert on public.profiles for insert to authenticated with check (id = (select auth.uid()));
create policy profiles_update on public.profiles for update to authenticated
  using (id = (select auth.uid())) with check (id = (select auth.uid()));

create policy subjects_read on public.subjects for select to authenticated using (true);
create policy subjects_write on public.subjects for all to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));

create policy entries_read on public.entries for select to authenticated
  using (user_id = (select auth.uid()) or visibility = 'public');
create policy entries_insert on public.entries for insert to authenticated with check (true); -- the trigger sets user_id
create policy entries_delete on public.entries for delete to authenticated using (user_id = (select auth.uid()));
-- no update policy: entries are immutable

create policy follows_read on public.follows for select to authenticated using (true);
create policy follows_insert on public.follows for insert to authenticated with check (follower_id = (select auth.uid()));
create policy follows_delete on public.follows for delete to authenticated using (follower_id = (select auth.uid()));

create policy reactions_read on public.reactions for select to authenticated using (true);
create policy reactions_insert on public.reactions for insert to authenticated
  with check (user_id = (select auth.uid()) and exists (select 1 from public.entries e where e.id = entry_id));
create policy reactions_delete on public.reactions for delete to authenticated using (user_id = (select auth.uid()));

create policy study_guides_read on public.study_guides for select to authenticated using (user_id = (select auth.uid()));
-- inserts are done by the Edge Function with the service role
