# ADR-0016: One shared list of topics for lessons, courses and articles

- **Status:** Accepted
- **Date:** 2026-12-25
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0011, ADR-0015

## 1. Context

Areas (Front End, Back End and so on) are too broad to find "everything about Java". Lessons (milestone 4), courses (milestone 6) and articles (milestone 7) each need a short list of the languages and tools they cover, such as Java, Spring Boot or MySQL, and the Learn page filters by them. The article design already has free-form topics with suggestions while typing.

If each kind of content keeps its own words, the same thing gets spelled several ways ("Javascript", "JavaScript", "JS") and one filter cannot cover lessons, courses and articles. This must be settled before the first lesson table is created.

## 2. Decision Drivers

- One filter, such as "Java", finds lessons, courses and articles alike
- No near-duplicates: typing a name reuses the one that exists
- Each topic needs a stable web address for filter links (`/lessons?topic=spring-boot`)
- Adding articles and courses later must not change the lesson tables
- No JSON columns for content (the project's convention)

## 3. Options Considered

### Option A: One `topics` table, linked to each kind of content by its own join table

#### Advantages

- One spelling per topic, shared by every kind of content
- Filtering and counting are simple joins with indexes
- Each kind of content adds its own join table when it is built, without touching the others

#### Disadvantages

- A join table for each kind of content
- Topics no longer used stay in the table until removed

### Option B: Separate lists for each kind of content

#### Advantages

- Each list can follow its own rules

#### Disadvantages

- The same topic is stored several times and drifts apart
- One filter across lessons, courses and articles needs extra work

### Option C: Topics as text on each row (a comma-separated or JSON column)

#### Advantages

- No extra tables

#### Disadvantages

- Spelling is not controlled, so duplicates creep in
- Filtering cannot use an index, and the project does not use JSON columns for content

## 4. Decision

Option A.

- **`topics`:** `id`, `name`, `slug`, timestamps. `name` is 1 to 40 characters: letters, digits, spaces and `+ # . -`, so names such as "C++", "C#" and "Node.js" work. `name` and `slug` are each unique, and the name comparison ignores case, so "javascript" matches "JavaScript".
- **Join tables:** `lesson_topics (lesson_id, topic_id)` in milestone 4, then `course_topics` in milestone 6 and `article_topics` in milestone 7. Each has both columns as its primary key, foreign keys to both tables, and an index on `topic_id`.
- **At most 5 topics** on each lesson, course or article. The API checks it.
- **Creating topics:** only the admin, while editing content. Typing suggests existing topics, and the API reuses an existing topic when the name matches, whatever the case, before creating a new one.
- **Shown to readers:** lessons and courses label them "Languages and tools"; articles label them "Topics". A topic appears in the public filters only when published content uses it.
- **Removing:** a topic no longer used by any content can be deleted by the admin later. Until then it simply stops appearing in filters.

Option B was rejected because it stores the same topic several times. Option C was rejected because spelling cannot be controlled and filtering cannot use an index.

## 5. Consequences

### Positive

- "Java" means the same thing everywhere, and one filter covers all content
- Later content types join the list without changing earlier tables

### Negative / Trade-offs

- One more table, and a join table for each kind of content
- Renaming a topic changes it on every piece of content that uses it

### Risks and Mitigations

- **Duplicates spelled differently ("JS" and "JavaScript"):** suggestions while typing, the case-insensitive match, and an admin rename or merge later if one slips in.
- **Topic names written into pages:** names are shown as plain text, never as HTML, and the character rules above block markup.

## 6. Implementation Notes

- The tables live in the `content` domain, like lessons, so ADR-0011's rules between domains do not apply to them.
- `V3__` creates `topics` and `lesson_topics` with the lesson tables.
- The slug is made from the name ("Spring Boot" becomes `spring-boot`, "C#" becomes `c-sharp`, "C++" becomes `c-plus-plus`) and stays the same if the name is later corrected.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md), the Learn page in [the public site mockup](../design/style-options.html) and the course form in [the admin mockup](../design/admin-courses.html)
- Related ADRs: ADR-0011, ADR-0015
- External technical references: none
