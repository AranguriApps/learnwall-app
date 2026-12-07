-- More demo notes per subject, and pick the note a demo user has used the least so timelines do not repeat.

insert into private.demo_snippets (subject_keyword, content, open_question) values
('Operating Systems', 'A process has its own address space; threads share it. That makes threads cheap to create and to switch, but a bug in one thread can corrupt memory for all of them.', null),
('Operating Systems', 'Page replacement: FIFO is simple but suffers Belady''s anomaly, LRU is great but expensive to track exactly, so real systems approximate it with the clock algorithm and a reference bit.', 'Why exactly does FIFO get worse with more frames?'),
('Operating Systems', 'A race condition happens when the result depends on the timing of threads. Two threads doing counter++ can lose updates because read, increment and write are three separate steps.', null),
('Operating Systems', 'A context switch saves the registers and program counter of one process in its PCB and loads another. It is pure overhead, which is why schedulers try not to switch too often.', null),
('Operating Systems', 'Multilevel feedback queues reward interactive processes: a job that uses its whole quantum drops to a lower priority queue, while one that blocks for I/O stays on top.', 'How does the scheduler avoid starving the bottom queue?'),
('Operating Systems', 'System calls are the door between user mode and kernel mode. A trap switches the CPU to kernel mode, the kernel does the privileged work and returns the result to the process.', null),
('Operating Systems', 'File systems keep metadata in inodes: size, permissions and pointers to data blocks. Direct pointers cover small files and indirect blocks let one inode address huge files.', null),
('Linear Algebra', 'A linear transformation is fully defined by what it does to a basis. The columns of its matrix are exactly the images of the basis vectors, which makes building the matrix easy.', null),
('Linear Algebra', 'The determinant measures how a matrix scales area or volume. If it is zero the transformation squashes space into a lower dimension, so the matrix has no inverse.', 'Why does the sign of the determinant mean orientation?'),
('Linear Algebra', 'Gram-Schmidt turns any basis into an orthonormal one by subtracting projections step by step. QR decomposition is the same idea written as matrices.', null),
('Linear Algebra', 'A system Ax = b has a solution only if b is in the column space of A. If the null space is not trivial and there is one solution, there are infinitely many.', null),
('Linear Algebra', 'Least squares finds the x that makes Ax as close as possible to b when there is no exact solution. The normal equations AᵀAx = Aᵀb give it directly.', 'When is AᵀA not invertible in practice?'),
('Linear Algebra', 'Change of basis: P converts coordinates from the new basis to the old one, and P⁻¹ goes back. Similar matrices are the same transformation seen in different bases.', null),
('Linear Algebra', 'Symmetric matrices always have real eigenvalues and orthogonal eigenvectors. That is the spectral theorem, and it is why PCA works on covariance matrices.', null),
('Databases', 'A transaction deadlock happens when two transactions wait for each other''s locks. Databases detect the cycle and abort one of them, so the application must be ready to retry.', null),
('Databases', 'Row level security in Postgres adds a WHERE clause to every query based on policies. The app can never read rows it should not see, even if the client code is wrong.', 'Does RLS slow down queries with many policies?'),
('Databases', 'EXPLAIN ANALYZE shows the real query plan with timings. A sequential scan on a big table usually means a missing index or a condition the index cannot use.', null),
('Databases', 'MVCC lets readers and writers not block each other: every transaction sees a snapshot, and old row versions are cleaned later by VACUUM.', null),
('Databases', 'A composite index on (user_id, created_at) helps queries that filter by user and sort by date, but not queries that only filter by date. Column order matters.', 'How many columns are too many for one index?'),
('Databases', 'Foreign keys with ON DELETE CASCADE remove dependent rows automatically. It keeps the data consistent but can delete much more than expected if used carelessly.', null),
('Databases', 'A CTE with WITH makes complex queries readable by naming intermediate results. Recursive CTEs can walk trees, like an org chart or a comment thread.', null),
('Networks', 'HTTP is stateless, so cookies or tokens carry the session. HTTPS adds TLS underneath: a handshake agrees on keys and then everything is encrypted.', null),
('Networks', 'UDP sends datagrams without a connection, order or retries. It is perfect for games and video calls, where a late packet is worse than a lost one.', null),
('Networks', 'The OSI model has seven layers but the internet really uses four: link, internet, transport and application. Each layer only talks to the one above and below it.', 'Where does TLS fit in the OSI model?'),
('Networks', 'ARP maps IP addresses to MAC addresses inside a local network. A host broadcasts who has this IP, and the owner replies with its MAC.', null),
('Networks', 'Routing with link state (OSPF) gives every router the full map and runs Dijkstra. Distance vector (RIP) only shares distances with neighbors and can count to infinity.', null),
('Networks', 'DHCP gives a new device an IP with four messages: discover, offer, request and acknowledge. Leases expire so unused addresses return to the pool.', null),
('Networks', 'Flow control and congestion control are different: flow control protects the receiver with the advertised window, congestion control protects the network.', 'How does the sender learn about congestion without explicit signals?'),
('Algorithms', 'Big O describes how cost grows, not exact time. An O(n log n) algorithm with a huge constant can lose to O(n²) for small inputs, which is why sorts switch to insertion sort for tiny arrays.', null),
('Algorithms', 'Binary search needs a sorted array and halves the range each step. The tricky part is the boundaries: I write the invariant first and then the loop.', null),
('Algorithms', 'A greedy algorithm picks the best local option and never looks back. It works for interval scheduling by earliest finish time but fails for coin change with odd denominations.', 'How do I prove a greedy choice is safe?'),
('Algorithms', 'Topological sort orders a DAG so every edge goes forward. Kahn''s algorithm repeatedly removes nodes with no incoming edges; if some remain, there is a cycle.', null),
('Algorithms', 'Hash tables give O(1) average lookups, but a bad hash function or adversarial keys can make every key collide and degrade to O(n).', null),
('Algorithms', 'The knapsack problem with integer weights is solved with a DP table of items by capacity. It is pseudo-polynomial: fast for small capacities, slow for huge ones.', 'Why is pseudo-polynomial not really polynomial?'),
('Algorithms', 'Heaps keep the min or max at the root with O(log n) insert and extract. Building a heap from an array is O(n), not O(n log n), which surprised me.', null),
('Kotlin', 'Flows are cold: nothing runs until someone collects. Operators like map and filter just build a pipeline, and collect is what actually starts the work.', null),
('Kotlin', 'Cancellation in coroutines is cooperative. A loop that never calls a suspend function or checks isActive will keep running even after its scope is cancelled.', 'Should I call ensureActive() inside every loop?'),
('Kotlin', 'Data classes generate equals, hashCode, toString and copy. Using copy with immutable state makes UI updates predictable: I never mutate, I replace.', null),
('Kotlin', 'expect and actual let common code declare an API that each platform implements. The less I need them, the more code is truly shared across targets.', null),
('Kotlin', 'Extension functions add behavior to a type without inheriting from it. They are resolved statically, so they cannot override a member with the same name.', null),
('Kotlin', 'Result and runCatching turn exceptions into values. I can map errors at the data layer and keep the UI free of try/catch blocks.', 'Does runCatching also catch CancellationException?'),
('Kotlin', 'Scope functions: let for null checks and transformations, apply to configure an object, also for side effects, run and with to group calls on a receiver.', null),
('Discrete', 'Modular arithmetic: a ≡ b (mod n) when n divides a − b. It powers hash functions, checksums and RSA, where everything happens modulo a big number.', null),
('Discrete', 'Truth tables prove logical equivalences. De Morgan''s laws say not (A and B) equals (not A) or (not B), which I use all the time to simplify if conditions.', null),
('Discrete', 'A tree with n vertices always has n − 1 edges and exactly one path between any two vertices. Adding any edge creates a cycle.', 'Why does removing an edge always disconnect a tree?'),
('Discrete', 'Recurrence relations like T(n) = 2T(n/2) + n describe divide and conquer. The master theorem gives O(n log n) without unrolling the recursion by hand.', null),
('Discrete', 'Inclusion-exclusion counts unions without double counting: |A ∪ B| = |A| + |B| − |A ∩ B|. With three sets I add back the triple intersection.', null),
('Discrete', 'Graph coloring assigns colors so neighbors differ. Scheduling exams without conflicts is exactly a coloring problem, and the chromatic number is the minimum number of slots.', 'Is there a fast algorithm for the chromatic number?'),
('Discrete', 'Countable sets can be listed one by one. The rationals are countable, but Cantor''s diagonal argument shows the reals are not.', null),
('English', 'Passive voice puts the focus on the action: "The report was written last week." It is useful in technical writing when who did it is not important.', null),
('English', 'Relative clauses: "which" adds extra information with commas, "that" defines which thing I mean. "The laptop that I bought" is not the same as "The laptop, which I bought,".', 'Can I use which in defining clauses in American English?'),
('English', 'Used to describes past habits that stopped: "I used to work nights." Be used to means being familiar: "I am used to working nights." The -ing form changes everything.', null),
('English', 'Collocations sound natural: we make a decision, do homework, take a break and pay attention. Translating word by word from Spanish gives the wrong verb.', null),
('English', 'Modal verbs for deduction: must for strong certainty, might or could for possibility, can''t for impossibility. "She must be at work, her car is gone."', null),
('English', 'Gerund or infinitive: enjoy and avoid take -ing, want and decide take to. Some verbs like stop change meaning: stop smoking versus stop to smoke.', 'Is there a rule or do I just memorize them?'),
('English', 'In formal emails I open with "I am writing to" and close with "I look forward to hearing from you." Contractions are fine with colleagues but not with a new client.', null);

