# AbodeBase roadmap

Status: **accepted** on 2026-12-15. Table columns may still be refined as each milestone is built. Product rules and known gaps are in `AGENTS.md`.

## Who can do what

| | Visitor | Learner (account) | Admin |
|---|---|---|---|
| Read published courses and lessons *(decided)* | Yes | Yes | Yes |
| Study the official flashcards and take quizzes | Yes | Yes | Yes |
| Save progress and results *(decided)* | No | Yes | Yes |
| Create personal flashcards *(decided)* | No | Yes | Yes |
| Change own username, email, password *(decided)* | - | Yes | Yes |
| Change someone else's details *(decided)* | No | No | No |
| Disable or delete a user *(decided)* | No | No | Yes |
| Create and publish content *(decided)* | No | No | Yes |

## Content model

See [ADR-0001](../decisions/0001-reusable-lessons.md) (shared lessons), [ADR-0003](../decisions/0003-learning-content-hierarchy.md) (levels) and [ADR-0004](../decisions/0004-shared-block-editor.md) (shared editor). [ADR-0006](../decisions/0006-draft-and-published-content.md) explains how drafts stay separate from what readers see.

Lessons are written once and can be placed in several modules *(decided)*, so a lesson does not belong to a module. A join table places it there and stores its position in that module.

```text
learning_paths --< learning_path_courses >-- courses
courses --< modules --< module_lessons >-- lessons
lessons -- content_documents -- articles   (each document has one owner)
content_documents --< content_sections --< content_blocks -- one table per block type
content_documents -- published_content     (the copy readers see)
flashcard_sets --< flashcards
```

| Table | Main columns |
|---|---|
| `courses` | title, slug, description, status |
| `modules` | course_id, title, description, display_order |
| `lessons` | document_id, title, slug, summary, area, status, published_at (plus languages and tools through `lesson_topics`) |
| `articles` | document_id, title, slug, summary, status, published_at |
| `module_lessons` | module_id, lesson_id, display_order |
| `topics` | name, slug; one shared list of languages, tools and topics ([ADR-0016](../decisions/0016-shared-topics.md)) |
| `lesson_topics`, later `course_topics` and `article_topics` | lesson_id (or course_id, article_id), topic_id; at most 5 each |
| `content_documents` | id only; owned by one lesson or article |
| `content_sections` | document_id, title, display_order |
| `content_blocks` | section_id, block_type, display_order |
| `heading_blocks`, `text_blocks`, `code_blocks` | block_id, then text; markdown; language and code |
| `key_word_blocks` | block_id, term, definition |
| `image_blocks` | block_id, Cloudinary ID, url, width, height, description, caption |
| Quiz tables | `quiz_blocks`, `quiz_questions` (question, explanation) and `quiz_answers` (answer, correct), each with a stable ID (ADR-0019) |
| `published_content` | document_id, title, summary, area, content (JSON), format_version, published_at |
| `published_topics` | document_id, topic_id; the published languages and tools, filled on publish so the Learn page filters by them |
| `flashcard_sets` | title, owner_id (empty means official) |
| `flashcards` | set_id, front, back, display_order |
| `learning_path_courses` | path_id, course_id, display_order |
| `lesson_progress` | user_id, lesson_id, completed_at |

What sharing lessons means in practice:

- Editing a lesson changes it everywhere. The editor must show where it is used.
- Removing a lesson from a module does not delete it. Deleting is blocked while any module uses it.
- Completing a lesson counts in every course that contains it.
- Every lesson has its own page, `/lessons/{slug}`, which lists the published courses it is part of ([ADR-0015](../decisions/0015-lessons-readable-on-their-own.md)). Inside a course it is also shown at `/courses/{course}/lessons/{lesson}`, so "next lesson" follows that course.
- A lesson should make sense alone. Avoid "as we saw in the last lesson".
- A published lesson is readable on its own page whether or not it is in a course. The course view works only when the course is published too.

## Build order

Visitors need no account, so the admin is the only person who must log in before content can exist. Learner account screens can therefore wait until there is something to save.

