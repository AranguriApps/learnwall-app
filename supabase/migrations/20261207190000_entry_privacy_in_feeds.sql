-- Feed and profile entries also return whether a note is private, so authors can tell their private notes apart.
-- The return type changes, so the functions are dropped and created again.
drop function if exists public.get_feed(timestamptz, int);
drop function if exists public.get_profile_entries(uuid, uuid, timestamptz, int);

create or replace function public.get_feed(p_before timestamptz default now(), p_limit int default 20)
returns table (entry_id uuid, created_at timestamptz, entry_date date, content text, open_question text, confidence smallint,
               author_id uuid, username text, display_name text, country_code text, avatar_color smallint,
               subject_id uuid, subject_name text, subject_color smallint, reaction_count int, reacted_by_me boolean,
               is_private boolean)
language sql stable security invoker set search_path = '' as $$
  select e.id, e.created_at, e.entry_date, e.content, e.open_question, e.confidence,
         pr.id, pr.username, pr.display_name, pr.country_code, pr.avatar_color,
         s.id, s.name, s.color,
         (select count(*) from public.reactions r where r.entry_id = e.id)::int,
         exists (select 1 from public.reactions r where r.entry_id = e.id and r.user_id = (select auth.uid())),
         e.visibility = 'private'
  from public.entries e
  join public.profiles pr on pr.id = e.user_id
  join public.subjects s on s.id = e.subject_id
  where e.created_at < p_before
    and (e.user_id = (select auth.uid())
         or e.user_id in (select f.followee_id from public.follows f where f.follower_id = (select auth.uid())))
  order by e.created_at desc
  limit p_limit;
$$;

create or replace function public.get_profile_entries(p_user_id uuid, p_subject_id uuid default null,
                                                      p_before timestamptz default now(), p_limit int default 20)
returns table (entry_id uuid, created_at timestamptz, entry_date date, content text, open_question text, confidence smallint,
               author_id uuid, username text, display_name text, country_code text, avatar_color smallint,
               subject_id uuid, subject_name text, subject_color smallint, reaction_count int, reacted_by_me boolean,
               is_private boolean)
language sql stable security invoker set search_path = '' as $$
  select e.id, e.created_at, e.entry_date, e.content, e.open_question, e.confidence,
         pr.id, pr.username, pr.display_name, pr.country_code, pr.avatar_color,
         s.id, s.name, s.color,
         (select count(*) from public.reactions r where r.entry_id = e.id)::int,
         exists (select 1 from public.reactions r where r.entry_id = e.id and r.user_id = (select auth.uid())),
         e.visibility = 'private'
  from public.entries e
  join public.profiles pr on pr.id = e.user_id
  join public.subjects s on s.id = e.subject_id
  where e.user_id = p_user_id
    and (p_subject_id is null or e.subject_id = p_subject_id)
    and e.created_at < p_before
  order by e.created_at desc
  limit p_limit;
$$;

revoke execute on function public.get_feed(timestamptz, int) from public, anon;
revoke execute on function public.get_profile_entries(uuid, uuid, timestamptz, int) from public, anon;
grant execute on function public.get_feed(timestamptz, int) to authenticated;
grant execute on function public.get_profile_entries(uuid, uuid, timestamptz, int) to authenticated;