create or replace function private.keep_demo_alive()
returns void language plpgsql security definer set search_path = '' as $$
declare
  u record;
  s record;
  sn record;
  yesterday date;
begin
  for u in
    select d.user_id, d.is_judge_account, p.timezone
    from private.demo_users d join public.profiles p on p.id = d.user_id
  loop
    yesterday := (now() at time zone u.timezone)::date - 1;
    if not exists (select 1 from public.entries e where e.user_id = u.user_id and e.entry_date = yesterday) then
      select * into s from public.subjects
      where user_id = u.user_id and not archived order by random() limit 1;
      if s.id is null then
        continue;
      end if;
      select * into sn from private.pick_demo_snippet(u.user_id, s.name);
      insert into public.entries (user_id, subject_id, entry_date, created_at, content, open_question, confidence)
      values (u.user_id, s.id, yesterday, (yesterday + time '20:30') at time zone u.timezone,
              sn.content, sn.open_question, 2 + floor(random() * 4)::int);
    end if;
    if not u.is_judge_account then
      insert into public.reviews (user_id, entry_id, reviewed_on, result, created_at)
      select u.user_id, e.id, yesterday,
             (case when random() < 0.75 then 'remembered' else 'forgot' end)::public.review_result, now()
      from public.entries e
      where e.user_id = u.user_id and e.entry_date < yesterday
        and not exists (select 1 from public.reviews r where r.user_id = u.user_id and r.reviewed_on = yesterday)
      order by random() limit 2
      on conflict do nothing;
    end if;
  end loop;
end $$;

-- The snippet for a subject that this user has written the fewest times (falls back to any snippet).
create or replace function private.pick_demo_snippet(p_user_id uuid, p_subject_name text)
returns setof private.demo_snippets language sql volatile security definer set search_path = '' as $$
  select sn.* from private.demo_snippets sn
  order by
    (position(lower(sn.subject_keyword) in lower(p_subject_name)) = 0),
    (select count(*) from public.entries e where e.user_id = p_user_id and e.content = sn.content),
    random()
  limit 1;
$$;