| # | Milestone | Done when |
|---|---|---|
| 1 | **Safe login foundation:** known gaps 1-6, 11, 13 and 14, then a trial deployment to the free hosts | Login works through the website's `/api` passthrough with secure session cookies, errors are readable, sign-ups can be switched off, login limits apply to each visitor, and the API and migrations run on Render and TiDB |
| 2 | **Design basics:** colors, fonts, buttons, inputs, page shell (header, skip link, footer, home page), and designs for the screens still missing (log in, article, search, account) | The home page and page shell use them, and Playwright with axe passes at phone, tablet and desktop sizes |
| 3 | **Admin login:** login, logout, protected `/admin` | The admin can sign in and out in a browser |
| 4 | **Lessons** *(finished 2026-12-27)*: lessons on their own ([ADR-0015](../decisions/0015-lessons-readable-on-their-own.md)), each with its own area and languages and tools; the admin lesson library and form; the public lesson page and the Learn page's Lessons list; and the top bar with its dropdown menu for smaller screens, which wait until Learn has a page to link to | A published lesson is readable at `/lessons/{slug}` while logged out, and a draft is not |
| 5 | **Lesson editor and reader** *(finished 2026-12-28)*: sections, heading, text and code blocks, drag and drop, live outline, preview, drafts and publishing, and the reader that shows them. The "Used in N courses" panel moved to milestone 7, where courses exist | The published order matches what a visitor sees, and unpublished edits stay hidden |
| 6 | **Learning blocks,** in this order: key words *(finished 2026-12-29: term and definition, shown in a vocabulary list beside the lesson)*, images *(finished 2026-12-29: uploaded to Cloudinary, at most 4 MB, with a description, deleted once unused)*, lesson quizzes *(finished 2026-12-30: 1 to 5 questions with 2 to 4 answers each, answered inside the lesson; ADR-0019)* | A visitor can see a key word and an image, and answer a quiz with feedback, without an account |
| 7 | **Courses and modules:** courses with difficulty, prerequisites and objectives; modules, which exist only inside a course; placing and reordering lessons in modules; the admin course screens, the course page and the Learn page's Courses list | A published course is readable while logged out and a draft is not, and one lesson appears in two courses |
| 8 | **Articles:** same editor as lessons | A visitor can read a published article |
| 9 | **First public release:** known gap 12, a general request limit, admin two-factor login, database backups | Sign-ups are refused on the live site, the admin needs a second code to log in and can recover if the phone is lost, backups work, and the admin can publish |
| 10 | **Flashcards:** official sets | A visitor can study a set made by the admin |
| 11 | **Learner accounts:** register, account page, change details, password reset by email, deletion and recovery, known gaps 7-10 | A learner can manage their whole account |
| 12 | **Personal flashcards and progress:** highlight to flashcard | A learner makes a card from lesson text, and it is there after logging in again |
| 13 | **Search** | Searching a question finds the right lesson |
| 14 | **Learning paths** | A beginner can follow courses in order |

**Lessons come first** *(decided 2026-12-25, replacing the order accepted on 2026-12-15, which built courses, then modules and lessons, then the editor)*. Lessons stand on their own (ADR-0015) and are the base everything else is built from, so the whole lesson, editor and reader included, comes before courses. Modules exist only inside a course, so they are built together with courses. Until milestone 7 the Learn page shows only lessons.

**Learning blocks come before courses** *(decided 2026-12-27, replacing the order of 2026-12-25, which built courses and articles before them)*. Lessons can be read without a course, so key words, images and quizzes make the lessons themselves complete first, then the home page, then courses and modules, then articles. The first public release still waits for all of them.

**The home page comes right after milestone 6** *(decided 2026-12-27)*, as `feature/home-page`: the design in `style-options.html` (a "Why AbodeBase" strip, recently added lessons, browse by subject, and a sidebar), built from what exists then. The pieces that need later features join it in their own milestones: the Courses cards and the "where to start" list in milestone 7, the latest article in 8, flashcard sets in 10, and in 12 the "Highlight it. Keep it." band and the signed-in sidebar. Until then the home page links to the Learn page. *(Finished 2026-12-31, from a redesign agreed that day: a compact hero saying what AbodeBase is, "New on AbodeBase" with the newest lessons and what each holds, browse by subject and a "New here?" card; a free account card and a signed-in overview in the hero follow with learner accounts and progress. The owner will restyle it once the features are done.)*

