# AbodeBase: project guide

Read this before working in the repo. It condenses the project's planning notes and was checked against the code on 2026-12-15 (commit `d2c3052`).

**When sources disagree:** the code says what exists, and this file says what is intended. The original planning PDFs contain abandoned ideas (see [Rejected](#rejected-do-not-reintroduce)), so don't follow them over this file. If code and intent conflict, say so instead of silently picking one.

## What this is

A technology learning platform: the depth of GeeksforGeeks, the structure of Codecademy, the study tools of Quizlet and, later, the progress tracking of Duolingo. The audience is college students and people learning tech.

It solves three problems: content-heavy pages that are hard to follow, no clear order to learn things in, and study tools that don't suit code.

Content is authored through an admin CMS and **never hardcoded in the frontend**. The owner publishes lessons as they learn, so courses go live unfinished and grow over time. Articles cover tech news and upcoming technology.

It is both a portfolio project and a product for real learners. Architecture, tests and commit history matter, and so does shipping the MVP soon.

## Stack

| Part | Technology |
|---|---|
| `api/` | Java 21, Spring Boot 4.2.1, Maven, Spring Security, Spring Data JPA/Hibernate, Flyway, MySQL |
| `web/` | Next.js 16 (App Router), React 19 with React Compiler, TypeScript, Tailwind CSS 4 |
| Tests | JUnit, Mockito, Spring Boot Test, MockMvc, Testcontainers (MySQL 8.0 in Docker), JaCoCo coverage, ArchUnit architecture rules; Playwright 1.66 (Chromium) for the website, at phone, tablet, laptop and desktop sizes, with axe 4.14 checking WCAG A and AA |
| CI | GitHub Actions (`.github/workflows/ci.yml`): on every pull request into `working` or `main`, `./mvnw -B verify` in `api/` (tests and the coverage minimum, then `openapi.json` up to date) and, in `web/`, `npm ci`, the generated types up to date, `format:check`, `lint`, `build`, then the Playwright tests against the production build, with a throwaway MySQL 8.0 service and the API jar running so the sign-in test uses the real API |
| API description | springdoc-openapi 3.3.1 (the release built on Spring Boot 4.2; keep the two in step): OpenAPI document and Swagger UI, off unless `ABODEBASE_API_DOCS_ENABLED` is `true` |
| Hosting (ADR-0005) | Trial running since 2026-12-18: TiDB Cloud Starter in AWS us-east-1 and the API on Render (Docker, Virginia, free); the website on Vercel at `abodebase.vercel.app` (renamed from `abode-base.vercel.app` on 2026-12-24). Both deploy from `main` since 2026-12-20. Checked end to end on 2026-12-18: registration refused, admin login, `/api/auth/me`, a `Secure`, `HttpOnly`, `SameSite=Lax` cookie on the vercel.app domain, and logout. Cloudinary for images (ADR-0007): account set up 2026-12-29, with two-factor login; `CLOUDINARY_URL` is a Windows user variable locally and set on Render. Monitoring (ADR-0014, accepted 2026-12-24): Sentry for errors in both halves, UptimeRobot checking `/actuator/health` every 5 minutes (which keeps the free API awake) and Vercel Web Analytics. UptimeRobot runs since 2026-12-24 (API health on its Render address, and the website's home page); Sentry (both halves, `SENTRY_DSN` on Render and `NEXT_PUBLIC_SENTRY_DSN` on Vercel) and Vercel Web Analytics are live since 2026-12-25: a browser error reached Sentry through `/monitoring`, and Analytics counts visits. An API error has not yet been seen arriving in Sentry, and the bot protection log is not yet reviewed |
| Future mobile | React Native + Expo, using the same API |

The API is a **modular monolith** organized by domain. The browser reaches it over REST through the website, which passes `/api/...` requests on (ADR-0009). Do not add CORS rules. Business rules and authorization live in the API; hiding something in the UI is not security.

Spring Boot 4 and Next.js 16 are recent. Check installed sources or docs before relying on remembered APIs. `web/AGENTS.md` has the Next.js rules.

## Commands

```powershell
# from the repo root (Docker Desktop running)
docker compose up -d                                # local MySQL 8.0 on port 3306
docker compose down                                 # stop it, keep the data
docker compose down -v                              # stop it and delete the data

# from api/
.\mvnw.cmd spring-boot:run                          # http://localhost:8080
.\mvnw.cmd test                                     # tests, then a coverage report in target/site/jacoco/
.\mvnw.cmd verify                                   # tests, report and the coverage minimum, as CI runs it
.\mvnw.cmd test "-Dtest=ClassName#methodName"

# from web/
npm install
npm run dev                                         # http://localhost:3000
npm run format                                      # format with Prettier (CI runs format:check)
npm run lint                                        # fails on warnings too
npm run build
npm run test:e2e                                    # Playwright tests at four screen sizes; starts or reuses the dev server
npm run api:types                                   # regenerate src/lib/api/schema.d.ts from ../api/openapi.json
```

The API needs a running MySQL and these OS environment variables. Spring does not load a `.env` file here. Locally, MySQL runs in Docker from `compose.yaml` (ADR-0010), which reads `DB_NAME`, `DB_USERNAME` and `DB_PASSWORD` from the same variables, so the file holds no secrets. `DB_USERNAME` must not be `root`, which the MySQL image refuses. The data lives in the `mysql-data` volume; after `down -v`, Flyway and `AdminInitializer` rebuild the schema and admin on the next start.

- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
- `DB_SSL_MODE`, optional, default `VERIFY_IDENTITY`: the connection must use TLS with a checked certificate. A local MySQL has a self-signed certificate, so set it to `PREFERRED` on your own machine. Never lower it when hosted.
- `ABODEBASE_ADMIN_USERNAME`, `ABODEBASE_ADMIN_EMAIL`, `ABODEBASE_ADMIN_PASSWORD`
- `PORT`, optional, default `8080`. Render sets it, so the API listens where Render expects.

**Hosting build:** `api/Dockerfile` builds the jar in a JDK image and runs it in a JRE image as a non-root user, with `-XX:MaxRAMPercentage=75` to fit Render's free 512 MB. It skips tests, because they need Docker; CI runs them on every pull request, and you can run them locally before pushing.

**TiDB runs as MySQL.** Flyway 12 has no TiDB module (`flyway-database-tidb` stopped at version 10), so don't add one. `flyway-mysql` ran the first two migrations on TiDB Cloud Starter on 2026-12-18, and the lesson tables (`V3__`) on 2026-12-27. TiDB hands out `AUTO_INCREMENT` values in batches, so never rely on IDs being 1, 2, 3; look rows such as roles up by name.

`web` reads an optional `API_URL`, the API's address. It defaults to `http://localhost:8080`.

Both read `ABODEBASE_PROXY_SECRET`, which must match. With it, rate limits use the visitor's address sent by the website; without it, they use the connection's address. It is optional locally and required when hosted. Get an address only through `ClientIpService`, never `getRemoteAddr()`.

The API also reads an optional `ABODEBASE_COOKIE_SECURE`, default `true`, which marks the session cookie `Secure`. Never turn it off when hosted. Set it to `false` locally only if a browser refuses the cookie over `http://localhost`.

`ABODEBASE_API_DOCS_ENABLED`, default `false`, serves the OpenAPI document at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`. Set it to `true` on your own machine only, never when hosted: `SecurityConfig` then opens the pages to everyone, and they list every endpoint, admin ones included. Logout is handled by Spring Security's filter, not a controller, so it does not appear in the document.

`LOGGING_STRUCTURED_FORMAT_CONSOLE`, unset locally, is `ecs` on Render: each log line is then one JSON object (Elastic Common Schema), with the request ID as its own `requestId` field, so the logs can be searched. Locally the lines stay plain text, with the request ID in brackets during a request.

`CLOUDINARY_URL` (`cloudinary://key:secret@cloud`) lets the API upload lesson images; without it uploads answer 500 and nothing is sent. It is a secret: the API's environment only, never the website. The test settings blank it, so tests never upload, whatever your machine has; tests that upload replace `ImageStorage` with a mock. `CLOUDINARY_FOLDER`, default `abodebase/local`, keeps each machine's uploads apart in the one Cloudinary account: set it to `abodebase/live` on Render.

`SENTRY_DSN`, unset locally, in tests and in CI, is set on Render only. Without it the Sentry SDK sends nothing (ADR-0014). `web` reads `NEXT_PUBLIC_SENTRY_DSN` the same way, set in Vercel only. Next.js builds it into the browser code, so redeploy after changing it; a DSN is not a secret.

`OpenApiDocumentTest` writes the document to `api/openapi.json` on every test run (the test settings switch springdoc on and sort the keys, so the output is stable). Commit it with any change to a controller or DTO, then run `npm run api:types` in `web/` and commit `web/src/lib/api/schema.d.ts` too. CI regenerates both and fails if either committed copy is out of date. Never edit `schema.d.ts` by hand.

Mark every response DTO field the API always sends with `@Schema(requiredMode = Schema.RequiredMode.REQUIRED)`, and add `nullable = true` when its value can be `null` (as `deletionRequestedAt`). For a field that holds another DTO, springdoc writes that wrongly, so `OpenApiConfig.nullableReferences` rewrites it as "that object or null" (`ImageBlockResponse.image` gives `ImageResponse | null`; `OpenApiDocumentTest` checks it). Otherwise the generated types make it optional. Request DTOs are covered by their validation annotations. `springdoc.default-produces-media-type` is `application/json`, so responses are typed as JSON.

**The website calls the API only through `web/src/lib/api/client.ts`.** Use `unwrap(api.GET(...))`, which returns the data or throws an `ApiError` with `status`, `message` (the ProblemDetail `detail`) and `fieldErrors` (a list of messages per field). The client adds `X-CSRF-TOKEN` to every POST, PUT, PATCH and DELETE and fetches a new token after login, logout and account deletion. The login and registration pages fetch the token as soon as they open (decided 2026-12-22): the request is needed anyway, and it wakes the sleeping Render API while the visitor types. Call `logout()` from it, since logout is not in the generated types. `ProblemDetail` in that file is the only hand-written API type, because springdoc does not list error responses. The client is browser only (`import "client-only"`): its cached CSRF token must never be shared between visitors on the server. **Server Components read through `serverApi()` in `web/src/lib/api/server.ts`** (`import "server-only"`), which makes a new client for each request, sends the visitor's cookies straight to `API_URL` and never caches. **Public pages read published content through `publicApi()` in `web/src/lib/api/public.ts`** instead: it sends no cookies and keeps each answer for 5 minutes (`PUBLIC_CACHE_SECONDS`, with `export const revalidate = 300` on the page), so pages stay quick and survive the API sleeping for a while. "Not found" answers are not kept, so publishing shows at once, but unpublishing or archiving takes up to 5 minutes to leave the site; the admin's messages say so. Never use `publicApi()` for anything that depends on who is signed in. It only reads, so it needs no CSRF token. **Every admin page calls `requireAdmin()`** from `src/features/auth/session.ts`, which redirects anyone but the admin to `/admin/login`; pages behind it live in the `app/admin/(protected)/` route group, whose layout calls it too. Call it in each page as well as the layout, because Next.js does not run a layout again when moving between its pages. Keep `/admin/login` outside that group, or it redirects to itself. This only decides which page a visitor sees: the API still checks every admin request.

`ABODEBASE_REGISTRATION_ENABLED`, default `false`, opens `POST /api/auth/register`. Keep it off on the public site until milestone 11. Set it to `true` locally to sign up test accounts by hand. The tests switch it on in `api/src/test/resources/config/application.yaml`, and `RegistrationService` checks it before anything else, so a closed endpoint never reveals which usernames or emails are taken.

**The integration tests run on a throwaway database** (ADR-0010). `api/src/test/resources/config/application.yaml` sets the datasource to `jdbc:tc:mysql:8.0:///abodebase?TC_DAEMON=true`, so Testcontainers starts a fresh MySQL 8.0 container for each test run and removes it afterwards; the tests never touch the database in the `DB_*` variables. Docker Desktop must be running for `.\mvnw.cmd test`. The `ABODEBASE_ADMIN_*` variables must still be set: `AdminInitializer` creates the admin in the empty container from them, and the tests log in with them. The tests leave users behind and the cleanup test hard-deletes every account past its grace period, which is why they must never point at data that matters. MySQL 8.0 is used because TiDB behaves like it. The scheduled version of that cleanup runs daily at 3 a.m. (`abodebase.deletion-cleanup.cron`); `api/src/test/resources/config/application.yaml` sets it to `"-"` so it never fires during tests. That file is merged over the main settings, so don't move it to `src/test/resources/application.yaml`, which would replace them.

## Current state

- **API:** registration, login, logout, current user, account deletion and admin user status are built. The `content` domain has the lesson tables (`V3__`) and the lesson content tables (`V4__`: sections, blocks, the heading, text and code block tables, `published_content` and `published_topics`), mapped so far as `ContentSection` and the block entities: `ContentBlock` is abstract, and `HeadingBlock`, `TextBlock`, `CodeBlock`, `KeyWordBlock` (`V5__`, term and definition) and `QuizBlock` (`V7__`, ADR-0019: its `QuizQuestion`s in order, each with its `QuizAnswer`s, removed with it; publishing needs 1 to 5 questions, each with text, 2 to 4 filled answers, exactly one correct, and an explanation) extend it (`V6__` adds the `images`, `image_blocks` and `published_images` tables; `Image` maps an uploaded file, never changed once saved and found through its own document, and `PublishedContent.images` records the images a copy shows; `ImageBlock` (`image_blocks`) points to its `Image`, which may be empty until a file is chosen and must belong to the same lesson, else "Image not found.", and publishing needs the image and a description; `ImageService` uploads through the `ImageStorage` interface, whose one implementation is `CloudinaryImageStorage`) with joined inheritance, so `block_type` is written by Hibernate from each class's `@DiscriminatorValue`; `PublishedContent` maps `published_content` with its ID taken from the document, so publishing again replaces the copy, its JSON as a `String`, and its topics through `published_topics`. MySQL returns stored JSON in its own form, with spaces added, so never compare it character by character), entities, `LessonService` with the admin lesson endpoints, `SectionService` and `BlockService` with the admin section and block endpoints, `PublishService`, which writes the copy readers see (`PublishedDocument` and `PublishedBlock`, format version 1, the stored format kept apart from the editor's DTOs; each block handler builds its own part and names what stops it being published), (positions run 0, 1, 2... with no gaps; `LessonContentLookup` finds a section or block only through its lesson, so another lesson's ID is "not found"), and `PublicLessonService` with the public ones (only GET under `/api/lessons` is open in `SecurityConfig`), which read only the published copy through `PublishedContentRepository`, joined to the lesson for its slug and first publish date: lists, filters and the lesson page never show a draft edit. `updatedAt` is the latest publish. `Area` and `LessonStatus` live in `content.dto`, not `entity`, because controllers take them as parameters and `ArchitectureTest` forbids controllers from touching `entity`. List endpoints return `PageResponse` (`items`, `page`, `size`, `totalItems`, `totalPages`). Don't put `@Validated` on a controller: Spring MVC checks `@Min`/`@Max` on parameters itself and answers 400, while `@Validated` turns a bad value into a 500.
- **Web:** a welcome home page with a "Browse lessons" link to the Learn page (built in advance: it asks the API for nothing), friendly `error.tsx` and `not-found.tsx` pages, the public `(public)` layout with the site header and footer (the header's main links, only Learn so far, are in `components/layout/site-nav.tsx`: beside the logo from 1280 px, behind a Menu button below it, and only the house shows below 400 px; there is no Log in until milestone 11), the `admin` layout (logo-only header, no footer, `noindex`) with the `/admin/login` page and its log in form (`src/features/auth/login-form.tsx`), the admin home at `/admin` (behind `requireAdmin()`) and the lesson library at `/admin/lessons` (`src/features/lessons/`, a table on tablets and up and stacked cards on phones, 20 a page, with status filter links and a "Find a lesson" box that keep the view in the address: `?status=`, `?q=`, `?page=`, read and written only through `library-view.ts`) the public Learn page at `/lessons` (in the `lessons/(list)` route group, so its loading message does not wrap the lesson page; every published lesson as a card, three across on wide screens and one on phones, with area pills, "Language or tool" and "Sort by" kept in the address by `learn-view.ts`: `?area=back-end&topic=java&sort=a-z`; no Courses switch until milestone 7), the public lesson page at `/lessons/{slug}` (the published copy: title, area, "In short", languages and tools, then "On this page" (sections and their headings, beside the lesson from 1280 px, above it below, folded up) and the sections, each block drawn by its own component in `features/lessons/reader/` (an image by `lesson-image.tsx` with `next/image`: its width and height keep its space, its description is the `alt`, its caption below; every `next/image` goes through `src/lib/cloudinary-loader.ts` (`images.loaderFile`), which asks Cloudinary for each width in the best format, so phones get a small copy); code scrolls inside its own box and has a Copy code button that reports in a status line; drafts and archived lessons show "Page not found"), and the lesson form at `/admin/lessons/new` and `/admin/lessons/{id}` (`lesson-form.tsx`; a draft saves with only a title, and the web address follows the title until changed; its Status box publishes (not on a new lesson, which has no content yet), publishes changes to a published lesson, unpublishes, archives and restores, confirming Unpublish and Archive first; below the details sits the content editor, `features/lessons/editor/content-editor.tsx`: add, rename, delete and move sections (↑ and ↓, saved through `PUT .../sections/order`), and add, edit and delete heading, text, code, key word and image blocks (an image block uploads its file at once through `editor/image-field.tsx`, which refuses a wrong type or more than 4 MB before sending and shows the chosen picture small, then saves the block; it also has a Description, needed to publish, and an optional Caption; a block with a chosen picture asks before it is deleted; a key word has a Term and a Definition; a quiz (`editor/quiz-editor.tsx`, ADR-0019) starts with one question and two answers, the first marked correct, and each question has its Question, 2 to 4 answers with a round button for the correct one, and "Why is it correct?"; typing saves after the pause, choosing the correct answer saves at once, and adding or removing a question or answer saves at once and takes the IDs the API gives, keeping any typing by ID; the lesson page does not draw quizzes yet; the reader leaves it out of the lesson text and lists the words under "Vocabulary", in lesson order: in a right-hand column from 1280 px, which narrows the lesson column, and between "On this page" and the lesson below that, folded up like it (`FoldBelowWide`, so the lesson starts near the top); each word is a button opening `reader/vocabulary-list.tsx`'s modal `<dialog>` with its definition, closed by Escape, Close or a click outside, with focus back on the word; no key words, no list and the old two-column layout), each saved as it is made (typing after an 800 ms pause or on leaving the field, one request at a time, in order) with a status line and Try again; deleting something with content asks first; Publish waits for unsaved typing through `content-saves.ts`; blocks move by their grip, at the top right of each block's bar, or by ↑ and ↓, which cross section edges and are off only at the very start and end of the lesson; a move shows at once and saves the whole layout in one request; `drag-picture.ts` draws our own copy of the dragged block (ADR-0018). Playwright's `dragTo` jumps straight to its target, which may be off the screen, so `e2e/admin-lessons.spec.ts` drags with `dragOnto`, which scrolls first and moves the pointer in steps; the form keeps the sections, so the Status column shows them too: "Ready to publish?" adds the content checks from `editor/content-checks.ts` (the same rules as `PublishService`), and the Outline below it lists each section (H2) and its headings (H3), live, and puts the cursor in the one chosen; the form has two columns from 768 px (a 280 px side column, 320 px from 1280 px, as in `block-editor.html`), and that side column stays in view and scrolls on its own, so the outline can sit beside the content while the page scrolls through it; a Preview button saves the details and any waiting typing, then opens `/admin/lessons/{id}/preview`: the saved draft under a "Preview" banner, drawn by `reader/lesson-article.tsx`, the same component as the public lesson page, with gaps named ("Untitled section 2") by `editor/preview-document.ts`). The `admin` layout asks `getCurrentUser()` and, for the admin only, puts the menu (`AdminNav`: Home, Lessons) and the Log out button in the header; it treats an unreachable API as signed out so the log in page still works while the API wakes. Signing in and out call `router.refresh()`, because Next.js does not draw a shared layout again on its own. the shared components in `src/components/ui/`, Playwright and axe tests in `e2e/` (96: 88 at four screen sizes and the 8 Markdown rules at one), Sentry error reporting (`src/instrumentation*.ts`) and Vercel Web Analytics on public pages, plus `src/proxy.ts`, which passes `/api/...` requests to the API, and the typed API clients in `src/lib/api/` (`client.ts` for the browser, `server.ts` for Server Components). The free Render API sleeps after 15 minutes without traffic and can take over 2 minutes to wake (the website gives up first, with a 502); since 2026-12-24 UptimeRobot's checks every 5 minutes keep it awake, so it sleeps only if they stop. After a deploy or restart, open `/actuator/health` before testing through the website.
- **`docs/`:** `planning/roadmap.md`, `decisions/`, `security/threat-model.md` (assets, attackers, attacks and their defences; update it when a feature changes what is at risk), `case-study/case-study.md`, and the mockups and logo in `design/` have content. `style-options.html` holds every public screen designed so far (home, course list, course, lesson, quiz, log in, article, article list, search, account, recovery), `block-editor.html` the editor, `admin-lessons.html` the admin lesson library and lesson form, and `admin-courses.html` the admin course list and the create and edit form with its course outline. The other files are empty.
- **Git:** milestone 1 (`feature/user-login`) was merged into `working` and `main` on 2026-12-18 with merge commits, which keep the step-by-step history. Use merge commits, not squash, for later branches too.

### Endpoints

| Method and path | Access | Result |
|---|---|---|
| `GET /api/auth/csrf` | Public | 200; body is `token`, sent back in the `X-CSRF-TOKEN` header. Login replaces the token, so request a new one after it |
| `POST /api/auth/register` | Public | 201; 403 while registration is switched off |
| `POST /api/auth/login` | Public | 200; body is `identifier` (username or email) and `password` |
| `POST /api/auth/logout` | Public | 200 |
| `GET /api/auth/me` | Signed in | username, email, roles, deletionRequestedAt |
| `DELETE /api/users/me` | Signed in, password | 204; starts the 30-day grace period and logs out |
| `POST /api/users/me/cancel-deletion` | Signed in | 204 |
| `DELETE /api/users/me/permanent` | Signed in, password | 204; deletes immediately |
| `GET /api/admin/users`, `GET /api/admin/users/{id}` | ADMIN | 200 |
| `PATCH /api/admin/users/{id}/status` | ADMIN | 200; body is `enabled` |
| `GET /api/admin/lessons` | ADMIN | 200; one page, newest change first; `page` (from 0), `size` (1-50, default 20), optional `status` and `q` (part of the title, any case, up to 120 characters) |
| `GET /api/admin/lessons/counts` | ADMIN | 200; `all`, `draft`, `published`, `archived`: how many lessons each status holds, whatever the search |
| `GET /api/admin/lessons/{id}` | ADMIN | 200 |
| `POST /api/admin/lessons` | ADMIN | 201; body is `title`, `slug`, optional `summary`, `area` and `topics` (at most 5); starts as a draft |
| `PUT /api/admin/lessons/{id}` | ADMIN | 200; same body; the slug is locked while published |
| `POST /api/admin/lessons/{id}/publish` | ADMIN | 200; publishes a draft, or replaces a published lesson's copy with its draft ("Publish changes"). Needs a summary, an area and at least one section, every section with a title and a block, and no empty block; else 400 listing each problem. An archived lesson must be restored first |
| `PATCH /api/admin/lessons/{id}/status` | ADMIN | 200; body is `status` (`DRAFT` or `ARCHIVED`; `PUBLISHED` is refused, use `/publish`). Taking a lesson off the site deletes its copy |
| `POST /api/admin/lessons/{id}/sections` | ADMIN | 201; body is optional `title` (up to 120); added at the end; at most 200 a lesson |
| `PUT /api/admin/lessons/{id}/sections/{sectionId}` | ADMIN | 200; same body; renames it. A section of another lesson is "Section not found." |
| `PUT /api/admin/lessons/{id}/sections/order` | ADMIN | 200, the sections in their new order; body is `sectionIds`, every section of the lesson exactly once, else 400 |
| `DELETE /api/admin/lessons/{id}/sections/{sectionId}` | ADMIN | 204; its blocks go with it, and the sections after it move up |
| `POST /api/admin/lessons/{id}/images` | ADMIN | 201, `id`, `url`, `width`, `height`; a form with one `file` part: PNG, JPEG or WebP by its first bytes, at most 4 MB (413 above, before it is read), at most 30 an hour (429). Stored in Cloudinary behind `ImageStorage` (ADR-0007); an image block then names it by `imageId` |
| `GET /api/admin/lessons/{id}/content` | ADMIN | 200; `sections` in order, each with its `blocks` in order: the draft the editor shows |
| `POST /api/admin/lessons/{id}/sections/{sectionId}/blocks` | ADMIN | 201; body is a block with its `type` (ADR-0017): `HEADING` (`text`, up to 120), `TEXT` (`markdown`, up to 10,000), `CODE` (`language` required, `code` up to 10,000), `KEY_WORD` (`term` up to 80, `definition` up to 500) `IMAGE` (`imageId` of an image uploaded to this lesson, `description` up to 250, `caption` up to 200) or `QUIZ` (`questions`, at most 5, each with an optional `id`, `question` up to 250, `explanation` up to 500 and `answers`, at most 4, each with an optional `id`, `answer` up to 200 and `correct`; the whole quiz is sent with every edit: an `id` keeps that question or answer, none makes a new one, one left out is deleted, and an `id` the quiz doesn't have is 400); added at the end; at most 100 a section |
| `PUT /api/admin/lessons/{id}/blocks/{blockId}` | ADMIN | 200; same body; the `type` must match the block's, else 400 |
| `DELETE /api/admin/lessons/{id}/blocks/{blockId}` | ADMIN | 204; the blocks after it move up |
| `PUT /api/admin/lessons/{id}/blocks/order` | ADMIN | 200, the whole new layout (as `/content`); body is `sections`, each `sectionId` with its `blockIds` in order, naming every section and block of the lesson exactly once, else 400. Moves blocks between sections, keeping their IDs; the order of the sections in the body is not used |
| `GET /api/lessons` | Public | 200; one page of published lessons; optional `area`, `topic` (a topic slug), `sort` (`NEWEST` default, or `TITLE`), `page`, `size` (1-50) |
| `GET /api/lessons/filters` | Public | 200; the areas and topics that published lessons use |
| `GET /api/lessons/{slug}` | Public | 200; a published lesson with its `content` (sections, each with blocks by `type`); 400 "Lesson not found." for drafts, archived and unknown slugs |
| `GET /actuator/health` | Public | 200 |

Every POST, PATCH and DELETE also needs a CSRF token. Bad input and unknown IDs return 400, missing or failed authentication 401, wrong role or missing CSRF 403, and rate limits 429.

Errors are JSON in Spring's `ProblemDetail` format (ADR-0008): the message is in `detail`, and form errors also list messages by field in `errors`. Throw `BadRequestException` for mistakes the user can fix, and only with text meant for users. `GlobalExceptionHandler` (`common.exception`, with `BadRequestException`) handles errors any domain can raise and the catch-all 500; a domain's own errors go in its own advice, such as `AuthExceptionHandler`, marked `@Order(Ordered.HIGHEST_PRECEDENCE)` so Spring asks it before the catch-all. `SecurityErrorHandler` handles requests that Spring Security refuses. Failed logins always give the same message, whatever the cause.

## Account rules (decided)

- **Auth is session-based** with an HTTP-only cookie. No JWT in `localStorage`.
- **The session cookie is `Secure` and `SameSite=Lax`, and a session expires after 4 hours idle.** Reading a lesson sends no requests, so a short timeout would log readers out mid-lesson. `Strict` would drop the cookie when someone follows a link to the site from elsewhere, and CSRF tokens already block forged requests. `SessionCookieTest` checks all of this against the real server, because MockMvc never applies these settings.
- **One admin, ever.** It is created from environment variables only when the users table is empty. Everyone else is `USER`. Do not build role management.
- The admin account cannot be disabled.
- **The admin must use two-factor login before the first public release** (planned, not built): an authenticator app plus one-time recovery codes. Write an ADR first. For learners it is optional and comes after milestone 11.
- **Nobody can change another person's username, email or password, including the admin.** Everyone, admin included, changes their own, and must enter their current password. The admin can only view, disable or delete other accounts.
- **Published content is readable without an account.** Accounts are for saving progress and creating personal flashcards.
- **Usernames:** 3-30 letters and digits only, stored lowercase, unique, and checked against the reserved names and `username-blocklist.txt`. Matching is on the whole name, not substrings.
- **Emails:** unique, stored lowercase.
- **Avatars are a fixed set of original drawings kept in the website's code** (decided 2026-12-22, built in milestone 11). The database stores only the chosen name (such as `fern`) in one short column on `users`, and the API rejects any name not on its list. Everyone shows their initials until they choose, and again if a drawing is retired. No photo uploads.
- **The account page is settings only** (profile, password, your data, delete account), one page of sections; learning progress has its own page. See `style-options.html`.
- **Passwords:** 8-72 characters with at least one letter and one number, hashed with BCrypt.
- **Rate limits:** 5 failed logins per identifier + IP, and 5 registration attempts per IP, each in a 15-minute window.
- **Disabling a user** blocks login and expires their active sessions.
- **Deleting an account** requires the password. A pending account keeps `enabled = true` and **can still log in**, but the UI must show only a recovery screen: days remaining, and recover or not. Hard delete follows after 30 days.

## Known gaps

The planning checklist marks some of these done, but the code does not support that. Remove each entry when it is fixed and tested, and keep the other numbers, because the roadmap refers to them.

**Fix before calling accounts finished**

7. **Deletion ends only the current session.** Sessions on other devices survive.
8. **The pending-deletion restriction is not enforced by the API.** Those users can reach every signed-in endpoint.
9. **`SessionRegistry` is not told when sessions end**, because there is no `HttpSessionEventPublisher`. Stale entries accumulate.
10. **Email length is not validated.** Over 255 characters reaches the database. Simultaneous duplicate registrations can also surface as a 500.

**Fix before deployment**

12. Rate limits are held in memory, so they reset on restart and are not shared between instances.

## Roadmap

Work in **vertical slices**: migration, API, tests, UI, then the next slice. Don't build a whole layer ahead of the others.

The accepted build order, tables and "done when" checks are in [docs/planning/roadmap.md](docs/planning/roadmap.md). In short: safe login, design basics, admin login, lessons, the lesson editor and reader, key words + images + lesson quizzes, the home page, courses and modules, articles, **first release**, then flashcards, learner accounts, personal flashcards and progress, search and learning paths.

Don't build later items early, but don't design them out either.

> **Changing an email needs care.** The session principal *is* the email, and `/me`, account deletion and session expiry all look users up by it. An email change breaks live sessions unless they are refreshed or expired, or the principal becomes the user ID.

## Content model (planned)

```text
Course > Module > Lesson > Section > Content Block
```

- **Lessons are reusable.** A lesson can sit in several modules and courses through `module_lessons`, which also stores its position. Never put `module_id` or `display_order` on `lessons`.
- **Topics are one shared list (ADR-0016).** Languages, tools and article topics live in `topics` (1-40 characters: letters, digits, spaces and `+ # . -`; unique ignoring case), linked through a join table per kind of content (`lesson_topics`, later `course_topics`, `article_topics`), at most 5 each. Those join tables hold the draft; publishing copies a lesson's or article's topics into `published_topics` (document_id, topic_id), which public pages filter by. Only the admin creates them while editing, and the API reuses an existing name before making a new one. Readers see "Languages and tools" on lessons and courses, "Topics" on articles.
- **Lessons exist on their own (ADR-0015).** Each lesson is at `/lessons/{slug}` and is readable once published, even in no course; it has its own area and languages and tools. `/courses/{course}/lessons/{lesson}` shows it inside a course and works only when that course is published and contains it, otherwise it redirects to `/lessons/{slug}`. Both name `/lessons/{slug}` as canonical.
- Editing a shared lesson changes it everywhere, and it cannot be deleted while a module uses it.
- **Section is a real entity**, not a block type. Each section can have its own flashcards.
- A lesson or article is an ordered list of blocks, not fixed columns. Block types: heading, text, code, key word, image, callout, check-in, flashcard set, quiz.
- Lessons and articles each own a `content_documents` row, which holds the sections (ADR-0004). `content_blocks` holds `id`, `section_id`, `block_type`, `display_order` and timestamps. Each type's data lives in **its own table** (`heading_blocks`, `text_blocks`, `code_blocks` and so on), not a JSON column.
- **Editing a published lesson or article never changes what readers see** until the admin presses "Publish changes". The block tables hold the draft; publishing saves a read-only JSON copy in `published_content`, and public pages read only that (ADR-0006). This covers everything readers see, the title, summary, area and languages and tools as well as the content (decided 2026-12-27): from milestone 5, saving a published lesson's details no longer shows them on the site. When a block type's stored shape changes, the same release converts the saved JSON with a migration and bumps `format_version`, so the reader handles only the current version. Never rebuild published copies from the block tables: they hold the drafts.
- Text blocks store simple Markdown: bold, inline code, links and lists. The admin types the symbols; there is no formatted-as-you-type editor in the first version. Never render raw HTML. `features/lessons/reader/markdown.ts` parses it into a small tree that React draws, so all text is escaped; a link becomes one only for `http`, `https` or a path on this site (`/...`), otherwise its words stay as plain text. `e2e/markdown.spec.ts` checks these rules (at one screen size, since it needs no browser). ESLint's `react/no-danger` rule fails the build if `dangerouslySetInnerHTML` is used (ADR-0013).
- **Three heading levels only:** H1 is the lesson or article title, H2 a section title, H3 a heading block. No H4.
- The editor shows a live lesson outline under the course outline: section titles (H2) and the heading blocks inside them (H3). It updates on every edit, move and delete, and clicking an entry jumps to it.
- Blocks have stable IDs. Never identify one by its position.
- Reordering is drag and drop from the first version, with a library, by mouse and touch, and ↑ and ↓ buttons on each block as a backup (decided 2026-12-28). The arrows also cross section edges: ↓ on a section's last block moves it to the top of the next section. Both send the same layout request (`PUT .../blocks/order`), and the API validates and saves the new order. The editor has one user, the owner, so it has no keyboard drag mode and no screen reader announcements of moves; its controls are still buttons with names, 44 px, and its pages still pass axe. Every public page keeps the full accessibility rules.
- The frontend maps `block_type` to a React component.
- Quizzes are short multiple-choice checks shown **inside the lesson**, never on their own page, with instant feedback and an explanation. Follow the editor preview; the separate quiz page in `style-options.html` is out of date. No account is needed and no score is saved yet. **Questions belong to their quiz block (ADR-0019):** `quiz_blocks`, `quiz_questions` and `quiz_answers`, each with a stable ID; 1 to 5 questions, 2 to 4 answers, exactly one correct, and an explanation. Tests have their own questions, never a lesson's. The published copy carries the correct answer and explanation, so the reader checks answers in the browser and a quiz never counts for anything.
- Larger tests for modules, courses and learning paths come later. ADR-0003 attaches tests only to modules, so course and path tests need a new ADR then.
- The term is **flashcard**, never "notecard", in code, tables and UI.
- Courses and lessons have a unique `slug`. Both have a status of `DRAFT`, `PUBLISHED` or `ARCHIVED`, and learners see only published content.
- Signed-in learners can **highlight lesson text to make a flashcard**, or write their own. This is the signature feature, so keep lesson text selectable and block IDs stable. **Creating flashcards requires an account**; visitors can only study the official sets made by the admin.
- Lessons must be easy to scan: a short summary first, clear headings and an outline.
- Key word, image and quiz blocks are in the first release. Flashcard sets come after it.
- **Key words appear to readers as a vocabulary list, not in the lesson text.** The list sits to the right of the lesson (above it on phones), in lesson order. Clicking a word opens its definition in an overlay that closes with Escape, the button or a click outside. No key words, no list.
- Images are stored in Cloudinary and uploaded through the API; the database keeps only the ID, URL, size, description and caption (ADR-0007). PNG, JPEG or WebP of **at most 4 MB** (decided 2026-12-29, stricter than ADR-0007's 10 MB: the owner's images are smaller, and it keeps every upload under Vercel's 4.5 MB request limit), never SVG. **Every upload carries the incoming transformation `c_limit,w_2400,h_2400`**, so Cloudinary stores a processed copy instead of the original: that removes photo details such as GPS location and caps the size. Checked on 2026-12-29: without it the stored original keeps its GPS data (the stored size equals the file sent) and only the copies Cloudinary serves are stripped.
- **An image is deleted from Cloudinary only when neither the draft nor the published copy uses it** (decided 2026-12-29). Publishing records the images a copy uses in `published_images (document_id, image_id)`, as `published_topics` does for topics, so this is a query, never a search through the stored JSON. So swapping or deleting an image in a draft deletes it at once only if readers can't see it; on a published lesson it goes at the next "Publish changes". Unpublishing and archiving keep every image the draft still uses, so the lesson can be published again. The API asks Cloudinary to delete after its own change is saved, never inside it; a nightly clean-up retries failed deletions and removes uploads that never reached a block within a day. In the code: a change that lets images go (a swap, a deleted block or section, Publish changes, Unpublish or Archive) names them with `ImageCleanupService.release()`; once it is saved, only those are checked and deleted if unused, so an upload not yet in a block is never touched. The file goes before the row, so a failure keeps the row for the nightly run (`abodebase.image-cleanup.cron`, 3:30 a.m., `"-"` in the test settings). A new kind of change that drops images must call `release()` too. `ImageCleanupServiceTest` saves for real instead of rolling back, because the check runs only after a save. The editor has no undo, so the owner keeps the original files.
- Images need a description for screen readers before a page can be published.
- Adding a block type must not require changing existing ones. A new type is a subclass of `ContentBlock` with its own table joined on `block_id` (`@PrimaryKeyJoinColumn`), a `@DiscriminatorValue` matching a new `BlockType` value, and a migration that adds its table and lengthens the `ck_content_blocks_type` list; then a request and a response subclass, each added to its base class's `@JsonSubTypes` list and `@Schema` mapping, and a handler in `content.service.block` that extends `TypedBlockHandler`. Handlers get the lesson's document ID: a type that points to something of its lesson's (as an image) overrides `fill(block, request, documentId)`, and one that shows images overrides `images(block)`, so publishing records them in `published_images`; the others need neither. `BlockService` refuses to start if a `BlockType` has no handler.
- **A `type` field chooses the shape of a block's JSON (ADR-0017).** Every block request and response has `type` (the `BlockType` name) plus that type's own fields: `{ "type": "CODE", "language": "JAVA", "code": "..." }`. `BlockRequest` and `BlockResponse` are abstract, with `@JsonTypeInfo(use = Id.NAME, property = "type")` and a fixed `@JsonSubTypes` list; never use `Id.CLASS`, which lets the JSON name any class. One handler per type creates, edits and describes its blocks, and `BlockService` picks it by type with no `switch`. An edit never changes a block's type. The published copy uses the same `type` field. The base classes also carry `@Schema(oneOf = ..., discriminatorProperty = "type", discriminatorMapping = ...)`, without which the generated types name each subtype after its Java class; and `OpenApiConfig` (`common.config`) turns each subtype into a complete shape of its own, because springdoc's "parent is one of its children, each child is the parent plus its fields" loop makes openapi-typescript accept any value. Checked on 2026-12-28: narrowing `block.type === "CODE"` gives typed `block.code`, and a wrong field or type fails to compile.
- A **course** teaches one subject. A **learning path** orders several courses.
- **Resources are cheat-sheet web pages, not uploaded PDF files** (decided 2026-12-22): short, dense, organised notes written in the block editor, published like lessons, found by search, with print styles and a "Print or save as PDF" button so the browser makes the PDF. No files are stored. They come after the first release; plan them then, with an ADR for the content model.
- Search finds the lesson that answers a question such as "how do I center a div"; it does not generate an answer.
- There is no in-browser code execution.

**Learning areas:** Front End, Back End, Databases, Mobile, Software Engineering, Security, DevOps & Tools.

## Frontend direction

- **Navigation:** a top bar for what to do (Learn, Learning Paths, Certifications, Resources, Articles, Profile) and a left sidebar that changes with the section. **Below 1280 px the links fold into a menu button that opens a dropdown under the header, not a drawer** (decided 2026-12-22): Escape, a click outside or choosing a link closes it and focus returns to the button; Log in (or the account) always stays visible. **Search is a box in the header** on every page except the search page; below 768 px it is an icon that opens a search row. Below 400 px the header shows only the house, with "AbodeBase" kept for screen readers. The mockup is `style-options.html`. Admin is not linked publicly and lives at `/admin/login`.
- **Feel:** a cozy study library rather than a corporate dashboard. Name idea: "abode" + "database". Tagline: "Your home base for tech education".
- **Mobile first.** Mock sizes: 320x568, 768x1024, 1280x720, 1440x900.
- **Every screen** needs loading, empty and error states.
- **Accessibility is required:** semantic HTML, labels, keyboard use, visible focus, announced errors, reduced motion and WCAG AA contrast.

**Look (decided):** warm, cozy, clean and polished enough to lead a portfolio. The beach is in the **colors and light only**. No literal beach imagery such as shells, sea, sand dunes or boats, and no neon or generic template style. Light theme only; don't build dark mode. The mockups are `docs/design/style-options.html` (public site) and `docs/design/block-editor.html` (admin lesson editor).

**Artwork:** original vector art. The main motif is window light and soft plant shadows on a sand-colored wall, with an occasional real plant. Course covers are abstract shapes that hint at the subject, not technology logos. Don't use generated photos or copy the concept images in the planning notes.

**Logo:** the owner's own design, a house with code brackets and a leaf growing from a circuit, redrawn as `docs/design/abodebase-icon.svg`. Its colors are final ("Driftwood"): house `#5A4232`, leaf `#5F7048`, base `#B76F4C`.

**Layout:** the hero shows a highlighted sentence becoming a flashcard, the signature feature. Below it, content on the left and a sidebar of cards on the right, in soft, rounded containers. Visitors see a "where to start" list in the sidebar; signed-in learners see a greeting, progress and where they left off.

**Editor feel (owner approved, keep it):** follow `block-editor.html` closely. The block being used gets a dark palm edge, a dragged block fades, and a thick terracotta line shows where it will land. Two changes from that mockup (owner, 2026-12-28): each block's drag grip sits at the **right** of its top bar, so a finger on a tablet doesn't reach across and cover the block; and dragging uses Pragmatic drag and drop (ADR-0018) with the browser's own drag picture hidden (`disableNativeDragPreview`) and our own copy of the block following the pointer from where it was grabbed, because Android always centres the browser's picture under the finger. Keep both; the drag code loads only in the editor.

**Segmented control (owner's idea, 2026-12-22, not built):** where a screen switches between a few views or filters, the choices are separate pieces with small gaps that read as one long pill: the first is fully rounded on its left end, the last on its right end, and the inner corners are only slightly rounded. The selected piece turns `ink` with linen text and becomes a whole pill of its own. First used for All, Lessons, Articles, Resources and Flashcards on the search page, where on phones the row scrolls inside itself, never the page (milestone 13; see `style-options.html`); build it then, not ahead. If it switches views on the same page it is a tab list (`role="tablist"`, arrow keys move between tabs); if each choice opens another page it is a `nav` of links with `aria-current`. The selected choice must differ by more than color (its pill shape and bold text), the change of shape uses `motion-safe:`, and each choice is at least 44 px tall.

**Fonts:** Marcellus for headings, Mulish for reading, JetBrains Mono for code.

| Use | Color |
|---|---|
| Page background | `#F8F3EA` linen |
| Containers and header | `#FFFDF9`, border `#E8DCCB` |
| Hero wall | `#E6D3B7` sand |
| Palm tint: summaries, selected items | `#E4E8D8`, border `#CBD3B9` |
| Light sand: flashcards, key terms | `#F1E4D0`, border `#DCC6A4` |
| Sea glass: quizzes | `#DDE8E1`, border `#B7CBC1` |
| Main / secondary text | `#2F261D` / `#685A4B` |
| Main buttons and links | `#4A5A3C` palm |
| Feature bands | `#36432F` deep palm |
| Flashcard buttons | `#97523A` terracotta |
| Quiz buttons | `#3C5F58` deep sea glass |
| Code blocks: background / text | `#33312B` / `#F2EFE8` |

Don't promise features the site lacks: no hands-on coding, and no "popular" label without real data.

Never show correct or incorrect by color alone.

## Conventions

**API**
- Package by domain under `com.abodebase.api`, with `controller`, `service`, `repository`, `entity`, `dto` and so on inside, as in `auth/`.
- **Domains share data by ID and through services (ADR-0011).** A reference to another domain is a `UUID` column with a database foreign key, never a JPA relationship to its entity. Call the other domain's service and get a DTO; never use its `entity` or `repository` packages.
- Controllers handle HTTP, services hold the rules, repositories query. Use constructor injection.
- **The website's API types are generated (ADR-0012).** springdoc's OpenAPI document is the contract between `api` and `web`; the TypeScript types come from it and are never edited by hand, and the website calls the API only through one typed client.
- Never return entities. Use DTOs, and never expose `passwordHash`. **Services return DTOs**: entities stay inside the service layer, and controllers never use entity or repository classes (decided 2026-12-20). `ArchitectureTest` enforces this, so `verify` fails if a controller does.
- Match the existing style: no Lombok, four-space indents, one argument per line in long calls, and `// =====` section banners.
- Paths start with `/api`, with no version prefix. Admin operations go under `/api/admin/**`, which is already protected.
- **Deny by default.** `SecurityConfig` ends with `anyRequest().denyAll()`, so a path is refused (401 signed out, 403 signed in) unless a rule opens it. A new public endpoint must be added to its list, with a test. springdoc's pages are opened only when `springdoc.api-docs.enabled` is true. Keep `dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`: without it, a request refused on the way in (such as a 400 from the firewall) reaches the visitor as a misleading 401. MockMvc never goes through the error reply, so `ErrorReplyTest` checks it on the real server.
- **Every request has an ID** for the logs. `web/src/proxy.ts` and `serverApi()` send a new UUID in `X-Request-ID`, replacing any the browser sent; `RequestIdFilter` (`common.config`, before Spring Security) puts it on every log line as `requestId` and sends it back in the response. It accepts only a UUID and makes a new one otherwise, so nobody can write their own text into the logs.
- **Only unexpected errors go to Sentry (ADR-0014),** through `ErrorReporter` (`common.service`), which `GlobalExceptionHandler`'s catch-all 500 handler calls and which tags each event with the request ID. Never report a 4xx. `SentryConfig` (`common.config`) removes every request header, cookie, body and query string and the user from each event before it is sent, because the website's headers carry `X-Proxy-Secret` and the visitor's address; `SentryConfigTest` checks it, and `LoggingTest` checks that a failed login reports nothing. Don't add Sentry's logging, tracing or profiling modules.
- **Sentry in the website (ADR-0014)** starts in `src/instrumentation-client.ts` (browser) and `src/sentry.server.config.ts` (server, loaded by `src/instrumentation.ts`). Both spread `sentryPrivacy` from `src/lib/sentry.ts`, which switches off every kind of `dataCollection` (version 11 collects IP addresses, cookies and headers by default) and removes request details and the user in `beforeSend`; give any new `Sentry.init` the same. The browser sends reports to `/monitoring` on the site itself, which the server passes on (`serveTunnelIntegration`), so the content security policy keeps `connect-src 'self'`; keep `src/proxy.ts` away from that path. Session reports (`BrowserSession`) are removed, tracing, Replay and Feedback are off, and source maps are neither made nor uploaded (`sourcemaps: { upload: false }`). `error.tsx` reports the crash it catches with `Sentry.captureException`. The build's warnings about `onRouterTransitionStart` (tracing only) and a missing auth token (source maps only) are expected.
- **Vercel Web Analytics (ADR-0014)** is `SiteAnalytics` in `src/components/layout/site-analytics.tsx`, rendered by the `(public)` layout only, so `/admin` is never counted. It sends only the page's address without the part after `?` or `#` (`beforeSend`), because later pages put search words and reset tokens there. It renders only in production builds: in development the package loads a script from `va.vercel-scripts.com`, which the content security policy blocks. On Vercel its script and reports use a random-looking path on the site itself (such as `/93c5b57671c337d0/script.js`, set by Vercel's `NEXT_PUBLIC_VERCEL_OBSERVABILITY_BASEPATH` so ad blockers miss it), so the policy needs no change; in a local production build it asks for `/_vercel/insights/script.js`, which answers 404, as expected.
- **Log security events, never secrets.** Failed logins, limit hits, admin status changes, account deletion steps and the nightly cleanup are logged with SLF4J (`{}` placeholders, a logger named after its own class). Log user IDs, not emails; when a typed identifier must be logged, pass it through `LogMasking.mask()` (`common.validation`), which turns an email into `a***@example.com`. The visitor's address is logged on security events only, never on every request. Never log passwords, tokens, CSRF values or cookies; `LoggingTest` reads the log output during logins and fails if any appear.
- **Security headers are set in `SecurityConfig` (ADR-0013)** on every response: a content security policy of `default-src 'none'` (the API sends only JSON; Swagger UI is left out), `no-referrer`, the website's Permissions-Policy, and HSTS. HSTS is sent on every response rather than only secure ones, because Render ends HTTPS before the API; don't switch on `server.forward-headers-strategy` to fix that instead, since anyone can reach the Render address directly and fake those headers (threat A12).
- Schema changes go in a **new** Flyway migration (next is `V8__`). Never edit an applied one. Hibernate only validates.
- User IDs are UUIDs stored as `BINARY(16)`.

**Tests**
- Ship tests with each feature: success, invalid input, 401, 403, missing CSRF and unknown ID.
- Use unique usernames and emails, clean up what you create, and reset the registration limiter in `@BeforeEach`.
- Never disable, delete or change the password of the admin account in a test.
- JaCoCo's `check` fails `verify` when the whole API is below 90% line or 80% branch coverage (95% and 87% on 2026-12-20). It runs at `verify`, not `test`, so a single test class can still be run with `test`. Raise the minimums as coverage grows; never lower them to get a change through.
- **Website tests are Playwright, in `web/e2e/`.** `playwright.config.ts` runs every test at the four mockup sizes (phone 320x568, tablet 768x1024, laptop 1280x720, desktop 1440x900), in Chromium only until the launch audit. Locally it reuses a running `npm run dev` or starts one; in CI it runs `npm run start` on the production build. Find elements by role and name (`getByRole`) rather than CSS, so the tests also check what screen readers hear. Run `npx playwright install chromium` once after cloning. Tests that only need an API reply answer the request themselves with `page.route` (as `e2e/login.spec.ts` does). `page.route` only catches the browser's requests, not the Next.js server's, so anything behind `requireAdmin()` needs the real API: `e2e/admin-sign-in.spec.ts` signs in with the `ABODEBASE_ADMIN_*` variables, never details written in the file. `e2e/admin-lessons.spec.ts` does the same for the lesson screens; lessons can't be deleted until milestone 7, so each lesson it makes ends archived, titled "E2E lesson" with its screen size and time, and one is left in your local database each time it runs. Locally it skips itself when the API is not running (start it to run it); in CI it never skips. Next.js puts its own hidden `role="alert"` on every page, so find a form's message inside the form (`form [role=alert]`).
- **Every page is checked by axe.** Add each new page's path to the list in `e2e/accessibility.spec.ts`; it must have no WCAG 2.2 A or AA violations at any size. Never silence a rule to get a change through; fix the page. axe catches only part of the problems, so keyboard, zoom and screen reader checks by hand still apply.

**Git**
- Branch from `working`: `feature/<name>` for features, `chore/<name>` for other work such as tooling, CI and audits. Open a PR into `working`, then merge `working` into `main`.
- `.github/pull_request_template.md` fills each PR description with the "done when" checklist. It lists only checks that exist today; add a line when a new tool arrives (ArchUnit, OpenAPI types, Playwright, axe).
- Commit messages follow `feat(auth): ...` or `chore(tests): ...` for non-feature work. Keep each commit to one change.
- Never commit secrets.
- CI reads `ABODEBASE_ADMIN_USERNAME`, `ABODEBASE_ADMIN_EMAIL` and `ABODEBASE_ADMIN_PASSWORD` from GitHub Actions repository secrets. They hold throwaway values for the CI test container, never the real admin's, and the username must not be a reserved name.
- **Pin what runs (threat A9).** GitHub Actions are referenced by commit with the version in a comment (`actions/checkout@<sha> # v7.0.1`), and the images in `api/Dockerfile` and `compose.yaml` by digest (`mysql:8.0@sha256:...`); Dependabot updates both. Never go back to a bare tag such as `@v7`. The CI MySQL service and the Testcontainers URL keep the `mysql:8.0` tag, since Dependabot cannot update them.
- Dependabot (`.github/dependabot.yml`) checks Maven, npm, GitHub Actions, the API's Docker images and `compose.yaml` weekly and opens PRs into `working`, at most 3 open at a time per ecosystem, with minor and patch updates grouped and all GitHub Actions updates in one PR. It skips major updates of `eslint` and `typescript` (blocked by `eslint-config-next` and `openapi-typescript`) and of `@types/node`, which is kept at the Node version CI uses, by hand, and it skips new major versions of `eclipse-temurin` (Java 21 is chosen) and new minor or major versions of `mysql` (8.0 matches TiDB). Its PRs read the same three variables from separate Dependabot secrets. Security-update PRs always target `main`: close them and make the same change on a branch from `working`.

**Formatting**
- `.editorconfig` sets indentation for every file: 4 spaces in Java, tabs in `pom.xml`, 2 spaces elsewhere, a final newline everywhere.
- `.gitattributes` stores text files with LF endings in git; `mvnw` and `*.sh` always use LF so they run on Linux, and `*.cmd` uses CRLF.
- Prettier (`web/.prettierrc.json`, with Tailwind class sorting) formats `web/`; `eslint-config-prettier` switches off ESLint's style rules. `.prettierignore` leaves out `schema.d.ts` (generated, and compared in CI) and the `AGENTS.md` and `CLAUDE.md` that Next.js rewrites.

**Website (`web/src`)**
- **Security headers are set in `web/next.config.ts` (ADR-0013),** for every path: a fixed content security policy (no nonces, so pages can still be built in advance), plus the other headers. `e2e/security-headers.spec.ts` checks that they are sent and that the policy blocks nothing on our own pages; when a page needs a new source, update the policy rather than the test. Adding an outside service means adding its address to the policy, or the browser blocks it: `img-src` allows `https://res.cloudinary.com` for lesson images.
- `app/` holds routing only: pages, layouts and the loading and error files. The public site sits in the `(public)` route group, which keeps its own layout without changing URLs; the admin area is the real `admin/` segment.
- `features/<feature>/` holds each feature's components and its API calls, matching the API's domains (`auth`, later content and study). A feature imports another only through what that feature exports, never its internals (the same rule as ADR-0011).
- `components/layout/` holds the page shell used across the site: header, top bar, dropdown menu and footer. It may use `components/ui/`, never `features/`.
- `components/ui/` holds the shared design pieces (milestone 2) and never imports from `features/`. Use `Button` for actions and `buttonClasses()` on a link that should look like a button. Main action buttons (`primary`, `flashcard`, `quiz`) are pills and `plain` ones have rounded corners, as do header and toolbar buttons (decided 2026-12-22); never put a button inside a link or a link inside a button. Use `TextField` for every text input: it links the label, hint and error for screen readers, so don't build inputs by hand. A read-only or disabled `TextField` turns linen with muted text, so a locked field looks locked. `SelectField` does the same for a choice from a list, and `TextAreaField` for several lines of text. `FoldBelowWide` is a box that is folded up below 1280 px and opens by itself from 1280 px (the browser's own `<details>`, so it still opens without JavaScript). `ConfirmDialog` asks before anything that takes content away from readers: it is the browser's own modal `<dialog>`, with Cancel first and focused. Use `PasswordField` for every password: its show password button keeps one name and reports its state with `aria-pressed`, and `globals.css` hides Edge's own reveal button so there is only one. **Forms show errors under their fields, never in a summary box** (decided 2026-12-22): `TextField` shows a field's errors, a failed submit moves focus to the first field with an error, and an error that belongs to no field (such as a failed login) is one short line above the submit button with `role="alert"`. `Card` is the rounded container, with a `tone` for each tint and `as` for `aside`, `section` or `article` when the box means something. `Tag` is a short label, never clickable, and never on a card of the same tint, where it disappears. `LoadingState`, `EmptyState` and `ErrorState` are the three states every screen needs: give the loading text a specific label, write empty messages warmly, never show a raw error message, and set their heading with `as` (`h1` when the state is the whole page). `lib/` holds code with no UI, such as `lib/api/`.
- **Layouts own the landmarks.** The `(public)` layout renders the header, whose first element is a "Skip to content" link that floats below it on focus, then the page's only `<main id="main">`, then the footer with the logo and tagline. The `admin` layout renders the logo-only `AdminHeader` and the `<main id="main">`, with no footer, and sets `robots` to `noindex, nofollow` for every `/admin` page. Both headers start with the shared `SkipLink`. Pages never add their own `<main>`; each page has exactly one `h1`.
- Create these folders when they are first needed, not ahead of time.
- **Colors, fonts, corner radii and shadows come only from the tokens in `src/app/globals.css`** (`bg-linen`, `text-ink`, `font-heading`, `rounded-xl`, `shadow-card` and so on). Tailwind's defaults for these are cleared there, so a class such as `bg-blue-500`, `rounded-3xl` or a bare `rounded` produces nothing; add a color to the table above and to `@theme` together, never in one component. The page width is `max-w-page` (1200 px), with `px-gutter` (at least 16 px, growing with the screen) as its side padding, so the header, content and footer edges line up. Artwork keeps its own colors: the logo (`Logo`, redrawn from `docs/design/abodebase-icon.svg`) uses the final Driftwood colors directly. The fonts load with `next/font` in the root layout. Container borders (`line`) are decorative at 1.3:1, so inputs use `ink-muted` for their border.
- **Breakpoints are the mockup sizes:** `md` 768 px, `xl` 1280 px and `2xl` 1440 px, set in `rem` in `globals.css`. Style for phones (320 px and up) with unprefixed classes, then add prefixes for larger screens. Tailwind's `sm` and `lg` are cleared and produce nothing.
- **Headings are sized once, in the base styles:** `h1`, `h2` and `h3` take the fluid `text-h1`, `text-h2` and `text-h3` tokens, so don't put size classes on a heading unless it should differ (as the error summary's smaller `h2`). Fluid sizes use `rem` plus `vw`, never `vw` alone, which zooming does not enlarge.
- **Zoom and orientation must keep working** (checked by hand on 2026-12-22: 200% and 400% zoom, a "Very large" browser font, and 568x320 and 1024x768 landscape; checked again on 2026-12-27 after the lesson pages). Never add `maximum-scale` or `user-scalable=no` to the viewport, never lock the orientation, and never give a fixed height to anything that holds text (`min-h-*` is fine). Repeat those checks when a layout changes.
- **Motion is opt-in.** Write every animation and transition with Tailwind's `motion-safe:` prefix. A backstop in `globals.css` cuts all motion to 0.01 ms under `prefers-reduced-motion: reduce`, so `animationend` and `transitionend` still fire; keep it. Never let movement alone carry meaning.
- **Every page has its own title.** The root layout's template adds " – AbodeBase" (an en dash, which screen readers pause on), so a page exports `metadata` with only its own part, such as `title: "Page not found"`; the home page uses the default. Client components such as `error.tsx` cannot export `metadata`, so they render React's `<title>` inside their JSX with the full text.
- **Focus is a 3 px palm outline on `:focus-visible`, set once in the base styles.** Never remove it without a visible replacement, and use `outline`, not `box-shadow` or `ring-*`, which Windows High Contrast mode hides. Inside `palm-deep` bands, add the `on-dark` class, which switches the ring to linen. When an input sits inside a box that looks like the field (such as the header search pill), the box carries the ring with `:focus-within` and the input drops its own, so the ring follows the rounded shape.
- **Every control is at least 44 px tall (`min-h-11`)**: buttons, inputs, and links that stand alone, such as those in a list or menu. Links inside a sentence are the only exception. `Button`, `buttonClasses()` and `TextField` already meet it.
- **Server Components by default.** Add `"use client"` only to the smallest component that needs state, event handlers, effects or browser APIs. Examples: a course page and the lesson reader are server; the quiz inside a lesson, the login form, the key word overlay and the lesson editor are client. Server Components read from the API with `serverApi()`, client components with `client.ts`.

**Scope and honesty**
- Keep changes to what was asked. Suggest extras instead of adding them.
- Don't report tests as passing unless you ran them.

## Open questions

None right now. Add any question here that must be answered before something is built.

## Rejected: do not reintroduce

- Flutter, a Kotlin client, NestJS, or Next.js route handlers as the backend
- PostgreSQL, Supabase or Firebase
- Microservices, or Redis, Elasticsearch, S3 or AWS before there is a real need
- "TechLearn" or "Abode" as the product name: it is AbodeBase
- Move up/down buttons as the only way to reorder blocks

## Decision records

Significant decisions are recorded in [docs/decisions/](docs/decisions/README.md). Follow accepted ADRs, and add one when making a decision that is costly to reverse. The full rules are in [.claude/rules/decisions.md](.claude/rules/decisions.md); read them if your tool does not load that folder automatically.

## Case study

[docs/case-study/case-study.md](docs/case-study/case-study.md) is the portfolio case study and follows the owner's template.

- After each milestone, update its feature chapter, status, test counts and known issues.
- Use only real research, feedback, quotes, results and lessons learned.

## Keeping this file useful

Update it in the same change that adds an endpoint, closes a gap, settles an open question or changes a rule. Record decisions and surprises, not things the code already makes obvious.
