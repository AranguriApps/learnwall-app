-- Demo data for LearnWall. Run once against a project with the migrations applied:
--   supabase db query --linked -f supabase/seed/demo_seed.sql
-- It is idempotent: demo users are deleted (cascade) and recreated.
-- Judges sign in with demo@learnwall.study / learnwall-demo. Bot accounts get random passwords.

do $$
declare
  u record;
  subj record;
  d date;
  today date;
  joined date;
  sid uuid;
  sn record;
  eid uuid;
  n int;
  conf int;
  subject_ids uuid[];
begin
  perform setseed(0.42);

  delete from auth.users where email like '%@learnwall.study';

  create temp table seed_users (
    id uuid, email text, username text, display_name text, country text, university text,
    tz text, color int, consistency float, subjects text[], is_judge boolean
  ) on commit drop;

  insert into seed_users values
  (gen_random_uuid(), 'demo@learnwall.study', 'lucia_learns', 'Lucía Fernández', 'AR', 'Universidad de Buenos Aires', 'America/Argentina/Buenos_Aires', 0, 0.78, array['Operating Systems', 'Databases', 'Kotlin Coroutines'], true),
  (gen_random_uuid(), 'mateo@learnwall.study', 'mateo_dev', 'Mateo Gómez', 'AR', 'UTN Buenos Aires', 'America/Argentina/Buenos_Aires', 1, 0.93, array['Operating Systems', 'Computer Networks'], false),
  (gen_random_uuid(), 'sofia@learnwall.study', 'sofi_codes', 'Sofía Romero', 'AR', 'Universidad Nacional de Córdoba', 'America/Argentina/Cordoba', 6, 0.90, array['Linear Algebra', 'Algorithms', 'English B2'], false),
  (gen_random_uuid(), 'tomas@learnwall.study', 'tomi_byte', 'Tomás Díaz', 'AR', 'Universidad Nacional de La Plata', 'America/Argentina/Buenos_Aires', 3, 0.40, array['Databases', 'Discrete Math'], false),
  (gen_random_uuid(), 'ana@learnwall.study', 'ana_souza', 'Ana Souza', 'BR', 'Universidade de São Paulo', 'America/Sao_Paulo', 2, 0.95, array['Algorithms', 'Linear Algebra'], false),
  (gen_random_uuid(), 'diego@learnwall.study', 'diego_mx', 'Diego Hernández', 'MX', 'UNAM', 'America/Mexico_City', 4, 0.65, array['Computer Networks', 'Databases'], false),
  (gen_random_uuid(), 'lucas@learnwall.study', 'lucas_es', 'Lucas Martín', 'ES', 'Universidad Politécnica de Madrid', 'Europe/Madrid', 5, 0.55, array['Discrete Math', 'Kotlin Coroutines'], false),
  (gen_random_uuid(), 'emma@learnwall.study', 'emma_learns', 'Emma Johnson', 'US', 'University of Michigan', 'America/Detroit', 7, 0.70, array['Algorithms', 'Operating Systems'], false),
  (gen_random_uuid(), 'priya@learnwall.study', 'priya_k', 'Priya Sharma', 'IN', 'IIT Bombay', 'Asia/Kolkata', 2, 0.60, array['Linear Algebra', 'Computer Networks'], false),
  (gen_random_uuid(), 'chidi@learnwall.study', 'chidi_o', 'Chidi Okafor', 'NG', 'University of Lagos', 'Africa/Lagos', 1, 0.50, array['Databases', 'English B2'], false),
  (gen_random_uuid(), 'kasia@learnwall.study', 'kasia_pl', 'Kasia Nowak', 'PL', 'Warsaw University of Technology', 'Europe/Warsaw', 6, 0.92, array['Kotlin Coroutines', 'Algorithms'], false),
  (gen_random_uuid(), 'jonas@learnwall.study', 'jonas_de', 'Jonas Becker', 'DE', 'TU München', 'Europe/Berlin', 5, 0.45, array['Operating Systems', 'Discrete Math'], false),
  (gen_random_uuid(), 'yuki@learnwall.study', 'yuki_t', 'Yuki Tanaka', 'JP', 'University of Tokyo', 'Asia/Tokyo', 3, 0.75, array['Linear Algebra', 'Kotlin Coroutines'], false),
  (gen_random_uuid(), 'valen@learnwall.study', 'valen_co', 'Valentina Ríos', 'CO', 'Universidad de los Andes', 'America/Bogota', 0, 0.35, array['English B2', 'Databases'], false);

  for u in select * from seed_users loop
    today := (now() at time zone u.tz)::date;
    joined := today - 45;

    insert into auth.users (instance_id, id, aud, role, email, encrypted_password, email_confirmed_at,
      raw_app_meta_data, raw_user_meta_data, created_at, updated_at,
      confirmation_token, recovery_token, email_change_token_new, email_change)
    values ('00000000-0000-0000-0000-000000000000', u.id, 'authenticated', 'authenticated', u.email,
      extensions.crypt(case when u.is_judge then 'learnwall-demo' else gen_random_uuid()::text end, extensions.gen_salt('bf')),
      now(), '{"provider":"email","providers":["email"]}', '{}',
      joined::timestamptz, joined::timestamptz, '', '', '', '');
    insert into auth.identities (id, user_id, identity_data, provider, provider_id, last_sign_in_at, created_at, updated_at)
    values (gen_random_uuid(), u.id, jsonb_build_object('sub', u.id::text, 'email', u.email, 'email_verified', true),
      'email', u.id::text, now(), joined::timestamptz, joined::timestamptz);

    insert into public.profiles (id, username, display_name, country_code, university, avatar_color, timezone, created_at)
    values (u.id, u.username, u.display_name, u.country, u.university, u.color, u.tz,
      (joined + time '10:00') at time zone u.tz);

    subject_ids := array[]::uuid[];
    for n in 1 .. array_length(u.subjects, 1) loop
      insert into public.subjects (user_id, name, kind, color, icon, exam_date, created_at)
      values (u.id, u.subjects[n],
        (case when u.subjects[n] in ('Kotlin Coroutines', 'English B2') then 'self_study' else 'course' end)::public.subject_kind,
        (u.color + n * 2) % 8,
        case when u.subjects[n] in ('Kotlin Coroutines', 'English B2') then 'menu_book' else 'school' end,
        case when n = 1 then today + 12 when n = 2 and u.subjects[n] not in ('Kotlin Coroutines', 'English B2') then today + 26 else null end,
        (joined + time '10:05') at time zone u.tz)
      returning id into sid;
      subject_ids := subject_ids || sid;
    end loop;

    -- Daily entries. The judge account keeps a 10 day streak that ends yesterday and has nothing today.
    d := joined + 1;
    while d <= today loop
      if (u.is_judge and d = today) then
        d := d + 1;
        continue;
      end if;
      if (u.is_judge and d >= today - 10) or random() < u.consistency then
        for n in 1 .. (case when random() < 0.2 then 2 else 1 end) loop
          sid := subject_ids[1 + floor(random() * array_length(subject_ids, 1))::int];
          select * into subj from public.subjects where id = sid;
          select * into sn from private.demo_snippets
          where position(lower(subject_keyword) in lower(subj.name)) > 0 order by random() limit 1;
          conf := case when u.is_judge and n = 1 and subj.name = 'Operating Systems' then 2 + floor(random() * 2)::int
                       else 2 + floor(random() * 4)::int end;
          insert into public.entries (user_id, subject_id, entry_date, created_at, content, open_question, confidence, visibility)
          values (u.id, sid, d, (d + time '08:00' + (random() * interval '14 hours')) at time zone u.tz,
            sn.content, sn.open_question, conf,
            (case when random() < 0.1 then 'private' else 'public' end)::public.entry_visibility)
          returning id into eid;
          -- About half of the older notes were already recalled once.
          if d < today - 4 and random() < 0.5 then
            insert into public.reviews (user_id, entry_id, reviewed_on, result, created_at)
            values (u.id, eid, d + 1,
              (case when random() < (case when u.is_judge then 0.55 else 0.75 end) then 'remembered' else 'forgot' end)::public.review_result,
              (d + 1 + time '21:00') at time zone u.tz)
            on conflict do nothing;
          end if;
        end loop;
      end if;
      d := d + 1;
    end loop;

    insert into private.demo_users (user_id, is_judge_account) values (u.id, u.is_judge);
  end loop;

  -- The judge account follows eight learners; bots follow a few people each.
  insert into public.follows (follower_id, followee_id)
  select j.id, o.id from seed_users j cross join lateral (
    select id from seed_users where not is_judge order by random() limit 8) o
  where j.is_judge;
  insert into public.follows (follower_id, followee_id)
  select a.id, b.id from seed_users a join seed_users b on a.id <> b.id
  where not a.is_judge and random() < 0.3
  on conflict do nothing;

  -- Reactions on public entries from the last two weeks.
  insert into public.reactions (entry_id, user_id, created_at)
  select e.id, r.id, e.created_at + interval '2 hours'
  from public.entries e
  join seed_users r on r.id <> e.user_id and not r.is_judge
  where e.user_id in (select id from seed_users) and e.visibility = 'public'
    and e.created_at > now() - interval '14 days' and random() < 0.12
  on conflict do nothing;
end $$;
