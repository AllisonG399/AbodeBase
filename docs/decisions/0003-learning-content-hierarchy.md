# ADR-0003: Path, course, module and lesson hierarchy

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0001

## 1. Context

Content needs levels that are easy to browse and that tell learners what to study next. Learning paths are not in the first release, but courses must slot into them later without rework. We also need to decide where quizzes and tests belong.

## 2. Decision Drivers

- A beginner can see what to learn next
- Long courses stay readable, and short ones don't feel padded
- Learning paths can be added without changing courses
- As few levels as possible for the author to manage

## 3. Options Considered

### Option A: Path > Course > Lesson

#### Advantages

- Fewest levels, and quickest to author

#### Disadvantages

- A 30-lesson course becomes one long list
- Tests have no natural group of lessons to cover

### Option B: Path > Course > Module > Lesson

#### Advantages

- Long courses break into chapters
- Each module gives a test a clear scope

#### Disadvantages

- One more level to manage, which short courses don't need

### Option C: Subject > Path > Course > Module > Lesson

#### Advantages

- Everything sits in a single tree

#### Disadvantages

- A course would be tied to one path, though Git or SQL fits several
- More clicks before reaching any content

## 4. Decision

Option B, with subjects as labels rather than a level.

| Level | What it is | Example |
|---|---|---|
| Learning path | Courses in a recommended order | Full Stack Developer |
| Course | One subject | JavaScript Fundamentals |
| Module | A chapter of related lessons | Functions |
| Lesson | One idea, read in one sitting | Arrow functions |
| Section | A part of the lesson page | "Returning a value" |

- **Quizzes** are short and belong to a lesson.
- **Tests** are longer and belong to a module. A final exam is a last module containing only a test.
- **Subjects** such as Front End or Databases are labels on courses, used for browsing. A course can have several.
- **Certifications** are learning paths marked as certifications, not a separate structure.
- **Articles** stand alone and can link to related courses and lessons.

Option A was rejected because modules are hard to add once content exists. Option C was rejected because it prevents courses from being shared.

## 5. Consequences

### Positive

- Courses know nothing about paths, so paths can be added later with two new tables
- Courses are reusable across paths, as lessons are across courses

### Negative / Trade-offs

- Every course needs at least one module, even a very short one

### Risks and Mitigations

- **Short courses look over-structured:** when a course has one module, the page hides the module heading.
- **Modules and sections get confused:** learners navigate modules; sections only divide a lesson page.

## 6. Implementation Notes

- Path tables are not needed for the first release: `learning_paths` and `learning_path_courses` come later.
- Checked against a sample Spring Boot course outline before acceptance.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0001
- External technical references: none
