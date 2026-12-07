create schema if not exists private;
revoke all on schema private from public, anon, authenticated;

create type public.subject_kind as enum ('course', 'self_study');
create type public.entry_visibility as enum ('public', 'private');

create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  username text not null unique check (username ~ '^[a-z0-9_]{3,20}$'),
  display_name text not null check (char_length(display_name) between 1 and 40),
  country_code text not null check (country_code ~ '^[A-Z]{2}$'),
  university text check (char_length(university) <= 80),
  avatar_color smallint not null default 0 check (avatar_color between 0 and 7),
  timezone text not null default 'UTC',
  created_at timestamptz not null default now()
);
create index profiles_country_idx on public.profiles (country_code);

create table public.subjects (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid() references public.profiles (id) on delete cascade,
  name text not null check (char_length(name) between 1 and 60),
  kind public.subject_kind not null default 'course',
  color smallint not null default 0 check (color between 0 and 7),
  icon text not null default 'menu_book',
  exam_date date,
  archived boolean not null default false,
  created_at timestamptz not null default now()
);
create index subjects_user_idx on public.subjects (user_id);

create table public.entries (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid() references public.profiles (id) on delete cascade,
  subject_id uuid not null references public.subjects (id) on delete cascade,
  entry_date date not null,
  content text not null check (char_length(content) between 80 and 1500),
  open_question text check (char_length(open_question) <= 200),
  confidence smallint not null check (confidence between 1 and 5),
  visibility public.entry_visibility not null default 'public',
  created_at timestamptz not null default now()
);
create index entries_user_date_idx on public.entries (user_id, entry_date desc);
create index entries_subject_idx on public.entries (subject_id, created_at);
create index entries_created_idx on public.entries (created_at desc);

create table public.follows (
  follower_id uuid not null references public.profiles (id) on delete cascade,
  followee_id uuid not null references public.profiles (id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (follower_id, followee_id),
  check (follower_id <> followee_id)
);
create index follows_followee_idx on public.follows (followee_id);

create table public.reactions (
  entry_id uuid not null references public.entries (id) on delete cascade,
  user_id uuid not null default auth.uid() references public.profiles (id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (entry_id, user_id)
);

create table public.study_guides (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  subject_id uuid not null references public.subjects (id) on delete cascade,
  from_date date not null,
  to_date date not null,
  entry_count int not null,
  content jsonb not null,
  created_at timestamptz not null default now()
);
create index study_guides_subject_idx on public.study_guides (subject_id, created_at desc);

create type public.review_result as enum ('remembered', 'forgot');

create table public.reviews (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid() references public.profiles (id) on delete cascade,
  entry_id uuid not null references public.entries (id) on delete cascade,
  reviewed_on date not null,
  result public.review_result not null,
  created_at timestamptz not null default now(),
  unique (entry_id, reviewed_on)
);
create index reviews_user_day_idx on public.reviews (user_id, reviewed_on desc);

-- The server decides the entry date (anti-cheat). With the service role (seed, cron) auth.uid() is null and the sent value is kept.
create or replace function private.prepare_entry()
returns trigger language plpgsql security definer set search_path = '' as $$
begin
  if auth.uid() is not null then
    new.user_id := auth.uid();
    new.created_at := now();
    select (now() at time zone p.timezone)::date into new.entry_date
    from public.profiles p where p.id = new.user_id;
  end if;
  if not exists (select 1 from public.subjects s where s.id = new.subject_id and s.user_id = new.user_id) then
    raise exception 'Subject does not belong to the author';
  end if;
  return new;
end $$;

create trigger entries_prepare before insert on public.entries
for each row execute function private.prepare_entry();

-- Same for reviews: server date, and only on the reviewer's own entries.
create or replace function private.prepare_review()
returns trigger language plpgsql security definer set search_path = '' as $$
begin
  if auth.uid() is not null then
    new.user_id := auth.uid();
    new.created_at := now();
    select (now() at time zone p.timezone)::date into new.reviewed_on
    from public.profiles p where p.id = new.user_id;
  end if;
  if not exists (select 1 from public.entries e where e.id = new.entry_id and e.user_id = new.user_id) then
    raise exception 'Entry does not belong to the reviewer';
  end if;
  return new;
end $$;

create trigger reviews_prepare before insert on public.reviews
for each row execute function private.prepare_review();