Registration stays switched off on the public site until milestone 11. The API refuses it unless `ABODEBASE_REGISTRATION_ENABLED` is `true`, which was added in milestone 1 (known gap 13).

The trial deployment in milestone 1 is on the public internet before admin two-factor login exists. Keep registration off, use a throwaway database, and give the admin a password used nowhere else. Gap 11 (session timeout and cookie settings) is fixed in milestone 1 for the same reason. The login page doesn't exist until milestone 3, so the trial login is checked with curl or the browser's dev tools.

After milestone 1 and before milestone 2, the integration tests move to a throwaway database with Testcontainers (`chore/test-database`), because they hard-delete accounts. Then `chore/dev-tooling` adds checks on every pull request (tests, lint and build in GitHub Actions), architecture rules written as tests, and an OpenAPI description of the API, so the code stays in shape as content features are added.

After milestone 3 and before milestone 4, `chore/security-baseline` (finished 2026-12-25) adds a short threat model ([docs/security/threat-model.md](../security/threat-model.md)), security headers, logging of security events, free error and uptime monitoring and visitor analytics, so they are in place before content and visitors arrive. It also closes two gaps the threat model found: two-factor login on the owner's GitHub and hosting accounts, GitHub Actions and Docker images pinned to exact versions, and Vercel Firewall rules against bots and floods.

Admin two-factor login uses an authenticator app and one-time recovery codes. It needs an ADR before it is built.

After that: optional two-factor login for learners, tests, resources (cheat-sheet pages that print as PDFs), PDFs, certifications, streaks, friends, mobile app.

**Skill study** (owner's idea, 2026-12-25; after search, milestone 13). A skill, such as "Spring Boot", is its own page type written in the CMS, with one card per skill and two tabs: **Study** (key concepts and how it differs from similar tools) and **Interview prep** (likely questions with model answers). Each skill links to the lessons, flashcard sets and resources about it. Anyone can search for a skill and read it; signed-in learners keep a list of their skills and tick "I can explain this" on each. Later, once lesson progress is tracked, finishing a skill's lessons adds to the learner's progress in that skill. Needs an ADR for the content model before it is planned; the two tabs use the segmented control as a tab list.

## Built to grow

- **Courses are published while unfinished** *(decided)*. The site doubles as the author's learning diary, so visitors see published lessons and a note that more are coming. Drafts stay hidden.
- **A lesson can be written before it has a course.** The admin needs a list of lessons not placed anywhere.
- **"Where do I start?" is the core problem to solve.** From the first release, courses show a difficulty and which courses to take first. Learning paths follow later.
- **Key words, images and lesson quizzes are in the first release; flashcards follow it** *(decided)*. Each is a new block type with its own table or tables, one editor form and one display component. Adding a type must not require changing existing lessons or block types.
- **Lesson quizzes are simple** *(decided)*: multiple choice, shown inside the lesson, with instant feedback and an explanation. No account is needed, and no score is saved until progress exists.
- **Tests for modules, courses and learning paths come later** *(decided)*. Tests have their own questions, separate from lesson quizzes *(decided 2026-12-30)*; quiz questions belong to their quiz block ([ADR-0019](../decisions/0019-quiz-questions-belong-to-their-block.md)).
- **Highlight to flashcard** *(decided feature)*. Signed-in learners select lesson text and turn it into a flashcard, or write their own. This is AbodeBase's signature feature. Visitors can study official sets but cannot create cards *(decided)*, so it follows learner accounts, in milestone 12.
- **Lessons work as a quick reference.** Each opens with a short summary and has an outline to jump around, so it can be scanned.
- **Hosting must be free** *(decided)*. Vercel, Render and TiDB Cloud ([ADR-0005](../decisions/0005-free-hosting.md)), with images on Cloudinary ([ADR-0007](../decisions/0007-image-storage.md)).
- **No content is required to launch** *(decided)*. Empty pages need a friendly message.
