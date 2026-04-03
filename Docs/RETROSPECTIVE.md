# Retrospective — CookBook+

**Team:** Binal Chhodavadiya, Hasib Pulok, Igor Beznosov, Yash Nanda  
**Course:** COMP 3350 — Software Engineering I, Winter 2026

---

## One Meaningful Weakness from a Prior Iteration

Looking back at our first two iterations, the most meaningful weakness we had was poor time management combined with a lack of clear direction. In Iteration 1 and Iteration 2, we spent the majority of our time writing code and chasing new functionality. We kept telling ourselves that once the features were done, we would go back and handle testing and documentation. That never really worked out the way we planned. We were always scrambling at the end, and because of that, testing and documentation were treated as afterthoughts rather than as real parts of the work.

Another problem that made this worse was that in the early iterations, our UI was not fully built out yet. With very little to actually interact with and see on screen, it was difficult to know what was broken, what needed testing, and whether the features we had written were actually working correctly from a user's perspective. We also did not have a strong sense of which features were truly feasible within a sprint. We kept planning ambitiously, and when things took longer than expected, features would slip into the next iteration. This happened repeatedly — **Add Recipe**, **Edit Recipe**, and **Delete Recipe** all missed Iteration 1, and Edit Recipe slipped again out of Iteration 2. Reflecting on this, we realized we were not being honest with ourselves about what we could realistically get done, and we were not treating testing and planning as first-class parts of the process.

---

## Concrete Corrective Actions Taken

Going into Iteration 3, we made a deliberate decision to change how we worked. First, we got much more serious about scoping. Instead of planning every feature we thought might be possible, we only committed to features that were genuinely feasible given our remaining time. Features that were out of reach were moved to the future backlog rather than being left as half-finished work at the end of a sprint.

Second, we made sure that testing was happening alongside development rather than after it. Every new piece of functionality added in Iteration 3 was accompanied by tests before it was considered done. We stopped treating testing as something to worry about at the end.

Third, we also made a point to complete everything well before the deadline. Rather than coding right up until the last moment, we gave ourselves time at the end to review the work, check what was covered, and make sure nothing had been missed. We also completed our architecture documentation and diagrams as part of the iteration rather than as a last-minute addition.

---

## Measurable Evidence of Improvement

The results of these changes were visible and concrete. Once we had a more complete UI in Iteration 3, we could actually open the app, interact with it, and see where things were breaking. That changed how we tested. Instead of guessing where bugs might be, we found them naturally through use and fixed them before submission.

Our test coverage grew significantly. We went from roughly two test classes covering a single flat `Handler` class to over ten test classes, each targeting a specific service, use case, or validator in isolation. We also added a full integration test suite that wired together all real business services using the in-memory stub database, verifying that the layers worked correctly end-to-end without any mocks.

Most importantly, zero features slipped out of Iteration 3. Edit Recipe, which had missed two consecutive iterations, was finally delivered and fully integrated. The team was not panicking in the final days. We had time to review our work properly and submit with confidence.

| Metric | Iteration 2 | Iteration 3 |
|---|---|---|
| Features that slipped to next iteration | 1 (Edit Recipe) | 0 |
| Test classes | ~2 | 10+ |
| Integration test suites | 1 (persistence only) | 1 full business-layer suite |
| SQLite persistence | No (stub only) | Yes, fully implemented |

---

## Velocity Chart

We measured velocity using the number of features planned versus features actually completed across all three iterations. Features that were carried over from a previous iteration are counted in the iteration where they were delivered.

| Iteration | Features Planned | Features Completed | Completion Rate |
|---|---|---|---|
| Iteration 1 | 4 | 1 | 25% |
| Iteration 2 | 5 | 4 | 80% |
| Iteration 3 | 4 (incl. Edit Recipe carry-over) | 4 | 100% |

```
Features Completed per Iteration

4 |                                  ████
3 |                         ████     ████
2 |                         ████     ████
1 |          ████           ████     ████
0 +----------+----+---------+----+---+----+
           Iter 1         Iter 2       Iter 3
             (1)            (4)          (4)
```

Velocity jumped sharply from Iteration 1 to Iteration 2 as the team got more comfortable with Android development and the project structure. In Iteration 3, we maintained that output while also delivering the architecture refactor, SQLite persistence, and a full integration test suite — none of which appear in the feature count above but represented a significant and necessary investment in the quality of the codebase.

Reflecting on these numbers, the story is clear. We went from overplanning and underdelivering, to learning our pace, to finally planning realistically and hitting everything we committed to. That shift did not happen by accident. It happened because we changed how we worked.
