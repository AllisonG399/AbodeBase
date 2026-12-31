# ADR-0019: Quiz questions belong to their quiz block

- **Status:** Accepted
- **Date:** 2026-12-30
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0003, ADR-0004, ADR-0006, ADR-0017

## 1. Context

Milestone 6 adds quiz blocks: short multiple-choice checks inside a lesson, with instant feedback and an explanation. The editor mockup (`block-editor.html`) gives a quiz block up to 5 questions, each with 2 to 4 answers, one of them correct, and a "Why is it correct?" explanation.

The roadmap asked for this ADR to say how module tests (ADR-0003) could reuse quiz questions. The owner decided on 2026-12-30 that **tests have their own questions, separate from lesson quizzes**, so reuse between quizzes and tests is no longer needed. What remains is choosing where questions are stored, given that later features may let signed-in learners save a question to revisit.

## 2. Decision Drivers

- Follows the existing block rules: each block type's data in its own tables, never a JSON column (ADR-0004), and a new type added without changing the others
- Every question and answer has a stable ID, so learners can later save a question, and the reader can tell which answer was picked
- One editor form per block, with nothing else to manage
- Readers see only the published copy (ADR-0006)

## 3. Options Considered

### Option A: Questions belong to their quiz block

`quiz_blocks` joins `content_blocks` like every other type; `quiz_questions` belongs to one quiz block; `quiz_answers` belongs to one question.

#### Advantages

- Works like every other block type: one form, one handler, deleted with its block
- Each question and answer has its own stable ID
- Saved questions later need only a learner's row pointing to a question ID

#### Disadvantages

- A question cannot appear in two lessons; it is copied instead
- Deleting a question from a lesson also removes it from any learner's saved list

### Option B: A separate question bank

Questions exist on their own, and a quiz block lists the questions it shows.

#### Advantages

- One question can appear in several lessons, and later in tests
- A saved question survives being removed from a lesson

#### Disadvantages

- Needs its own admin screen to write, find and manage questions
- Editing a question changes it in every lesson that uses it, which the author may not expect
- The reuse it offers is not needed: tests have their own questions, and lessons are already shared between courses (ADR-0001)

## 4. Decision

Option A.

| Table | Columns |
|---|---|
| `quiz_blocks` | `block_id` (primary key, joined to `content_blocks`, deleted with it) |
| `quiz_questions` | `id`, `block_id`, `display_order`, `question` (up to 250), `explanation` (up to 500) |
| `quiz_answers` | `id`, `question_id`, `display_order`, `answer` (up to 200), `correct` |

- A quiz block has 1 to 5 questions; each question has 2 to 4 answers.
- Publishing needs every question and answer filled in, an explanation, and exactly one correct answer per question. The API checks this, as `PublishService` does for the other block types.
- The published copy keeps each question's and answer's ID, so later features can refer to them. It includes which answer is correct and the explanation, because the reader checks answers in the browser with no request; quizzes are for practice, not marks.
- Tests (ADR-0003) get their own question tables when they are built.

Option B was rejected because its reuse is no longer needed and it adds a screen to manage and edits that spread across lessons.

## 5. Consequences

### Positive

- The quiz block follows the recipe in `AGENTS.md`: a subclass of `ContentBlock`, its tables, a request and a response subclass, and a handler
- Saving a question later needs only one new table owned by the learner

### Negative / Trade-offs

- A question wanted in two lessons must be typed twice
- The answers can be read from the page, so a quiz cannot be used for anything that counts

### Risks and Mitigations

- **A saved question disappears when the author deletes it:** saved questions point to the published copy, which changes only at "Publish changes"; if keeping them matters, the saved row can store its own copy of the text then.
- **Editing questions breaks their order or IDs:** questions and answers move by ID with their positions saved together, as blocks do, never identified by position.

## 6. Implementation Notes

- Next migration: `V7__`, adding the three tables and `QUIZ` to the `ck_content_blocks_type` list.
- Learner-written questions, if ever wanted, would be owned by the learner in their own table, like personal flashcards (milestone 12).

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md), `docs/design/block-editor.html`
- Related ADRs: ADR-0001, ADR-0003, ADR-0004, ADR-0006, ADR-0017
- External technical references: none
