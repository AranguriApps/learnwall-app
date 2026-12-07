-- Demo data for LearnWall. Run once against a project with the migrations applied:
--   supabase db query --linked -f supabase/seed/demo_seed.sql
-- It is idempotent: demo users are deleted (cascade) and recreated.
-- Judges sign in with demo@learnwall.study / learnwall-demo. test@learnwall.study / learnwall-test is a second
-- account with the same kind of history, for manual testing without touching the judges' account.
-- Bot accounts get random passwords.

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
  (gen_random_uuid(), 'demo@learnwall.study', 'joni_aranguri', 'Jonathan Aranguri', 'AR', 'Universidad Nacional de La Matanza', 'America/Argentina/Buenos_Aires', 0, 0.78, array['Operating Systems', 'Databases', 'Kotlin Coroutines'], true),
  (gen_random_uuid(), 'test@learnwall.study', 'martu_learns', 'Martina López', 'AR', 'Universidad Nacional de La Matanza', 'America/Argentina/Buenos_Aires', 6, 0.80, array['Operating Systems', 'Databases', 'Discrete Math'], true),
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
      extensions.crypt(case u.email when 'demo@learnwall.study' then 'learnwall-demo'
                                   when 'test@learnwall.study' then 'learnwall-test'
                                   else gen_random_uuid()::text end, extensions.gen_salt('bf')),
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
          select * into sn from private.pick_demo_snippet(u.id, subj.name);
          conf := case when u.is_judge and n = 1 and subj.name = 'Operating Systems' then 2 + floor(random() * 2)::int
                       else 2 + floor(random() * 4)::int end;
          insert into public.entries (user_id, subject_id, entry_date, created_at, content, open_question, confidence, visibility)
          values (u.id, sid, d, least((d + time '08:00' + (random() * interval '14 hours')) at time zone u.tz, now() - random() * interval '3 hours'),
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

  -- A ready made study guide for the judge account, so the AI feature can be seen even before generating a new one.
  insert into public.study_guides (user_id, subject_id, from_date, to_date, entry_count, content, created_at)
  select j.id, s.id, min(e.entry_date), max(e.entry_date), count(e.id),
    '{"summary": "Your Databases notes cover three big ideas: how data is organized, how queries run fast, and how concurrent transactions stay correct. Normalization (up to third normal form) removes duplicated facts so updates cannot leave the data inconsistent. Indexes, mostly B+ trees, keep keys sorted so lookups and range queries avoid full scans, and composite indexes only help when the query matches their column order. EXPLAIN ANALYZE is your tool to confirm which plan Postgres really chose. On the correctness side, ACID transactions and isolation levels decide what each transaction can see; Postgres implements this with MVCC snapshots, so readers do not block writers. Locks can still deadlock, and the database resolves that by aborting one transaction. Finally, SQL features like LEFT JOIN, window functions and CTEs let you express reports such as leaderboards without moving logic into the app, while row level security keeps every query limited to the rows a user may see.", "keyConcepts": [{"title": "Third normal form", "explanation": "Every non-key attribute must depend on the key, the whole key and nothing but the key. This removes update, insert and delete anomalies caused by storing the same fact twice."}, {"title": "B+ tree indexes", "explanation": "Keys are kept sorted and leaves are linked, so equality and range queries are logarithmic. An index on created_at lets ORDER BY created_at DESC LIMIT 20 read just a few pages."}, {"title": "Composite index column order", "explanation": "An index on (user_id, created_at) serves filters on user_id and sorting by date within a user. It cannot help a query that filters only by created_at, because the first column is not constrained."}, {"title": "ACID and isolation levels", "explanation": "Isolation levels trade correctness for concurrency. Read committed avoids dirty reads but still allows non-repeatable reads; serializable behaves as if transactions ran one at a time."}, {"title": "MVCC", "explanation": "Each transaction reads a consistent snapshot, so readers and writers do not block each other. Old row versions stay around until VACUUM removes them."}, {"title": "Window functions", "explanation": "row_number(), rank() and dense_rank() compute values over a set of rows without collapsing them like GROUP BY. Note: rank() leaves gaps after ties, while dense_rank() does not."}, {"title": "Row level security", "explanation": "Policies add conditions to every query on a table, so the client can never read or write rows it should not. Security lives in the database instead of in app code."}], "glossary": [{"term": "Normalization", "definition": "Structuring tables so each fact is stored once."}, {"term": "B+ tree", "definition": "Balanced tree index with sorted keys and linked leaves."}, {"term": "Dirty read", "definition": "Reading data written by a transaction that has not committed yet."}, {"term": "MVCC", "definition": "Multi-version concurrency control: readers see a snapshot while writers create new row versions."}, {"term": "Deadlock", "definition": "Two transactions each waiting for a lock the other one holds."}, {"term": "LEFT JOIN", "definition": "Join that keeps every row of the left table, filling missing matches with NULL."}, {"term": "CTE", "definition": "A named subquery introduced with WITH, optionally recursive."}, {"term": "EXPLAIN ANALYZE", "definition": "Runs a query and shows the real plan with timings."}], "quiz": [{"question": "Why does an index on created_at make ''ORDER BY created_at DESC LIMIT 20'' fast?", "answer": "The B+ tree already stores keys in order, so Postgres reads the last 20 entries of the index instead of sorting the whole table."}, {"question": "Which anomaly does read committed still allow?", "answer": "Non-repeatable reads: reading the same row twice in one transaction can return different values if another transaction committed in between."}, {"question": "You have an index on (user_id, created_at). Will it help ''WHERE created_at > now() - interval 1 day''?", "answer": "Not efficiently, because the first column of the index, user_id, is not constrained."}, {"question": "What happens when two transactions deadlock in Postgres?", "answer": "The database detects the cycle and aborts one transaction, which the application should retry."}, {"question": "How is rank() different from dense_rank() when there are ties?", "answer": "rank() skips positions after a tie (1, 1, 3), while dense_rank() does not (1, 1, 2)."}, {"question": "Why can a condition on the right table in the WHERE clause break a LEFT JOIN?", "answer": "Rows without a match have NULLs on the right side, and the WHERE condition filters them out, turning it into an inner join. Put the condition in ON instead."}, {"question": "What does MVCC give readers?", "answer": "A consistent snapshot of the data, so they never wait for writers and never see uncommitted changes."}, {"question": "What problem does third normal form solve?", "answer": "Update anomalies caused by storing the same fact in several rows."}], "openQuestions": [{"question": "When is a hash index better than a B+ tree?", "hint": "Think about which query shapes need order and which only need equality."}, {"question": "What is the difference between rank and dense_rank?", "hint": "Write three scores with a tie and number them both ways."}, {"question": "How many columns are too many for one index?", "hint": "Every extra column makes writes slower and the index bigger; check which queries actually use the later columns."}, {"question": "Does RLS slow down queries with many policies?", "hint": "Policies become extra WHERE conditions, so look at whether those conditions can use an index."}]}'::jsonb, now() - interval '2 days'
  from seed_users j
  join public.subjects s on s.user_id = j.id and s.name = 'Databases'
  join public.entries e on e.subject_id = s.id
  where j.is_judge
  group by j.id, s.id;
end $$;
