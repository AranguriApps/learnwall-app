-- Stats for one user following the scoring rules (private entries count too).
create or replace function public.user_stats(p_user_id uuid)
returns table (score int, weekly_score int, current_streak int, longest_streak int, active_days int, logged_today boolean)
language sql stable security definer set search_path = '' as $$
  with p as (
    select (created_at at time zone timezone)::date as joined,
           (now() at time zone timezone)::date as today
    from public.profiles where id = p_user_id
  ),
  days as (
    select distinct e.entry_date as d
    from public.entries e cross join p
    where e.user_id = p_user_id and e.entry_date <= p.today
  ),
  runs as (
    select count(*)::int as len, max(d) as last_day
    from (select d, d - (row_number() over (order by d))::int as grp from days) s
    group by grp
  ),
  rv as (
    select r.reviewed_on as d, least(count(*), 3)::int as n
    from public.reviews r cross join p
    where r.user_id = p_user_id and r.reviewed_on <= p.today
    group by r.reviewed_on
  ),
  totals as (
    select
      (select count(*) from days)::int as active,
      greatest(0, (p.today - p.joined - 1)
        - (select count(*) from days where d > p.joined and d < p.today))::int as missed,
      (select coalesce(sum(len / 7), 0) from runs)::int * 20 as bonus,
      (select coalesce(max(len), 0) from runs)::int as longest,
      (select coalesce(max(len), 0) from runs where last_day >= p.today - 1)::int as current,
      (select coalesce(sum(n), 0) from rv)::int * 2 as recall_pts,
      (select coalesce(sum(n), 0) from rv where d >= p.today - 6)::int * 2 as recall_pts_w,
      exists (select 1 from days where d = p.today) as today_logged,
      (select count(*) from days where d >= p.today - 6)::int as active_w,
      greatest(0, (p.today - greatest(p.today - 6, p.joined + 1))
        - (select count(*) from days where d >= greatest(p.today - 6, p.joined + 1) and d < p.today))::int as missed_w
    from p
  )
  select greatest(0, 10 * active - 5 * missed + bonus + recall_pts),
         greatest(0, 10 * active_w - 5 * missed_w + recall_pts_w),
         current, longest, active, today_logged
  from totals;
$$;

-- Global (p_country null) or per-country leaderboard; p_period: 'all_time' | 'week'. Always includes the caller's row.
create or replace function public.get_leaderboard(p_country text default null, p_period text default 'all_time', p_limit int default 50)
returns table (rank int, user_id uuid, username text, display_name text, country_code text, avatar_color smallint, points int, current_streak int)
language sql stable security definer set search_path = '' as $$
  with scored as (
    select pr.id, pr.username, pr.display_name, pr.country_code, pr.avatar_color,
           case when p_period = 'week' then s.weekly_score else s.score end as points,
           s.current_streak
    from public.profiles pr
    cross join lateral public.user_stats(pr.id) s
    where p_country is null or pr.country_code = p_country
  ),
  ranked as (
    select rank() over (order by points desc, current_streak desc)::int as rnk, scored.* from scored
  )
  select rnk, id, username, display_name, country_code, avatar_color, points, current_streak
  from ranked
  where rnk <= p_limit or id = (select auth.uid())
  order by rnk, username;
$$;

-- Daily activity for the heatmap (private entries count too, without exposing content).
create or replace function public.get_activity(p_user_id uuid, p_weeks int default 16)
returns table (day date, entry_count int)
language sql stable security definer set search_path = '' as $$
  select e.entry_date, count(*)::int
  from public.entries e join public.profiles p on p.id = e.user_id
  where e.user_id = p_user_id
    and e.entry_date > (now() at time zone p.timezone)::date - (p_weeks * 7)
  group by e.entry_date order by e.entry_date;
$$;

-- Public profile with follower counts and whether the caller follows it.
create or replace function public.get_profile(p_username text)
returns table (id uuid, username text, display_name text, country_code text, university text, avatar_color smallint,
               followers int, following int, is_following boolean)
language sql stable security definer set search_path = '' as $$
  select p.id, p.username, p.display_name, p.country_code, p.university, p.avatar_color,
    (select count(*) from public.follows f where f.followee_id = p.id)::int,
    (select count(*) from public.follows f where f.follower_id = p.id)::int,
    exists (select 1 from public.follows f where f.follower_id = (select auth.uid()) and f.followee_id = p.id)
  from public.profiles p where p.username = lower(p_username);
$$;

-- Feed: the caller's entries plus public entries of followed users. SECURITY INVOKER: RLS applies.
create or replace function public.get_feed(p_before timestamptz default now(), p_limit int default 20)
returns table (entry_id uuid, created_at timestamptz, entry_date date, content text, open_question text, confidence smallint,
               author_id uuid, username text, display_name text, country_code text, avatar_color smallint,
               subject_id uuid, subject_name text, subject_color smallint, reaction_count int, reacted_by_me boolean)
language sql stable security invoker set search_path = '' as $$
  select e.id, e.created_at, e.entry_date, e.content, e.open_question, e.confidence,
         pr.id, pr.username, pr.display_name, pr.country_code, pr.avatar_color,
         s.id, s.name, s.color,
         (select count(*) from public.reactions r where r.entry_id = e.id)::int,
         exists (select 1 from public.reactions r where r.entry_id = e.id and r.user_id = (select auth.uid()))
  from public.entries e
  join public.profiles pr on pr.id = e.user_id
  join public.subjects s on s.id = e.subject_id
  where e.created_at < p_before
    and (e.user_id = (select auth.uid())
         or e.user_id in (select f.followee_id from public.follows f where f.follower_id = (select auth.uid())))
  order by e.created_at desc
  limit p_limit;
$$;

-- Entries of one author, optionally filtered by subject. SECURITY INVOKER: RLS hides other users' private entries.
create or replace function public.get_profile_entries(p_user_id uuid, p_subject_id uuid default null,
                                                      p_before timestamptz default now(), p_limit int default 20)
returns table (entry_id uuid, created_at timestamptz, entry_date date, content text, open_question text, confidence smallint,
               author_id uuid, username text, display_name text, country_code text, avatar_color smallint,
               subject_id uuid, subject_name text, subject_color smallint, reaction_count int, reacted_by_me boolean)
language sql stable security invoker set search_path = '' as $$
  select e.id, e.created_at, e.entry_date, e.content, e.open_question, e.confidence,
         pr.id, pr.username, pr.display_name, pr.country_code, pr.avatar_color,
         s.id, s.name, s.color,
         (select count(*) from public.reactions r where r.entry_id = e.id)::int,
         exists (select 1 from public.reactions r where r.entry_id = e.id and r.user_id = (select auth.uid()))
  from public.entries e
  join public.profiles pr on pr.id = e.user_id
  join public.subjects s on s.id = e.subject_id
  where e.user_id = p_user_id
    and (p_subject_id is null or e.subject_id = p_subject_id)
    and e.created_at < p_before
  order by e.created_at desc
  limit p_limit;
$$;

revoke execute on all functions in schema public from public, anon;
grant execute on all functions in schema public to authenticated;
