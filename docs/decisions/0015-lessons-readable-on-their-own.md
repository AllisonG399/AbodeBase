# ADR-0015: Lessons can be read on their own

- **Status:** Accepted
- **Date:** 2026-12-25
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0001, ADR-0003, ADR-0006

## 1. Context

ADR-0001 made lessons independent of modules, so one lesson can sit in several courses. Its implementation notes still tie every public lesson to a course: lesson pages carry the course in the URL (`/courses/{course}/lessons/{lesson}`), and a visitor sees a lesson only when both the lesson and its course are published.

While designing the Learn page, the owner decided that lessons should exist on their own. Learners must be able to find and read a single lesson, such as "How to center a div", without going through a course, and a published lesson that is not in any course yet must still be readable. A lesson that sits in several courses has no single course it belongs to, so a course in its URL cannot be its only address.

This has to be settled before milestone 5 creates the lesson tables, routes and API.

## 2. Decision Drivers

- Learners can go straight to the one lesson they need, from the Lessons list or search
- A lesson in several courses has one address that does not depend on which course is chosen
- Inside a course, "next lesson" must still follow that course's order
- The owner publishes lessons as they learn, before deciding which course they go in

## 3. Options Considered

### Option A: Keep ADR-0001's notes (lessons only inside a course)

#### Advantages

- One kind of lesson page, always with course navigation
- Nothing to change in the plan

#### Disadvantages

- A lesson in no course, or only in draft courses, cannot be read
- The Lessons list has to pick one course for each lesson's link
- The same lesson has several addresses and no main one, which search engines treat as duplicates

### Option B: Every lesson has its own address, and courses add their own view of it

#### Advantages

- `/lessons/{slug}` is the lesson's one main address, used by the Lessons list, search and links between lessons
- `/courses/{course}/lessons/{lesson}` still shows it inside a course, with that course's outline and next and previous lessons
- Readable as soon as it is published, whether or not it is in a course

#### Disadvantages

- Two kinds of lesson page to build and test
- The rule for who can see what has two cases instead of one

### Option C: Only `/lessons/{slug}`, with the course passed as `?course=`

#### Advantages

- One route

#### Disadvantages

- Course navigation depends on a query string that is easy to lose when sharing a link
- Inside a course the address no longer shows where the reader is

## 4. Decision

Option B.

- **Main address:** every lesson is at `/lessons/{slug}`. Lesson slugs are unique across the site.
- **Its own area:** each lesson has its own area (one of the seven) and its own languages and tools, so it can be found and filtered before it is in any course.
- **Who can see it:** a visitor can read a lesson at `/lessons/{slug}` when the lesson is published, whatever the status of the courses it is in.
- **Inside a course:** `/courses/{course}/lessons/{lesson}` works only when the course is published and the lesson is published and placed in it. Otherwise it sends the visitor to `/lessons/{slug}` if the lesson is published, or shows "page not found".
- **The standalone page** shows a "Part of these courses" box listing each published course that contains the lesson, with its module, linking to the lesson inside that course. With none, the box is not shown.
- **The course view** keeps the course outline and next and previous lessons, as now.
- **Search engines:** both pages name `/lessons/{slug}` as the canonical address.
- **The Lessons list and search** link to `/lessons/{slug}`.

Option A was rejected because it hides published work and gives shared lessons no main address. Option C was rejected because course navigation would depend on a query string.

## 5. Consequences

### Positive

- A lesson can be published and read before it is placed in any course
- Shared lessons have one address to link to and search engines see one page
- Learners following a course keep its order and navigation

### Negative / Trade-offs

- Two lesson pages and two public API reads (by slug, and by course and lesson)
- Publishing a lesson makes it public at once, even if every course it is in is still a draft

### Risks and Mitigations

- **A lesson goes public before its course is ready:** the editor shows "Readable on its own at /lessons/{slug}" beside Publish, and the lesson stays a draft until the owner publishes it.
- **A course link points at a lesson removed from that course:** the course view redirects to the standalone page instead of failing.

## 6. Implementation Notes

- Replaces the two lines in ADR-0001's implementation notes and the matching lines in `docs/planning/roadmap.md` ("Lesson pages keep the course in the URL" and "A visitor sees a lesson only if both the lesson and the course are published"). ADR-0001's decision itself, independent lessons placed through `module_lessons`, stands.
- Milestone 5 builds both routes, the "Part of these courses" box and the redirect, with tests for each visibility case: published lesson in no course, in a draft course only, in a published course, and a draft lesson in a published course.
- Progress (milestone 12) is recorded per lesson, so a lesson finished on its own page counts in every course that contains it, as ADR-0001 already says.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md), the Learn and lesson pages in [the public site mockup](../design/style-options.html)
- Related ADRs: ADR-0001, ADR-0003, ADR-0006
- External technical references: none
