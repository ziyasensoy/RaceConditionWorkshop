# Workshop: Fixing a Race Condition in Java

Each version was run 5 times. Expected result: **2,000,000**.

| Version | Actual results | Time per run |
|---|---|---|
| Original (broken) | 1,562,296 · 1,864,400 · 1,989,298 · 2,000,000 · 1,837,324 | – |
| `synchronized` | 2,000,000 every run | ~200–310 ms |
| `AtomicInteger` | 2,000,000 every run | ~40–60 ms |
| No shared state | 2,000,000 every run | ~5–10 ms |
 
---

## Task 1 – Observe and explain

**Does the actual value always match the expected value?**
No. In 4 of the 5 runs the result was lower than 2,000,000. One run happened to be correct, which shows the bug does not show up every time.

**Does it change between runs?**
Yes. Every run gave a different number, because it depends on how the threads happen to be scheduled.

**Explanation:**
A race condition is when the result of a program depends on the timing of threads that access the same data without coordination. Here, `counter++` is not a single operation but three steps: read `counter`, add 1, and write it back. When both threads read the same value before either writes, they both write the same new value, so one increment is lost ("lost update").
 
---

## Task 2 – Fix using `synchronized`

**Does the actual value now always match the expected value?**
Yes, it was 2,000,000 in every run.

**What is the trade-off when you use `synchronized` on a frequently used method?**
Only one thread can be inside the synchronized method at a time, so the threads have to wait for each other. This makes the code correct but slower: taking and releasing the lock costs time, and under high contention threads spend most of their time blocked. With many threads, adding threads can even make the program slower instead of faster.
 
---

## Task 3 – Fix using `AtomicInteger`

**How is this solution different from the synchronized version?**
`AtomicInteger` does not use a lock. `incrementAndGet()` uses a hardware compare-and-set (CAS) instruction: it reads the value, tries to replace it with value + 1, and retries if another thread changed it in the meantime. Threads never block; at worst they retry.

**What are potential advantages of using `AtomicInteger` over a plain `int` plus `synchronized`?**
- Better performance under contention (about 4–5× faster in my runs).
- No risk of deadlocks, because there are no locks.
- The code is simpler and the intent ("this is a thread-safe counter") is clearer.

**Can you think of situations where `AtomicInteger` might still not be enough?**
- When several variables must be updated together. For example, moving money between two accounts: each variable can be atomic, but the combined operation is not.
- Check-then-act logic like `if (counter.get() < max) counter.incrementAndGet();`, where another thread can change the value between the check and the update.
- Extremely high contention on one counter, where many CAS retries slow things down (`LongAdder` is better there).

---

## Task 4 – Avoid shared state

**How is this design different from the earlier ones, conceptually?**
The earlier versions keep the shared variable and try to make access to it safe. This version removes the shared variable completely: each thread counts in its own local variable and returns its result, and the main thread adds the results together. Because nothing is shared, there is nothing to protect, and it was also the fastest version.

**How does this relate to more functional styles of programming?**
It follows the map/reduce idea: split the work into independent parts, compute each part without side effects, and then combine the results. This is the same idea behind Java streams with `reduce()` or `sum()`, parallel streams, and the fork/join framework.

**In what kinds of situations is "avoid shared state" a realistic strategy?**
When the work can be split into independent pieces whose results are easy to combine, such as sums, counts, statistics, batch/data processing, or handling separate requests. It is harder when threads really need to see and change the same up-to-date data, such as a shared cache or a bank account balance.
 
---

## Reflection

**1. Which version would you be most comfortable using in a real system today, and why?**
The version without shared state, whenever the problem allows it, because it is correct by design and the fastest. If a shared counter is really needed, I would use `AtomicInteger` (or `LongAdder`), and use `synchronized` only when several values must be updated together.

**2. Where do you see the paradigm shift from "shared mutable state + locks" to "local state + combining results"?**
Between Task 3 and Task 4. In Tasks 2 and 3 the question is "how do I protect the shared variable?", while in Task 4 it becomes "do I need a shared variable at all?". The solution changes from adding locks to changing the design.

**3. How do these small examples connect to the bigger ideas?**
- **Imperative/OO vs functional styles in Java:** The OO/imperative style stores state in fields that methods modify, which needs locks once multiple threads are involved. The functional style uses local or immutable values and combines results, which Java supports with streams, lambdas and records.
- **Concurrency models from the lecture:** Tasks 1–3 use the shared-memory model (threads + locks/atomics). Task 4 uses the task model (`Callable` + `Future`). Actors take this further: each actor keeps its own private state and communicates only through messages, so there is no shared mutable state at all.
 