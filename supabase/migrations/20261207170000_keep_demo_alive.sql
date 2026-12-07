-- Demo accounts stay alive until judging: every hour each demo account gets an entry for yesterday
-- (in its own timezone) if it has none, and bots also review a couple of older notes.

create table private.demo_users (
  user_id uuid primary key references auth.users (id) on delete cascade,
  is_judge_account boolean not null default false
);

create table private.demo_snippets (
  id serial primary key,
  subject_keyword text not null,
  content text not null check (char_length(content) between 80 and 1500),
  open_question text
);

insert into private.demo_snippets (subject_keyword, content, open_question) values
('Operating Systems', 'Round robin gives every process a fixed time quantum. If the quantum is too small we waste time on context switches; if it is too big it behaves like FCFS and interactive apps feel slow.', 'How do real kernels pick the quantum size?'),
('Operating Systems', 'Virtual memory lets each process believe it owns a big contiguous address space. The MMU translates virtual pages to physical frames using the page table, and the TLB caches recent translations.', null),
('Operating Systems', 'A deadlock needs four conditions at the same time: mutual exclusion, hold and wait, no preemption and circular wait. Breaking any one of them prevents it, for example by always locking resources in the same order.', null),
('Operating Systems', 'Semaphores are counters with wait and signal. A binary semaphore works like a mutex, but a counting semaphore can let N threads into a section, which is great for a pool of connections.', 'When should I prefer a monitor over a semaphore?'),
('Operating Systems', 'Thrashing happens when processes spend more time swapping pages than running. The working set model tries to keep in memory the pages a process used recently so it stops faulting all the time.', null),
('Linear Algebra', 'Eigenvectors are directions that a matrix only stretches, never rotates. The eigenvalue tells how much it stretches. Solving det(A - λI) = 0 gives the eigenvalues.', 'Why can a real matrix have complex eigenvalues?'),
('Linear Algebra', 'A set of vectors is linearly independent if the only combination that gives zero is the trivial one. In practice I put them as columns, row reduce and check that every column has a pivot.', null),
('Linear Algebra', 'The rank of a matrix is the dimension of its column space. Rank plus nullity equals the number of columns, so if I know one I get the other for free.', null),
('Linear Algebra', 'Orthogonal matrices keep lengths and angles. Their inverse is just their transpose, which makes them super cheap to invert and very stable numerically.', null),
('Linear Algebra', 'Diagonalizing A = PDP⁻¹ makes powers easy: A^k = PD^kP⁻¹. That is how Fibonacci can be computed with a closed formula using the eigenvalues of a 2x2 matrix.', 'Is every symmetric matrix diagonalizable?'),
('Databases', 'Third normal form: every non-key attribute depends on the key, the whole key and nothing but the key. It removes update anomalies but sometimes we denormalize on purpose for read speed.', null),
('Databases', 'A B+ tree index keeps keys sorted and leaves linked, so range queries are fast. That is why an index on created_at helps "order by created_at desc limit 20" so much.', 'When is a hash index better than a B+ tree?'),
('Databases', 'ACID: atomicity, consistency, isolation, durability. Isolation levels trade correctness for concurrency; read committed avoids dirty reads but still allows non-repeatable reads.', null),
('Databases', 'A LEFT JOIN keeps every row from the left table even without a match, filling the right side with NULLs. Putting a condition in WHERE instead of ON can silently turn it into an inner join.', null),
('Databases', 'Window functions like row_number() and rank() compute values over a set of rows without collapsing them like GROUP BY does. Perfect for leaderboards with ties.', 'What is the difference between rank and dense_rank?'),
('Networks', 'TCP opens a connection with a three-way handshake: SYN, SYN-ACK, ACK. It guarantees order and delivery with sequence numbers and retransmissions, while UDP just sends datagrams.', null),
('Networks', 'Subnetting: a /24 has 256 addresses, minus network and broadcast leaves 254 hosts. Each extra bit in the mask halves the number of hosts per subnet.', 'How does CIDR aggregation help routing tables?'),
('Networks', 'DNS resolves names step by step: root servers, then TLD servers, then the authoritative server. Caching with TTLs is what keeps it fast for everyone.', null),
('Networks', 'TCP congestion control starts with slow start, doubling the window every RTT, and switches to additive increase after the threshold. Packet loss cuts the window and keeps the network from collapsing.', null),
('Networks', 'NAT lets many devices share one public IP by rewriting ports. It saved IPv4 but it breaks end-to-end connectivity, which is why peer-to-peer apps need tricks like STUN.', null),
('Algorithms', 'Dijkstra finds shortest paths with non-negative weights using a priority queue. With a binary heap it runs in O((V + E) log V). Negative edges break the greedy assumption.', 'Why exactly does a negative edge break it?'),
('Algorithms', 'Dynamic programming works when a problem has optimal substructure and overlapping subproblems. Memoizing the recursive solution of the knapsack turned an exponential solution into O(nW).', null),
('Algorithms', 'Merge sort is always O(n log n) and stable, but needs extra memory. Quicksort is usually faster in practice thanks to cache locality, but its worst case is O(n²) with bad pivots.', null),
('Algorithms', 'Union-find with path compression and union by rank makes Kruskal''s algorithm almost linear. Each find flattens the tree so future finds are nearly constant time.', null),
('Algorithms', 'BFS finds shortest paths in unweighted graphs because it explores level by level. DFS is better for detecting cycles and for topological sort.', 'Can DFS also find shortest paths in some graphs?'),
('Kotlin', 'A suspend function can pause without blocking the thread. The compiler turns it into a state machine with a continuation, so thousands of coroutines can share a few threads.', null),
('Kotlin', 'Structured concurrency: every coroutine runs inside a scope, and the scope waits for its children. If one child fails, the others get cancelled, so nothing leaks in the background.', 'How does SupervisorJob change this?'),
('Kotlin', 'StateFlow always has a value and only emits when it changes, which is perfect for UI state. SharedFlow has no initial value and is better for one-off events.', null),
('Kotlin', 'Sealed interfaces let the compiler know every possible subtype, so a when expression over them needs no else branch. Great for modeling Loading, Content and Error states.', null),
('Kotlin', 'Dispatchers.IO is for blocking work like files and network, Dispatchers.Default for CPU heavy work. withContext switches dispatcher and returns the result without callbacks.', null),
('Discrete', 'Proof by induction: prove the base case, then assume it holds for n and show it holds for n + 1. Strong induction lets me assume it holds for every value up to n.', null),
('Discrete', 'The pigeonhole principle: if n + 1 objects go into n boxes, some box gets two. It sounds trivial but it proves that any group of 367 people has two sharing a birthday.', null),
('Discrete', 'A relation is an equivalence relation if it is reflexive, symmetric and transitive. Its equivalence classes split the set into disjoint parts, like congruence modulo n.', 'Is every partition coming from an equivalence relation?'),
('Discrete', 'Combinations ignore order, permutations do not. C(n, k) = n! / (k!(n-k)!). Choosing 3 people out of 10 for a committee gives 120 options.', null),
('Discrete', 'A graph has an Euler circuit if it is connected and every vertex has even degree. Hamiltonian cycles are much harder: no simple rule, it is NP-complete in general.', null),
('English', 'Present perfect connects the past with now: "I have lived here for three years" means I still live here. With a finished time like "last year" I must use simple past.', 'Why do Americans use simple past more often?'),
('English', 'Phrasal verbs change meaning with the particle: "look up" a word, "look after" a child, "look forward to" a trip. Learning them in context sticks much better than lists.', null),
('English', 'Second conditional for unreal present: "If I had more time, I would study every day." Third conditional for the past: "If I had studied, I would have passed."', null),
('English', 'Linking words make essays flow: however for contrast, therefore for consequence, moreover to add. Using one per paragraph already makes writing sound more natural.', null),
('English', 'Reported speech moves tenses one step back: "I am tired" becomes she said she was tired. Modal verbs like must often stay the same.', 'When can I keep the original tense?');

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
      select * into sn from private.demo_snippets
      where position(lower(subject_keyword) in lower(s.name)) > 0 order by random() limit 1;
      if sn.id is null then
        select * into sn from private.demo_snippets order by random() limit 1;
      end if;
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

select cron.schedule('keep-demo-alive', '7 * * * *', $$select private.keep_demo_alive()$$);
