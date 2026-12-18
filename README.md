<p align="center">
  <img src="docs/design/abodebase-icon.svg" alt="AbodeBase logo: a house with code brackets and a leaf" width="130">
</p>

<h1 align="center">AbodeBase</h1>

<p align="center"><strong>Your home base for tech education</strong></p>

AbodeBase is a technology learning platform for college students and anyone learning tech. It is being built to show people where to start, what comes next and how to make it stick, with short lessons in a clear order and study tools that work for code.

> **Status: in development.** The account API is built. The website is still the starter template, and there are no courses or live site yet.

## Why

Learning technology often means using one site for explanations, another for structure and a third for practice. AbodeBase aims to solve three problems:

| Problem | Approach |
|---|---|
| Pages are crowded and hard to follow | Short lessons built from clear sections |
| It is unclear what to learn first | Ordered courses, then learning paths |
| Study tools don't suit code | Quizzes and flashcards tied to the lessons |

## Features

**Built (API only)**

- Register, then log in with a username or email
- Session-based login, BCrypt password hashing and CSRF protection
- Rate limits on login and registration attempts
- Account deletion, either immediate or with a 30-day grace period to change your mind (removal after 30 days is not automatic yet)
- Admin endpoints to view, disable and re-enable users; disabling a user also ends their active sessions

**Planned for the first release**

- Courses, modules and lessons that anyone can read without an account
- A drag-and-drop block editor for writing lessons and articles, with drafts and publishing
- Vocabulary lists, images and short quizzes inside lessons
- Articles about technology news

**Later:** flashcards, including highlighting lesson text to make one, learner accounts with saved progress, search and learning paths. See the [roadmap](docs/planning/roadmap.md).

## Tech stack

| Part | Technology |
|---|---|
| API | Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Flyway, Maven |
| Database | MySQL |
| Website | Next.js 16, React 19, TypeScript, Tailwind CSS 4 |
| Tests | JUnit, Mockito, Spring Boot Test, MockMvc |

The API is a modular monolith organized by domain. The website will call it over REST, and all business rules and permissions are enforced in the API.

```text
AbodeBase/
├── api/     Spring Boot API
├── web/     Next.js website
└── docs/    roadmap, decisions, designs and case study
```

## Getting started

You need Java 21, Node.js 20.9 or later, and a running MySQL server. The commands below are for Windows PowerShell. On macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`, and `export NAME=value` to set variables.

### 1. Create a database

```sql
CREATE DATABASE abodebase;
```

Flyway creates the tables when the API starts.

### 2. Run the API

Set these environment variables in the same terminal. The API does not read `.env` files.

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "abodebase"
$env:DB_USERNAME = "your-mysql-user"
$env:DB_PASSWORD = "your-mysql-password"

# Used once, to create the admin account when there are no users
$env:ABODEBASE_ADMIN_USERNAME = "youradminname"
$env:ABODEBASE_ADMIN_EMAIL = "you@example.com"
$env:ABODEBASE_ADMIN_PASSWORD = "choose-a-strong-password"
```

The admin username must be 3-30 letters and digits, and cannot be a reserved name such as `admin`.

```powershell
cd api
.\mvnw.cmd spring-boot:run
```

Check that it is running at <http://localhost:8080/actuator/health>.

### 3. Run the website

In a second terminal:

```powershell
cd web
npm install
npm run dev
```

Open <http://localhost:3000>. It still shows the starter page, but it already passes `/api` requests to the API. With both running, try <http://localhost:3000/api/auth/csrf>.

## Tests

> **Use a database you can afford to lose.** The integration tests run against the database in your environment variables. They leave test users behind and permanently delete accounts whose grace period has ended.

With the same environment variables set:

```powershell
cd api
.\mvnw.cmd test
```

To check the website code, run `npm run lint` from `web/`.

## Documentation

- [Case study](docs/case-study/case-study.md): the problem, design, architecture and [known issues](docs/case-study/case-study.md#63-known-bugs--issues)
- [Roadmap](docs/planning/roadmap.md): what is being built, and in what order
- [Decision records](docs/decisions/README.md): the main technical choices and their trade-offs
- Design mockups: [public site](docs/design/style-options.html) and [block editor](docs/design/block-editor.html). Download them and open them in a browser.

## Author

Designed and developed by Allison Golden ([@AllisonG399](https://github.com/AllisonG399)).

## License

Released under the [MIT License](LICENSE).
