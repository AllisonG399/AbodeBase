<p align="center">
  <img src="docs/design/abodebase-icon.svg" alt="AbodeBase logo: a house with code brackets and a leaf" width="130">
</p>

<h1 align="center">AbodeBase</h1>

<p align="center"><strong>Your home base for tech education</strong></p>

AbodeBase is a technology learning platform for college students and anyone learning tech. It is being built to show people where to start, what comes next and how to make it stick, with short lessons in a clear order and study tools that work for code.

> **Status: in development.** The account API is built, and lessons are the first content: the admin writes their sections, headings, text and code in a block editor, previews and publishes them, and anyone can find them on the Learn page and read them on their own page, with a lesson's key words in a vocabulary list beside it, its pictures, stored in Cloudinary, and short quizzes that answer at once. The home page says what AbodeBase is and shows the newest lessons. Courses come next. Security headers, logging, error monitoring and uptime checks are in place, and a trial copy runs on free hosting.

## Why

Learning technology often means using one site for explanations, another for structure and a third for practice. AbodeBase aims to solve three problems:

| Problem | Approach |
|---|---|
| Pages are crowded and hard to follow | Short lessons built from clear sections |
| It is unclear what to learn first | Ordered courses, then learning paths |
| Study tools don't suit code | Quizzes and flashcards tied to the lessons |

## Features

**Built: API**

- Register, then log in with a username or email (registration can be switched off, and is off on the public site)
- Session-based login, BCrypt password hashing and CSRF protection
- Rate limits on login and registration attempts
- Account deletion, either immediate or with a 30-day grace period to change your mind, then removed by a nightly job
- Admin endpoints to view, disable and re-enable users; disabling a user also ends their active sessions
- Lessons: the admin creates, edits, publishes, unpublishes, archives and restores them, with an area and up to five languages and tools from one shared list; anyone can list published lessons by area and language and read one
- Lesson content: sections of heading, text, code, key word, image and quiz blocks, each block type in its own table and chosen in the API's JSON by a `type` field; reordering within and between sections in one request; publishing builds one read-only copy, so edits stay hidden from readers until they are published
- Lesson quizzes: 1 to 5 multiple-choice questions, each with 2 to 4 answers, one correct, and an explanation; every question and answer keeps its ID across edits
- Lesson images: uploaded through the API to Cloudinary, checked by their first bytes (PNG, JPEG or WebP, at most 4 MB), stored without photo details such as location, and deleted once no draft or published lesson uses them

**Built: website**

- A design system: colors, fonts, corner radii, shadows and focus rings as shared tokens
- Shared components: buttons, text fields, containers, tags, and loading, empty and error states
- The page shell: header with the logo, skip link, footer, home page, and friendly error and not-found pages
- Mobile first and accessible: fluid type, 44 px touch targets, visible focus, reduced motion, and automated accessibility checks at four screen sizes
- The admin log in page at `/admin/login`, and an admin area that only the admin can open, with logging out
- The admin's lesson library (status filter, title search) and lesson form, with a "Ready to publish?" checklist
- A block editor in the lesson form: changes save as they are made, blocks move by dragging (mouse or touch) or with arrow buttons, a live outline sits beside it, and a preview shows the saved draft as readers will see it
- The Learn page at `/lessons`, with area, language and sort choices, and a page for each published lesson with its sections, an outline and code examples with a copy button, a vocabulary list whose words open their definitions, pictures sized for each screen, and quizzes that say at once whether an answer is right and why; lesson text is a small Markdown subset drawn safely, never as raw HTML
- A home page that says what AbodeBase is, with the newest lessons (and what each holds) and the subjects to browse, loading even while the free API wakes
- The site's main links in the header, behind a Menu button on smaller screens

**Built: security and monitoring**

- A [threat model](docs/security/threat-model.md) listing what needs protecting, the likely attacks and the defence for each
- Security headers on every response, including a content security policy, and an API that refuses any path not listed as allowed
- A request ID on every log line, and logs of security events that never hold passwords, tokens or full emails
- Error reports from the API and the website (Sentry), uptime checks every five minutes and cookie-free visitor counts, none of them sending personal details
- A firewall rule against password guessing on the website, and GitHub Actions and Docker images pinned to exact versions

**Planned for the first release**

- Courses and modules that anyone can read without an account
- Articles about technology news

**Later:** flashcards, including highlighting lesson text to make one, learner accounts with saved progress, search and learning paths. See the [roadmap](docs/planning/roadmap.md).

## Tech stack

