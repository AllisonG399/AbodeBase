# ADR-0001: Lessons can be shared between courses

- **Status:** Accepted (implementation notes on URLs and visibility replaced by ADR-0015)
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0003, ADR-0015

## 1. Context

The first table design gave each lesson a `module_id`, so a lesson could belong to only one course. Topics overlap, though: a lesson on HTTP fits a backend course, a frontend course and a security course. This has to be settled before the content tables exist, because changing it later means migrating content, URLs and learner progress.

## 2. Decision Drivers

- Write and correct a topic once
- Courses must fit easily into future learning paths
- Each course needs its own lesson order

## 3. Options Considered

### Option A: A lesson belongs to one module

#### Advantages

- Simplest tables, queries and editor
- A lesson can refer to the one before it

#### Disadvantages

- Overlapping topics must be copied, and the copies drift apart

### Option B: Lessons are independent and placed in modules

#### Advantages

- One copy to write and fix
- Each course can order its lessons differently

#### Disadvantages

- Needs a join table and a more careful editor
- A lesson cannot assume what came before it

## 4. Decision

Option B. `lessons` has no `module_id` or `display_order`. A `module_lessons` table holds `module_id`, `lesson_id` and `display_order`. Option A was rejected because duplicated lessons would be the larger long-term cost.

## 5. Consequences

### Positive

- Fixing a lesson fixes it everywhere
- Completing a lesson counts in every course that includes it

### Negative / Trade-offs

- Lessons must make sense on their own
- A lesson cannot be adjusted for a single course without making a separate lesson

### Risks and Mitigations

- **An edit has unexpected effects elsewhere:** the editor shows every course using the lesson.
- **Deleting a lesson breaks a course:** removing it from a module only unlinks it, and deletion is blocked while it is in use.

## 6. Implementation Notes

- Lesson pages include the course in the URL so "next lesson" follows the right course.
- Visitors see a lesson only when both the lesson and the course are published.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0003
- External technical references: none