| Part | Technology |
|---|---|
| API | Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Flyway, Maven |
| Database | MySQL 8.0 in Docker locally; TiDB Cloud (MySQL compatible) when hosted |
| Website | Next.js 16, React 19, TypeScript, Tailwind CSS 4 |
| Tests | JUnit, Mockito, Spring Boot Test, MockMvc, Testcontainers, ArchUnit, JaCoCo; Playwright and axe for the website |
| Contract and CI | springdoc OpenAPI with generated TypeScript types; GitHub Actions on every pull request |
| Hosting (trial) | Vercel (website), Render (API), TiDB Cloud (database) |

The API is a modular monolith organized by domain. The browser reaches it over REST through the website, which passes `/api` requests on, and all business rules and permissions are enforced in the API.

```text
AbodeBase/
├── api/     Spring Boot API
├── web/     Next.js website
└── docs/    roadmap, decisions, designs and case study
```

## Getting started

You need Java 21, Node.js 24 and Docker Desktop. The commands below are for Windows PowerShell. On macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`, and `export NAME=value` to set variables.

### 1. Set the environment variables

The API does not read `.env` files, and Docker Compose reads the same database variables, so set them in your terminal (or as user variables):

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "abodebase"
$env:DB_USERNAME = "abodebase"          # not root, which the MySQL image refuses
$env:DB_PASSWORD = "choose-a-password"
$env:DB_SSL_MODE = "PREFERRED"          # the local database has a self-signed certificate

# Used once, to create the admin account when there are no users
$env:ABODEBASE_ADMIN_USERNAME = "youradminname"
$env:ABODEBASE_ADMIN_EMAIL = "you@example.com"
$env:ABODEBASE_ADMIN_PASSWORD = "choose-a-strong-password"
```

The admin username must be 3-30 letters and digits, and cannot be a reserved name such as `admin`. To sign up test accounts by hand, also set `ABODEBASE_REGISTRATION_ENABLED` to `true`. Leave `SENTRY_DSN` and `NEXT_PUBLIC_SENTRY_DSN` unset on your own machine, so nothing is sent to Sentry; they are set only on the hosts. To upload lesson images locally, set `CLOUDINARY_URL` (from your Cloudinary dashboard, and never shared with the website); your uploads go to the `abodebase/local` folder unless `CLOUDINARY_FOLDER` says otherwise. Without it, everything else still works and uploads are refused.

### 2. Start the database

From the repository root:

```powershell
docker compose up -d
```

This starts MySQL 8.0 on port 3306. `docker compose down` stops it and keeps the data; `docker compose down -v` deletes the data too. Flyway creates the tables when the API starts.

### 3. Run the API

```powershell
cd api
.\mvnw.cmd spring-boot:run
```

Check that it is running at <http://localhost:8080/actuator/health>. If your browser refuses the login cookie over `http://localhost`, set `ABODEBASE_COOKIE_SECURE` to `false` locally.

### 4. Run the website

In a second terminal:

```powershell
cd web
npm install
npm run dev
```

Open <http://localhost:3000>. The website passes `/api` requests to the API. With both running, sign in as the admin at <http://localhost:3000/admin/login>.

## Tests

Docker Desktop must be running. The API's integration tests start a fresh MySQL 8.0 container with Testcontainers and throw it away afterwards, so they never touch your development database.

```powershell
cd api
.\mvnw.cmd verify          # tests, then the coverage minimum
```

The admin variables above must be set, because the tests log in as the admin.

For the website, from `web/`:

```powershell
npm run format:check
npm run lint
npm run build
npx playwright install chromium   # once
npm run test:e2e                  # browser and accessibility tests at four screen sizes
```

The admin sign-in and lesson tests need the API running (steps 2 and 3 above) and skip themselves when it is not. Lessons cannot be deleted yet, so each run of the lesson test leaves archived lessons titled "E2E lesson" in your development database.

GitHub Actions runs all of these on every pull request.

## Documentation

- [Case study](docs/case-study/case-study.md): the problem, design, architecture and [known issues](docs/case-study/case-study.md#63-known-bugs--issues)
- [Roadmap](docs/planning/roadmap.md): what is being built, and in what order
- [Decision records](docs/decisions/README.md): the main technical choices and their trade-offs
- Design mockups: [public site](docs/design/style-options.html) (home, Learn, course, lesson, quiz, articles, search, log in and account), [block editor](docs/design/block-editor.html), and the admin [lesson](docs/design/admin-lessons.html) and [course](docs/design/admin-courses.html) screens. Download them and open them in a browser.

## Author

Designed and developed by Allison Golden ([@AllisonG399](https://github.com/AllisonG399)).

## License

Released under the [MIT License](LICENSE).
