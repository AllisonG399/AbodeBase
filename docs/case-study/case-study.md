# AbodeBase

**Your home base for tech education**

- **Author:** Allison Golden
- **Project status:** In development; account API built, website not started
- **Technologies:** Java, Spring Boot, MySQL, Next.js, React, TypeScript, Tailwind CSS
- **Links:** [Repository](https://github.com/AllisonG399/AbodeBase); live site to come
- **Date / version:** Planning draft, 2026-12-15

> **How this draft works.** Chapters are filled in as the project is built.
> **TODO** marks something only Allison can supply. **Later** marks a section that waits for the build. Remove this note and every marker before publishing.
> Feature chapters are numbered 5A, 5B and so on, so Chapters 6-10 keep the numbers used in the template.

## Pre-planning checklist

- [x] Project name, type and hook (1)
- [x] Problem statement and identified challenges (1.2, 2.1)
- [x] Target users and personas (1.2)
- [x] Existing solutions reviewed (2.1)
- [ ] Goals with success measures (2.2): targets need approval
- [x] Constraints and assumptions (2.2)
- [x] User stories and MVP feature list (2.3)
- [x] Feature areas named, with a chapter started for each (2.4, 5)
- [x] Tech stack chosen with reasons (1.4)
- [ ] Design principles, colors, type and wireframes (3): every public screen and the block editor designed; the admin course list missing
- [x] Architecture diagram and draft schema (4.1, 4.4)
- [x] Testing strategy outlined (6.1)
- [ ] Phases, deliverables and dates (9.5): dates missing
- [x] Risks with mitigations (9.8)
- [x] Decision log started (7)

## Table of contents

1. [Project Overview](#1-project-overview)
2. [Problem & Solution](#2-problem--solution)
3. [Design System](#3-design-system)
4. [Application Architecture](#4-application-architecture)
5. Features: [5A Accounts & Access](#5a-accounts--access), [5B Courses & Lessons](#5b-courses--lessons), [5C Block Editor](#5c-block-editor), [5D Articles](#5d-articles)
6. [Testing & Quality Assurance](#6-testing--quality-assurance)
7. [Technical Decisions & Challenges](#7-technical-decisions--challenges)
8. [Results & Impact](#8-results--impact)
9. [Current Stage & Future Development](#9-current-stage--future-development)
10. [Conclusion](#10-conclusion)

---

## 1. Project Overview

- **Project name:** AbodeBase, from "abode" and "database"
- **Type:** Web-based technology learning platform with a content management system
- **Hook:** AbodeBase is more than a collection of tutorials. It is a home base that shows people learning tech where to start, what comes next and how to make it stick.

### 1.1. Project Summary

AbodeBase is for college students and anyone learning technology. It organizes lessons into courses with a clear order, so learners don't have to piece together a route from articles, videos and separate study apps.

The first release will offer structured courses, readable lessons and articles about technology news. Everything will be written in a custom block editor on the site itself, so publishing never requires a code change. Lessons will include key words, images and short quizzes. Flashcards, learning paths and progress tracking follow. The project is built one complete feature at a time, from database to screen.

As a program, AbodeBase combines a Java REST API, a relational database, session-based security, automated testing and a React frontend. It is also a working learning diary: the author adds lessons while learning each subject.

### 1.2. Purpose & Intended Users

#### Purpose

AbodeBase simplifies learning technology for people who don't know where to start or what to learn next.

Learners often combine one site for explanations, another for structure and a third for practice. Nothing connects them, so gaps are easy to miss.

**Primary objectives**

- **Show the route:** Present courses and lessons in a recommended order.
- **Make reading easier:** Break topics into short, consistent lessons.
- **Support remembering:** Connect flashcards and quizzes to the lesson they come from.
- **Stay open:** Let anyone read without creating an account.
- **Make publishing simple:** Let the author build lessons and articles in the browser.

These objectives decide what is built first. Reading and publishing come before learner accounts, because progress tracking has no value until there is something to learn.

**Why I built it**

I am one of AbodeBase's learners too. I publish lessons as I learn each topic, so the site is my own study tool as much as anyone else's. Teaching is the hardest test of understanding: if I can't explain a topic clearly in a lesson, I don't know it well enough yet. Each published lesson also shows employers what I know in more depth than a line on a résumé, and the code behind the site shows how I build.

#### Intended Users

The primary users are beginners and students learning software development and related technology.

- College students in computing courses
- Self-taught beginners choosing a first subject
- Career changers
- Developers filling a specific gap
- Learners preparing for certifications (later)

AbodeBase is designed for independent study. It is not a replacement for a school's learning management system and does not offer live classes or in-browser coding.

**User personas** (illustrative, not based on interviews)

- **Maya, first-year student.** Her class moves quickly and assumes knowledge she doesn't have. She wants to fill gaps before the next topic. *Biggest frustration:* explanations that rely on terms nobody has defined.
- **Daniel, career changer.** He studies in the evenings and has started several tutorials. He wants a dependable route to a first developer job. *Biggest frustration:* not knowing whether he is learning things in the right order.

#### Problem Identification

The problem came from personal experience. While learning software development, the author often wished they had known one topic before starting another.

Three challenges stood out: pages packed with content that beginners struggle to follow, no clear order for learning subjects, and study tools that work for vocabulary but not for code.

**Core problem:** People learning technology need a practical way to know what to learn, and in what order, without piecing it together from disconnected sites.

| Identified challenge | Intended application response |
|---|---|
| Content-heavy pages are hard to follow | Short lessons built from clear sections |
| It is unclear where to begin | Ordered courses with difficulty and prerequisites, then learning paths |
| Study tools don't suit code | Flashcards and quizzes tied to lessons with code examples |

These challenges set the feature priorities. AbodeBase is meant to support learning; it cannot guarantee a result.

### 1.3. My Role & Responsibilities

I am the sole designer and developer, responsible for turning the problem into a plan, a design and working software.

- **Planning:** Scope, roadmap and recorded decisions
- **Database:** Schema design and versioned migrations
- **Backend:** REST API, business rules and validation
- **Security:** Authentication, authorization, sessions and rate limiting
- **Testing:** Unit and integration tests
- **Frontend:** Interface design and React development (upcoming)
- **Content:** Writing the courses and articles (upcoming)

**Team & collaborators:** Solo project.

**Later:** What the project taught you about connecting the parts of a full system.

### 1.4. Technology Stack

AbodeBase is a full-stack web application: a Java API, a MySQL database and a React website.

| Technology | Purpose |
|---|---|
| Java 21 | Backend language |
| Spring Boot 4 | API framework |
| Spring Security | Login, sessions, roles and CSRF protection |
| Spring Data JPA / Hibernate | Reading and writing data |
| MySQL | Relational storage |
| Flyway | Versioned database changes |
| TypeScript, React 19, Next.js 16 | Website |
| Tailwind CSS 4 | Styling |
| JUnit, Mockito, MockMvc, Testcontainers | API tests |
| Playwright, axe | Browser and accessibility tests |
| Maven, Git, GitHub, VS Code | Build, version control and editing |

**Why Java and Spring Boot?** They offer experience with object-oriented design, dependency injection and a widely used professional backend, and build on existing Java knowledge. **Why MySQL?** The content is strongly related, and MySQL was already familiar.

#### Architecture and Development Practices

All data lives in one MySQL database, which only the API can reach. The API is a modular monolith: one application, organized into separate areas such as accounts and content. That is simpler to build and run than several services, and the areas could be separated later if needed.

Work happens on feature branches. Schema changes are versioned, automated tests accompany features, and significant choices are recorded as architecture decision records. Chapters 4, 6 and 7 go deeper.

#### Planned Technologies and Infrastructure

Docker (for the local and test databases), GitHub Actions, OpenAPI and Playwright are in use. React Native is planned. The trial runs on free hosting with Vercel, Render and TiDB Cloud; images will go on Cloudinary. Caching and dedicated search will be added only if real use calls for them.

### 1.5. Current Project Status

AbodeBase is in development. The account API is largely built, and lessons are the first content, complete from database to screen: I write a lesson's sections, headings, text and code in a block editor, preview it, and publish it, and anyone can find it on the Learn page and read it on its own page. Edits to a published lesson stay hidden from readers until I publish them. A security baseline is in place: security headers, logging, error monitoring and uptime checks. A trial copy runs on the free hosts: the website on Vercel, the API on Render and the database on TiDB Cloud. There are no outside stakeholders yet.

**Current capabilities (API)**

- Register, log in and log out with a username or email
- Limit repeated login and registration attempts
- Switch registration off, so the public site stays closed to sign-ups
- Request account deletion, cancel it, or delete immediately
- List, view, disable and re-enable users as the admin
- End a user's active sessions when they are disabled
- Create, edit, publish, unpublish, archive and restore lessons as the admin, with a status filter, a title search and a count for each status
- Give each lesson an area and up to five languages and tools from one shared list
- Let anyone read published lessons, filtered by area and by language or tool, newest first or A to Z
- Add, rename, reorder and delete a lesson's sections, and add, edit, delete and move its heading, text and code blocks, within a section or into another
- Publish a lesson's draft as one read-only copy, checked first, so readers never see an unfinished edit

**Current capabilities (website)**

- A home page that says what AbodeBase is and shows the newest lessons, each with what it holds (sections, key words, quizzes), and the subjects to browse; a header, footer and skip link, with friendly error and not-found pages
- Shared components for buttons, fields, containers, tags, and loading, empty and error states
- Layouts checked automatically for accessibility at phone, tablet, laptop and desktop sizes
- The admin log in page, a protected admin area that only the admin can open, and logging out
- The admin's lesson library and lesson form, with a "Ready to publish?" checklist and a confirmation before anything is taken off the site
- The Learn page, listing every published lesson as a card, and a page for each lesson at `/lessons/{slug}` with its sections, an outline to jump around, and code examples with a copy button
- A block editor in the lesson form: every change saves as it is made, blocks move by dragging (by mouse or touch) or with arrow buttons, and a live outline and a "Ready to publish?" list sit beside it
- A preview of the saved draft, drawn exactly as readers will see it
- The site's main links in the header, folded into a Menu button on smaller screens

**Current capabilities (security and monitoring)**

- Security headers on every response, including a content security policy, and an API that refuses any path not listed as allowed
- A request ID that follows each request from the website to the API's logs
- Logs of failed logins, limit hits and admin actions, with emails masked and no passwords or tokens
- Error reports from both halves, uptime checks that email me when the site is down, and cookie-free visitor counts
- A firewall limit on login attempts, and every outside build tool and server image pinned to an exact version

#### Current Scope and Limitations

The first release covers the admin login, courses, modules, lessons, the block editor, articles and lesson quizzes. Lessons and the editor exist, with heading, text, code, key word, image and quiz blocks. Courses, articles and the learning features don't exist yet. Chapter 6.3 lists the main known issues.

#### Development Direction

With the learning blocks and the home page finished, the next stage is courses and modules (milestone 7), then articles. The long-term aim is a platform that guides learners along complete paths and remembers their progress. The remaining chapters cover the design, architecture, features and decisions behind it.

---

## 2. Problem & Solution

### 2.1. The Problem

Learning technology means managing explanations, practice, revision and a sense of direction. Without one place for them, learners spend effort organizing their study instead of studying.

#### Common Pain Points

| Challenge | Impact on learners |
|---|---|
| No clear starting point | Time lost choosing, or giving up early |
| Missing prerequisites | Lessons feel harder than they should |
| Dense pages | Key ideas are lost |
| Separate study tools | Flashcards must be rebuilt by hand |

#### Existing Workflows

Learners combine several methods today:

- **Reference sites:** Looking up one topic at a time
- **Course platforms:** Following a set curriculum
- **Flashcard apps:** Memorizing terms
- **Personal notes:** Collecting links and snippets

Each works alone. As topics build on each other, the learner is left to connect them.

**Core problem: learners can find plenty of information, but not a clear way through it.**

#### Research & Competitive Analysis

This comparison comes from the author's own experience as a learner. No interviews or surveys have been done yet.

| Existing solution | What it does well | Gap AbodeBase fills |
|---|---|---|
| GeeksforGeeks | Broad, detailed explanations | Pages feel crowded and are hard to scan or navigate. AbodeBase uses short sections, summaries and clear navigation |
| Codecademy | Structured, hands-on learning | Much of it is paid, and it is less useful as a quick reference or for topics such as accessibility. AbodeBase is free to read and covers more than writing code |
| Quizlet | Flashcards and quizzes | Useful features are paid, and typing cards takes time. AbodeBase turns highlighted lesson text into a flashcard |
| Duolingo | Motivation and progress | The same encouragement for technology subjects |

**TODO (optional):** Check current prices before publishing. Asking a few classmates "what was hardest about starting?" would strengthen this section.

### 2.2. Project Goals

AbodeBase was designed around four primary goals.

| Goal | Intended outcome | Proposed success measure |
|---|---|---|
| Give learners a clear route | A beginner knows what to study next | 4 of 5 testers find the right first lesson unaided |
| Keep lessons readable | Ideas are understood without extra searching | Testers can explain the lesson's main idea |
| Make publishing easy | Content grows without code changes | A lesson is published entirely from the site |
| Show sound engineering | The system is secure, tested and explainable | All tests pass, and no high-risk issues are open at launch |

**TODO:** Are these the results you would be proud to show an employer?

#### Design Priorities

- **Clarity:** One main idea per lesson
- **Accessibility:** Usable by keyboard and screen reader, with readable contrast
- **Consistency:** The same blocks look the same everywhere
- **Security:** Rules are enforced by the API, not just hidden in the interface
- **Extensibility:** New block types and learning paths fit without rework

These describe intended benefits. Measured results belong in Chapter 8.

#### Constraints & Assumptions

- **Constraints:** One developer, learning parts of the stack while building; no fixed deadline, but an early release is a priority. There is no hosting budget, so every service must have a free plan.
- **Assumptions:** Learners have internet access, many will visit on a phone, and one person writes all content.

### 2.3. The Solution

AbodeBase brings structured courses, readable lessons and technology articles together on a Next.js website backed by a Spring Boot API and MySQL.

#### Problem-to-Solution Mapping

| Problem | Project approach |
|---|---|
| No starting point | Difficulty, prerequisites and ordered courses; learning paths next |
| Dense pages | Lessons divided into sections and blocks |
| The same topic needed in several courses | One lesson can be shared between courses |
| Disconnected revision | Flashcards and quizzes placed inside lessons |
| Typing flashcards is slow | Highlight lesson text to create a card |

#### How It Fits Into the User's Workflow

**Discover → Read → Practice → Review → Continue**

1. **Discover:** Choose a subject and a course.
2. **Read:** Work through a lesson without signing in.
3. **Practice:** Answer a short quiz.
4. **Review:** Return to key terms with flashcards (after launch).
5. **Continue:** Move to the next lesson, and later save progress with an account.

Each step leads to the next, which is the direction learners are missing today.

#### User Stories / Requirements

- As a **visitor**, I want to read courses without an account so that I can start immediately.
- As a **visitor**, I want to see what to learn first so that I don't get stuck on missing knowledge.
- As a **visitor**, I want to look up a word without leaving the lesson so that new terms don't stop me.
- As a **visitor**, I want to answer a short quiz so that I can check what I understood.
- As a **visitor**, I want to read articles so that I can follow what is new in technology.
- As the **admin**, I want to build lessons from blocks so that I can publish without changing code.
- As the **admin**, I want to reuse a lesson in several courses so that I only maintain one copy.
- As the **admin**, I want to save drafts so that unfinished work stays private.
- As a **learner**, I want to save my progress so that I can continue where I stopped. *(Later)*
- As a **learner**, I want to highlight lesson text to make a flashcard so that I don't have to type it out. *(Later)*
- As a **learner**, I want to write my own flashcards so that I can study what I find difficult. *(Later)*

| Feature | Priority | Release |
|---|---|---|
| Secure admin login | Must | MVP |
| Public courses, modules and lessons | Must | MVP |
| Block editor with drag and drop | Must | MVP |
| Drafts and publishing | Must | MVP |
| Articles | Must | MVP |
| Key words, images and lesson quizzes | Must | MVP |
| Flashcards, including highlight to flashcard | Should | Later, first after launch |
| Search | Should | Later |
| Learning paths | Should | Later |
| Learner accounts and progress | Should | Later |
| Module, course and path tests, PDFs, certifications | Could | Later |
| Streaks, friends, mobile app | Could | Later |

### 2.4. Key Features at a Glance

| Feature area | What it does | Chapter |
|---|---|---|
| Accounts & Access | Signs people in and controls what they can do | 5A |
| Courses & Lessons | Organizes content and shows it in order | 5B |
| Block Editor | Builds lessons and articles from reusable pieces | 5C |
| Articles | Publishes technology news and commentary | 5D |

---

## 3. Design System

### 3.1. Brand Identity & Design Principles

#### Brand Identity

AbodeBase should feel **unique, cozy and clean**: a comfortable study space that is still quick to use. Navigation should be obvious. The setting is a warm, sunlit room with plants. It should not use neon colors, look like a generic template or present a wall of text.

The [logo](../design/abodebase-icon.svg) combines a house, code brackets and a leaf growing from a circuit: a home, technology and growth.

#### Design Principles

| Principle | Application |
|---|---|
| Clarity | Each page has one obvious next step |
| Consistency | Blocks, buttons and messages behave the same everywhere |
| Practicality | Features serve reading or studying, not decoration |
| Readability | Comfortable line length, spacing and text size |
| Efficiency | Few steps from the home page to a lesson |
| Maintainability | Shared components and named design values |

Every new screen is checked against this list.

### 3.2. Color Palette

The palette comes from a sunlit room: linen, sand, palm green, terracotta and sea glass. Window light and plant shadows give the site its character without literal pictures of a place. Colors also separate activities: palm for reading, terracotta for flashcards and sea glass for quizzes. All artwork is drawn for the site. Every color is a named token, and Tailwind's built-in colors are switched off, so nothing outside the palette can appear by accident.

| Color role | Purpose | Hex |
|---|---|---|
| Primary | Main buttons and links | `#4A5A3C` |
| Secondary | Flashcards | `#97523A` |
| Interactive | Quizzes | `#3C5F58` |
| Background | Page and hero wall | `#F8F3EA`, `#E6D3B7` |
| Card / surface | Containers: light, sand, palm and sea glass | `#FFFDF9`, `#F1E4D0`, `#E4E8D8`, `#DDE8E1` |
| Text | Main and secondary | `#2F261D`, `#685A4B` |
| Error | Error text and field borders, always with a "!" and words | `#97523A` |
| Success / warning | Feedback, always paired with text or an icon | **Later** |

See the [design mockup](../design/style-options.html).

### 3.3. Typography

Marcellus gives headings a calm, distinctive character. Mulish is a plain, open font for long reading, and JetBrains Mono is used for code. Headings are sized once for the whole site and grow smoothly with the screen: page titles from 32 to 46 pixels, section titles from 24 to 27, and smaller headings at 20. The sizes mix fixed and screen-based units, so zooming the browser still enlarges them.

### 3.4. Spacing & Layout

A top bar holds the main destinations and a search box, and a side column changes with the section. Below 1,280 pixels the top bar's links fold into a dropdown menu, and on phones the search box becomes an icon; Log in always stays visible. Content is at most 1,200 pixels wide, with side padding of at least 16 pixels that grows with the screen, so the header, page and footer edges line up. Reading pages limit line length. Content is grouped in soft, rounded containers so pages are easy to scan.

### 3.5. Shapes, Borders & Elevation

Containers have rounded corners (16 pixels), a thin border and very light shadows; overlays get a deeper one. Main buttons are pills, while plain, header and toolbar buttons keep slightly rounded corners. Keyboard focus is always a 3-pixel palm outline. In the editor, the block being used gets a dark green edge, a dragged block fades, and a thick line shows where it will land.

### 3.6. Reusable Components

| Component | Purpose | Where used |
|---|---|---|
| Page shell (built) | Header with logo and skip link, footer | Every public page |
| Button (built) | Actions; also styles links that look like buttons | Every page |
| Text field (built) | Label, hint and errors linked for screen readers | Every form |
| Password field (built) | A text field with a show password button that reports whether it is on | Log in, and account settings later |
| Card and tag (built) | Containers in four tints; short labels | Every page |
| Loading, empty and error states (built) | The three states every screen needs | Every screen |
| Course card | Summarizes a course | Course list |
| Select field and text area (built) | A choice from a list, and several lines of text, linked the same way as the text field | Lesson form, block editor, Learn page |
| Confirm dialog (built) | Asks before anything that takes content away, with Cancel first | Unpublish, Archive, deleting sections and blocks |
| Fold below wide (built) | A box that folds up below 1,280 pixels and opens by itself beside the content above that | "On this page" and "Vocabulary" on lesson pages |
| Content blocks (built) | Display headings, text, code, images and quizzes, one component a block type | Lesson pages and the admin preview |
| Vocabulary list (built) | Opens a word's definition in an overlay | Lessons |
| Quiz (built) | Asks a question, says at once whether the answer is right, and explains it | Lessons |
| Block editor (built) | Adds, edits and reorders blocks, and uploads images | Admin |
| Live outline (built) | Shows the page's headings and jumps to them | Admin |

#### How the components fit together

Each page is wrapped by a layout that owns the header, the main area and the footer, so a page only holds its own content. The admin pages sit inside a second layout that checks the visitor is the admin before anything is drawn. The lesson page and the admin's preview draw the same `LessonArticle`, so the preview always matches what readers will see.

```mermaid
flowchart TB
    Root["Root layout: fonts and page titles"]
    Root --> PublicLayout["(public) layout<br/>SiteHeader with SiteNav · SiteFooter · SiteAnalytics"]
    Root --> AdminLayout["admin layout<br/>AdminHeader · AdminNav · LogoutButton"]

    PublicLayout --> HomePage["Home"]
    PublicLayout --> LearnPage["Learn"]
    PublicLayout --> LessonPage["Lesson"]
    AdminLayout --> LoginPage["Log in"]
    AdminLayout --> Protected["admin/(protected) layout<br/>requireAdmin()"]
    Protected --> AdminHomePage["Admin home"]
    Protected --> LibraryPage["Lesson library"]
    Protected --> FormPage["New and Edit lesson"]
    Protected --> PreviewPage["Preview"]

    LearnPage --> LearnPieces["AreaFilter · LearnOptions · LessonCard"]
    LoginPage --> LoginForm["LoginForm"]
    LibraryPage --> LibraryPieces["StatusFilter · LessonSearch · LessonTable"]
    FormPage --> LessonForm["LessonForm<br/>details, TopicPicker, Status"]
    LessonForm --> ContentEditor["ContentEditor<br/>sections and blocks, ImageField"]
    LessonForm --> EditorOutline["Editor outline"]

    LessonPage --> LessonArticle["LessonArticle"]
    PreviewPage --> LessonArticle
    LessonArticle --> ReaderSide["On this page · Vocabulary list"]
    LessonArticle --> LessonBody["LessonBody: one component a block type<br/>heading · MarkdownText · code with CopyCodeButton · LessonImage"]
```

The feature components are built from the shared design pieces, so every field, dialog and label looks and behaves the same everywhere. Buttons and cards are used by nearly every component, so they are left out of this diagram.

```mermaid
flowchart LR
    subgraph Features["Feature components"]
        LoginForm["LoginForm"]
        LearnPieces["Learn filters and cards"]
        LibraryPieces["Library filters and table"]
        LessonForm["LessonForm"]
        ContentEditor["ContentEditor"]
        LessonArticle["LessonArticle"]
        ReaderSide["On this page · Vocabulary list"]
    end

    subgraph Shared["Shared design pieces: components/ui/"]
        Fields["TextField · PasswordField<br/>SelectField · TextAreaField"]
        ConfirmDialog["ConfirmDialog"]
        Fold["FoldBelowWide"]
        Tag["Tag"]
    end

    LoginForm --> Fields
    LearnPieces --> Fields
    LibraryPieces --> Fields
    LessonForm --> Fields
    ContentEditor --> Fields
    LessonForm --> ConfirmDialog
    ContentEditor --> ConfirmDialog
    ReaderSide --> Fold
    LearnPieces --> Tag
    LibraryPieces --> Tag
    LessonArticle --> Tag
```

### 3.7. Icons & Visual Indicators

**Later:** choose one icon set and record the icons used.

### 3.8. Screen Sizes & Responsive Layout Behavior

Design starts with the smallest screen: 320 x 568, 768 x 1024, 1280 x 720 and 1440 x 900 pixels, and the layout changes at exactly those widths (768, 1,280 and 1,440). Below 1,280 pixels the top bar's links fold into a dropdown menu, and on the narrowest phones the header shows only the house. Side columns move below the content on phones, and code blocks scroll without moving the page. The pages were checked by hand at 200% and 400% zoom, with a very large browser font, and in landscape. **Later:** supported browsers.

### 3.9. Accessibility & Usability Considerations

- **Accessibility priorities:** WCAG AA contrast, keyboard use, visible focus, labelled fields, announced errors and reduced motion. Reordering blocks must also work without a mouse.
- **Usability priorities:** Clear feedback, helpful empty pages and protection against losing unsaved work.
- **Current state:** Built into the page shell and shared components: a skip link, one main landmark and one page title per page, visible focus, 44-pixel touch targets, labelled fields with their errors under them, and animations that stop when a visitor asks for reduced motion. Every page is checked by axe at four screen sizes on every pull request.
- **Later:** an implementation example.

### 3.10. Wireframes & Key Screens

#### Screen map

The pages built so far and how a visitor moves between them. Solid arrows are links and buttons; dotted arrows are where the site sends someone who can't see a page. The header's links (Learn on the public site; Home and Lessons in the admin area) are on every page, so they are left out. Filters and searches stay in the address (the parts after `?`), so a view can be shared, bookmarked or reached with the Back button.

```mermaid
flowchart LR
    subgraph Public["Public site: anyone, no account"]
        Home["Home<br/>/"]
        Learn["Learn<br/>/lessons<br/><i>?area · ?topic · ?sort · ?page</i>"]
        Lesson["Lesson<br/>/lessons/{slug}"]
    end

    subgraph Admin["Admin area: the admin only, hidden from search engines"]
        Login["Log in<br/>/admin/login"]
        AdminHome["Admin home<br/>/admin"]
        Library["Lesson library<br/>/admin/lessons<br/><i>?status · ?q · ?page</i>"]
        NewLesson["New lesson<br/>/admin/lessons/new"]
        Edit["Edit lesson and its content<br/>/admin/lessons/{id}"]
        Preview["Preview of the draft<br/>/admin/lessons/{id}/preview"]
    end

    NotFound["Page not found"]

    Home -->|"Browse lessons"| Learn
    Learn -->|"a lesson card"| Lesson
    Lesson -->|"All lessons"| Learn

    Login -->|"signed in"| AdminHome
    AdminHome -->|"Lessons"| Library
    Library -->|"New lesson"| NewLesson
    Library -->|"a lesson's title"| Edit
    NewLesson -->|"Save draft or Publish"| Edit
    Edit -->|"Preview"| Preview
    Preview -->|"Back to editing"| Edit
    Edit -->|"All lessons"| Library
    NewLesson -->|"All lessons"| Library

    AdminHome -.->|"Log out, or not signed in"| Login
    Library -.->|"not signed in"| Login
    Edit -.->|"not signed in"| Login
    Lesson -.->|"a draft, archived or unknown"| NotFound
    Edit -.->|"unknown lesson"| NotFound
    NotFound -->|"Go home"| Home
```

#### Designs

Built so far: the pages in the screen map above. Designed so far, in [the public site mockup](../design/style-options.html): home, course, lesson, quiz, log in, article, article list, search, account and the account recovery screen, each at phone and desktop sizes; and the [admin block editor](../design/block-editor.html). Still to design: the admin course list. **Later:** final screenshots.

---

## 4. Application Architecture

### 4.1. Architecture Overview

AbodeBase is a web application written in Java and TypeScript, with a MySQL database.

The website presents content and collects input. The API applies rules, checks permissions and controls access to data. The database stores everything except image files, which will be kept in Cloudinary.

The account API and the first content, lessons, are built, and the website connects to the API in three ways: the browser through the website's `/api` passthrough, the website's server directly to check who is signed in, and the public pages through a client that keeps published answers for a few minutes. Courses and articles are planned.

This separation allows rules to be tested without a screen, and lets a future mobile app use the same API.

#### Architecture Diagram

Solid boxes exist. Dashed boxes are planned.

```mermaid
flowchart TB
    web["Next.js website"]
    mobile["Mobile app"]
    subgraph api["Spring Boot API"]
        security["Security: sessions, roles, CSRF"]
        accounts["Accounts"]
        content["Lessons; later courses and articles"]
    end
    db[("MySQL")]
    images["Cloudinary: images"]
    web --> security
    mobile --> security
    security --> accounts --> db
    security --> content --> db
    content --> images
    classDef planned stroke-dasharray: 5 5
    class mobile,images planned
```

#### Architectural Components

| Component | Responsibility |
|---|---|
| Pages and components | Display content and collect input |
| API clients | One for the browser (CSRF tokens and error messages), one for the website's server (checks who is signed in), and one for public pages (published content only, kept for 5 minutes) |
| Controllers | Receive requests and return responses |
| Services | Apply business rules |
| Repositories | Read and write entities |
| Flyway migrations | Create and change tables |
| MySQL | Store data and enforce relationships |
| Cloudinary | Store and deliver lesson images, each screen at its own size |

### 4.2. Project Structure & Code Organization

```text
AbodeBase/
├── api/     Spring Boot API
│   └── src/main/java/com/abodebase/api/
│       ├── auth/         accounts, sign-in and users, in the layers below
│       ├── content/      lessons and their languages and tools, in the same layers
│       ├── common/       error handling, request IDs and other shared pieces
│       │                 each domain holds:
│       ├── config/       security and first-admin setup
│       ├── controller/   web endpoints
│       ├── dto/          request and response shapes
│       ├── entity/       database objects
│       ├── exception/    error handling
│       ├── repository/   queries
│       ├── service/      business rules
│       └── validation/   username rules
├── web/     Next.js website
│   ├── src/app/              pages and layouts only; (public) holds the public site, admin/(protected) the admin-only pages
│   ├── src/features/auth/    the log in form, log out button and the session check
│   ├── src/features/lessons/ the lesson library, form, Learn page pieces and their API reads
│   ├── src/components/ui/    shared design pieces
│   ├── src/components/layout/ header, main links and footer
│   ├── src/lib/api/          the typed API clients, for the browser, the server and public pages
│   └── e2e/                  Playwright browser tests
└── docs/    plans, decisions, designs and this case study
```

API code is grouped by subject first, then by role: lessons followed the accounts' layout in their own `content` domain, and courses will join it. The website groups each feature's components and API calls under `features/` as features arrive.

### 4.3. Separation of Responsibilities

Each layer has one job, so a rule can change without rewriting a screen, and can be tested directly.

- The website never connects to the database.
- Business rules belong in services, not controllers.
- Services don't build web responses.
- Entities are never returned directly; response objects leave out private fields such as the password hash.
- Permissions are always enforced by the API.

**Worked example: the admin saves a lesson.** One request passes through every layer, and each layer hands the next one only what it needs. The entity never leaves the service: the controller receives a response object made from it.

```mermaid
flowchart LR
    B["Browser<br/>lesson form"] -->|"PUT /api/admin/lessons/{id}<br/>JSON + CSRF token"| P["Website<br/>/api passthrough"]
    P --> C["AdminLessonController<br/>checks the input"]
    C -->|"LessonRequest"| S["LessonService<br/>applies the rules"]
    S -->|"Lesson entity"| R["LessonRepository<br/>reads and writes"]
    R -->|"SQL through Hibernate"| D[("MySQL<br/>lessons table")]
    S -.->|"AdminLessonResponse"| C
    C -.->|"200 + JSON"| B
```

| Layer | Its one job | In this example |
|---|---|---|
| Controller | HTTP only: the address, the input checks, the status code | `AdminLessonController` turns the JSON into a `LessonRequest` and answers 200, or 400 with the field errors |
| Service | The rules, inside one transaction | `LessonService` refuses a taken web address, keeps a published lesson's address locked, and finds or creates its topics |
| Repository | Queries, and nothing else | `LessonRepository` loads the lesson and saves it |
| Entity | One table row as a Java object | `Lesson` matches the `lessons` table column for column; Hibernate checks this when the API starts |
| Response object | What leaves the API | `AdminLessonResponse` holds only the fields the admin screen shows |

An architecture test fails the build if a controller ever uses an entity or a repository, so these boundaries cannot slip.

### 4.4. Database / Data Design

| Table | Purpose | Key fields | Relationships | State |
|---|---|---|---|---|
| `users` | Accounts | username, email, password_hash, enabled, deletion_requested_at | Many roles | Built |
| `roles` | Permissions | name | Many users | Built |
| `user_roles` | Links users and roles | user_id, role_id | One user, one role | Built |
| `courses` | One subject | title, slug, status | Many modules | Planned |
| `modules` | A course chapter | course_id, display_order | Many lessons | Planned |
| `lessons` | One reusable topic | document_id, title, slug, summary, area, status, published_at | Many modules (later), many topics | Built |
| `topics` | One shared list of languages, tools and topics (ADR-0016) | name, slug | Many lessons; later courses and articles | Built |
| `lesson_topics` | Links a lesson to up to five topics | lesson_id, topic_id | One lesson, one topic | Built |
| `module_lessons` | Places a lesson in a module | module_id, lesson_id, display_order | One module, one lesson | Planned |
| `articles` | News and commentary | document_id, slug, status, published_at | One document | Planned |
| `content_documents` | Holds editable content | id | Many sections | Built |
| `content_sections` | Part of a page | document_id, title, display_order | Many blocks | Built (milestone 5) |
| `content_blocks` | One editable piece | section_id, block_type, display_order | One table per type | Table built (milestone 5) |
| `heading_blocks`, `text_blocks`, `code_blocks` | Each block type's own data | block_id, then text; markdown; language and code | One block | Table built (milestone 5) |
| `published_content` | The copy readers see | document_id, title, summary, area, content (JSON), format_version, published_at | One document | Table built (milestone 5) |
| `published_topics` | The published languages and tools, for filtering | document_id, topic_id | One published copy, one topic | Table built (milestone 5) |

```mermaid
erDiagram
    USERS }o--o{ ROLES : "user_roles"
    COURSES ||--o{ MODULES : contains
    MODULES ||--o{ MODULE_LESSONS : places
    LESSONS ||--o{ MODULE_LESSONS : "appears in"
    LESSONS |o--|| CONTENT_DOCUMENTS : "has content"
    LESSONS }o--o{ TOPICS : "lesson_topics"
    ARTICLES |o--|| CONTENT_DOCUMENTS : "has content"
    CONTENT_DOCUMENTS ||--o{ CONTENT_SECTIONS : contains
    CONTENT_SECTIONS ||--o{ CONTENT_BLOCKS : contains
    CONTENT_DOCUMENTS ||--o| PUBLISHED_CONTENT : "published as"
```

- **Design specifications:** Users and lessons have random UUID identifiers. Usernames, emails and lesson web addresses are unique. A topic's name is unique whatever its case, so "java" reuses "Java". Deleting a user removes their role links.
- **Database access:** Spring Data JPA repositories, with Hibernate checking that code and tables match.
- **Core access patterns:** Finding a user by email or username; one page of lessons by status or title for the admin; published lessons by area and topic, newest first or by title, using indexes on status, publish date and area. Next, loading a published course with its ordered modules and lessons.
- **Data integrity:** Foreign keys and unique constraints back up the validation in code.

### 4.5. Data Flow

**Worked example: logging in.** The log in form at `/admin/login` sends this request through the website's `/api` passthrough; this is what the API does with it.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant L as LoginAttemptService
    participant S as Spring Security
    participant D as MySQL
    C->>A: Identifier and password
    A->>L: Too many failures?
    alt Limit reached
        A-->>C: 429
    else Allowed
        A->>S: Check the credentials
        S->>D: Find by email or username
        D-->>S: User, hash and roles
        alt Correct and enabled
            A->>L: Clear failures
            A-->>C: 200 and session cookie
        else Wrong or disabled
            A->>L: Record failure
            A-->>C: 401
        end
    end
```

A wrong password, an unknown account and a disabled account all return the same status, so the login response does not reveal which accounts exist.

**Later:** replace this with a lesson traced from editor to reader.

### 4.6. Asynchronous Operations

The API handles each request on a server thread. Removing expired accounts runs as a scheduled job every night at 3 a.m. On the website, the log in form shows "Logging in…" while it waits, and the admin area shows "Checking that you're signed in…" while the API, which can take a minute to wake on the free plan, answers. The lesson form shows "Saving…" or "Publishing…" on the button that was pressed, and the library's title search waits for a short pause in typing before asking the API. Public pages keep the API's answers for 5 minutes, so they stay quick and keep working for a while if the API is asleep. **Later:** loading, saving and error behavior in the editor.

### 4.7. Security & Data Privacy

AbodeBase stores usernames, email addresses and password hashes. Passwords are hashed with BCrypt and never returned. Login uses a server-side session, and state-changing requests require a CSRF token. Admin endpoints require the admin role. The website's admin pages also ask the API who is signed in before showing anything and send anyone else to the log in page, but that only decides which page a visitor sees: the API still checks every admin request. By design, nobody, including the admin, can change another person's credentials.

A short [threat model](../security/threat-model.md) lists what needs protecting, who might attack it and how, and the defence for each attack; new gaps it found went onto the roadmap. Every response carries security headers, including a content security policy that blocks scripts and connections from other sites (ADR-0013), and the API refuses any path that is not on its list of allowed ones. Each request gets an ID that appears on every log line, and security events are logged with emails masked and never a password, token or cookie.

Three outside services watch the hosted site (ADR-0014): Sentry for errors, UptimeRobot for outages and Vercel Web Analytics for visitor numbers. None of them receives personal details. Error reports have every header, cookie and request body removed before they leave, because the website's own headers carry a shared secret and the visitor's address. Analytics uses no cookies, never counts the admin area, and drops the part of an address after `?` or `#`. The services' accounts, like the hosting and GitHub accounts, use two-factor login.

Lessons are public once published and need no account to read. A draft or archived lesson's address shows the same "Page not found" as one that never existed, so nobody can tell that a draft is there. Public pages keep published answers for 5 minutes, so a lesson that is unpublished or archived can stay visible for up to 5 minutes; the admin's messages say so.

Section 6.3 lists known gaps. A privacy policy is needed before learner accounts open, and it must name these three services.

### 4.8. Testing and Architectural Verification

Integration tests send requests through the real security rules, services and database. See Chapter 6.

### 4.9. Architectural Summary

AbodeBase keeps presentation, rules and data separate inside a system small enough for one developer to run. Reusable lessons and shared blocks support the main goal: connected content that can grow without rewriting the site.

---

## 5A. Accounts & Access

Accounts protect the publishing tools now, and will let learners save their progress later.

### 5A.1. Data Model / Business Rules

**Why it matters.** Visitors should be able to read freely, but only the admin may publish. Learners will also need control over their own data.

| Field | Type | Required | Description |
|---|---|---|---|
| id | UUID | Yes | Random identifier |
| username | Text, 30 | Yes | Unique, lowercase letters and digits |
| email | Text, 255 | Yes | Unique, lowercase |
| password_hash | Text, 255 | Yes | BCrypt hash |
| enabled | True/false | Yes | Whether the user may log in |
| created_at, updated_at | Date and time | Yes | Record history |
| deletion_requested_at | Date and time | No | Start of the 30-day grace period |

```mermaid
stateDiagram-v2
    [*] --> Active: Register
    Active --> Disabled: Admin disables
    Disabled --> Active: Admin enables
    Active --> Pending: Request deletion
    Pending --> Active: Cancel
    Pending --> [*]: 30 days pass (not yet automatic)
    Active --> [*]: Delete now
```

### 5A.2. Login and Rate Limiting

**Workflow:** The user enters a username or email and a password, and the API creates a session.

**Business logic:** Five failed attempts for the same identifier and network address within 15 minutes block further attempts until the window ends. A successful login clears the count. *Example:* after failures at 10:00, 10:01, 10:02, 10:03 and 10:04, a sixth attempt at 10:05 is refused. Trying again is possible just after 10:15.

**Implementation:** `AuthController` coordinates the login, `LoginAttemptService` counts failures and Spring Security checks the password. The sequence is shown in 4.5.

**Session cookie:** The cookie is sent only over HTTPS, cannot be read by page scripts, and is left off forms and background requests that other websites send. A session ends after 4 hours without activity, long enough to read a lesson and take a break.

**Edge cases**

- **Different capitalization:** Accepted for usernames and emails
- **Blank fields:** Rejected with 400
- **Disabled account:** Refused like any failed login

### 5A.3. Account Deletion

**Workflow:** The user confirms their password, then either starts a 30-day grace period or deletes immediately. During the grace period they can log in and cancel. After 30 days, a job that runs every night at 3 a.m. deletes the account permanently.

### 5A.4. Admin User Management

**Workflow:** The admin views accounts and can disable or re-enable them. Disabling also ends that person's active sessions.

```java
// UserService.updateUserStatus: ending sessions when an account is disabled
// Sessions are keyed by email, the session principal.
if (!enabled) {
    userSessionService.expireUserSessions(saved.getEmail());
}
```

Without this step, a disabled user could keep using the site until their session ended.

### 5A.5. Verification & Testing Scenarios

Automated tests exist for each row except the last. On 2026-12-18 the full suite of 104 tests passed.

| Scenario | Expected result | Pass/Fail |
|---|---|---|
| Valid login | 200 | Pass |
| Wrong password or unknown account | 401 | Pass |
| Sixth failed login | 429 | Pass |
| Duplicate username or email | 400 | Pass |
| Regular user opens an admin endpoint | 403 | Pass |
| Disabled user reuses an old session | 401 | Pass |
| Admin disables their own account | 400 | Pass |
| Registration while it is switched off | 403, and no account is created | Pass |
| Session cookie from the real server | `Secure`, `HttpOnly`, `SameSite=Lax` | Pass |
| Account cleanup | Scheduled nightly, and never during tests | Pass |
| Trial site, checked by hand in a browser | Registration refused, admin login and logout work, cookie set on the website's domain | Pass |
| Browser: signed out, open `/admin` | Sent to the log in page | Pass |
| Browser: sign in, see the admin page, sign out | Admin page shown and passes axe; after logging out `/admin` is closed again | Pass |
| Browser: empty fields, wrong details, API unreachable | A message under each empty field with focus on the first; the API's message; a friendly "couldn't reach" message | Pass |

The browser rows are Playwright tests at four screen sizes. The sign-in test uses the real API, which CI starts for it.

### 5A.6. Admin Log In Screen

**Workflow:** The admin opens `/admin/login`, which is not linked anywhere and is kept out of search engines. After signing in they land on the admin area at `/admin`, which shows who is signed in and a Log out button.

**Behavior:**

- The page asks the API for a CSRF token as soon as it opens. The request is needed anyway, and it wakes the free API host while the admin types.
- Errors appear under the field they belong to, and focus moves to the first one. A failed login shows one short line above the button, which screen readers announce. The same message is shown for every failed login.
- The show password button keeps one name and reports whether it is on, so screen readers do not hear two different buttons.
- Every admin page asks the API who is signed in, on the website's server, before it shows anything. Anyone who is not the admin is sent to the log in page.

**Design:** On larger screens the form sits beside a sand-colored welcome panel with a curved edge; on phones the panel becomes a band across the top. Sign-up and "Forgot your password?" are designed but appear only when learner accounts open in milestone 11.

---

## 5B. Courses & Lessons

Courses give learners the order they are missing, and lessons are what they read. Lessons came first (decided 2026-12-25): each one stands on its own, so it can be read without a course (ADR-0015). Milestone 4 built lessons; their sections and blocks come with the editor in milestone 5, key words, images and quizzes in milestone 6, and courses and modules in milestone 7.

### 5B.1. Data Model / Business Rules

| Level | What it is | Example |
|---|---|---|
| Learning path (later) | Courses in a recommended order | Full Stack Developer |
| Course (milestone 7) | One subject | Spring Boot Fundamentals |
| Module (milestone 7) | A chapter, only inside a course | Security |
| Lesson (built) | One idea, read in one sitting | Hashing passwords |

**Lesson rules (built):**

- A lesson has a title (up to 120 characters), a web address (lowercase letters, numbers and single hyphens, up to 80), an "In short" sentence (up to 160), one of the seven learning areas, and up to five languages and tools.
- Languages and tools come from one shared list (ADR-0016). Typing "java" reuses "Java", so the same name never appears twice.
- A draft can be saved with only a title. Publishing also needs "In short" and an area, and a published lesson cannot lose them.
- Once published, a lesson's web address is locked, so links to it keep working. Unpublishing unlocks it.
- Two lessons can never share a web address. If two are saved at the same moment, the database refuses the second, and it gets the same message as any other clash.
- The first publish sets the publish date; publishing again later keeps it, so "Newest" stays honest.
- Visitors see only published lessons. A draft's or archived lesson's address shows "Page not found", exactly like an address that never existed.

**Planned with courses (milestone 7):** a lesson can appear in several courses with its own position in each; a lesson cannot be deleted while a module uses it; courses may be published while more lessons are being written.

**Lifecycle:** Draft → Published → Archived, and back: Unpublish returns a lesson to a draft, and Restore turns an archived lesson into a draft.

### 5B.2. Expected Behavior

**Visitor (built):** Open Learn → narrow the cards by area, or by language or tool, and sort them → open a lesson on its own page → go back to all lessons.

**Admin (built):** Open the lesson library → filter by status or find a lesson by title → create a lesson or open one → fill in the details, watching the "Ready to publish?" checklist → publish, and later unpublish, archive or restore.

**Later:** Visitor: browse courses → open one → see its modules and lessons → read, opening vocabulary words when needed → answer a short quiz → continue to the next lesson. Admin: create a course → add modules → add new or existing lessons → arrange them → publish.

**Edge cases handled:** an unknown or malformed lesson ID in the admin area, a draft's public address, a duplicate web address (including two saved at once), a published lesson losing its summary, an old link with an area or language no lesson uses any more, and a search that matches nothing. **Still to handle (milestone 7):** a course with no published lessons, and removing a shared lesson from one course.

### 5B.3. Admin Lesson Screens

**Workflow:** The admin menu has Home and Lessons. The library lists every lesson, newest change first, as a table on tablets and up and as stacked cards on phones, 20 to a page. Pills for All, Published, Draft and Archived show how many lessons each holds, and "Find a lesson" narrows the list by title as the admin types. New lesson and each title open the same form.

**Behavior:**

- The filter, search and page live in the address (`/admin/lessons?status=DRAFT&q=div`), so Back, a reload and a bookmark keep the view. Unknown values are ignored instead of showing an error.
- The form groups the fields into Basics and Where it belongs, with a box saying the lesson's content arrives with the editor. The web address fills in from the title until the admin changes it, and looks and acts locked once the lesson is published.
- The Status box shows the status and, for drafts, a "Ready to publish?" checklist with a tick or a cross and the words "done" or "missing", never color alone. Its buttons change with the status: Publish and Save draft; Save changes, Unpublish and Archive; or Restore to draft and Save changes.
- Unpublish and Archive ask first, in the browser's own dialog, with Cancel focused. Errors appear under their fields and focus moves to the first; a rule that belongs to no field shows one line above the buttons. After a status change, focus moves to the Status heading, because the pressed button is gone.

### 5B.4. Public Lesson Pages

**Workflow:** Learn, in the header, opens `/lessons`: every published lesson as a card, three across on wide screens and one on phones. Area pills, "Language or tool" and "Sort by" (Newest or A to Z) narrow and order the list, and the heading says what is shown, such as "Java Back End lessons". Each card opens the lesson at `/lessons/{slug}`.

**Behavior:**

- Like the admin library, the choices live in the address (`/lessons?area=back-end&topic=java&sort=a-z`), so a filtered list can be shared. Only areas and languages that published lessons use are offered.
- The lesson page shows the area, the date it was updated, the title, "In short" and its languages and tools, with a note that the full lesson is on its way. Its browser tab uses the lesson's title, and search engines get "In short" as its description.
- The website keeps the API's answers for 5 minutes, without any visitor's cookies, so pages stay quick and keep working for a while if the free API is asleep. Publishing shows at once, because "not found" is never kept; unpublishing takes up to 5 minutes to leave the site.
- Below 1280 px the header's links fold into a Menu button that opens them under the header. Escape, a click outside or choosing a link closes it, and Escape returns focus to the button. Below 400 px only the house shows in the header.

### 5B.5. Verification & Testing Scenarios

| Scenario | Expected result | Status |
|---|---|---|
| Create, edit and change a lesson's status as the admin | Saved and returned, with the rules in 5B.1 applied | Passing |
| Publish without "In short" or an area | Refused, naming what is missing | Passing |
| Change a published lesson's web address | Refused until it is unpublished | Passing |
| Two lessons saved with the same address at the same moment | The second gets the usual "already uses this web address", not a server error | Passing |
| A signed-out visitor, a learner, or a request without a CSRF token on the admin endpoints | 401, 403 and 403 | Passing |
| Unknown and malformed lesson IDs, a page size over 50, an unknown status or sort, a search over 120 characters | 400 | Passing |
| A visitor asks for a draft or archived lesson | "Lesson not found." from the API, and "Page not found" on the website | Passing |
| Filter published lessons by area and topic, and sort them | Only matching published lessons, in order | Passing |
| In the browser: write a lesson, fail to publish it, publish it, cancel and then confirm Archive, and find it in the library | Each step as described in 5B.3, with no accessibility problems, at four screen sizes | Passing |
| In the browser, signed out: a draft's page, then the same lesson once published | "Page not found", then the lesson | Passing |
| The header's Menu at every size | Opens, closes with Escape and a click outside, and reaches Learn | Passing |
| The production build with the API unreachable | The build passes, so the hosted site never needs the API to build | Checked by hand |

---

## 5C. Block Editor

The editor lets the author build a page from pieces instead of writing code. Milestone 5 built it for lessons, with heading, text and code blocks, together with the reader that shows them. Milestone 6 added the learning blocks: key words, then images, then quizzes.

### 5C.1. Data Model / Business Rules

- Lessons and articles use the same editor and the same blocks.
- A page contains ordered sections, and sections contain ordered blocks.
- Block types: heading, text and code (milestone 5), key words, images and quizzes (milestone 6) are built. Flashcards come after launch.
- A key word has a term (up to 80 characters) and a plain-text definition (up to 500). It is published only when both are filled in, and readers never see it in the lesson text.
- An image is uploaded through the API to Cloudinary (ADR-0007): PNG, JPEG or WebP, recognised by its first bytes and never by its name, at most 4 MB, and at most 30 uploads an hour. Cloudinary keeps a processed copy at most 2400 px across, which removes photo details such as GPS location; without that step the stored original kept them. An image block needs its picture and a description for screen readers to be published; the caption is optional.
- A quiz holds 1 to 5 multiple-choice questions, each with 2 to 4 answers, exactly one of them correct, and an explanation of why (ADR-0019). Every question and answer keeps its own ID while it stays in the quiz, so later features, such as a learner saving a question, can point to it. Module tests will have their own questions. The published copy includes the correct answers, because the page checks them without asking the server; quizzes are for practice and never count for anything.
- An image is deleted from Cloudinary only when neither the draft nor the published copy uses it, so a picture swapped in a published lesson stays until "Publish changes", and unpublishing keeps every picture the draft still shows. Changes name the images they let go, which are checked once the change is saved; a nightly clean-up retries failures and removes uploads that never reached a block.
- Adding a block type must not change existing ones. Each type has its own table, its own request and response shape chosen by a `type` field (ADR-0017), and its own small handler class; the editor code never lists the types.
- A page has three heading levels: its title, section titles and headings inside sections.
- Text uses simple symbols for bold, code, links and lists. HTML typed into a block is shown as plain text, never run.
- Editing a published page does not change what readers see until it is published again.

**How drafts and published pages flow.** The editor works on the draft, kept as rows in the block tables. Pressing "Publish changes" turns the whole page, with its title, summary, area and topics, into one saved copy, and readers are only ever served that copy (ADR-0006). Unfinished edits therefore cannot reach a reader, and publishing is all or nothing.

```mermaid
flowchart LR
    E["Admin editor"] -->|"every save"| DR
    subgraph DR ["Draft: block tables"]
        direction TB
        SEC["content_sections"] --> BLK["content_blocks"]
        BLK --> T["heading_blocks<br/>text_blocks<br/>code_blocks"]
    end
    DR -->|"Publish changes<br/>builds one JSON copy"| PC
    subgraph PC ["Published copy"]
        direction TB
        PUB["published_content"] --> PT["published_topics"]
    end
    PC -->|"one query"| R["Reader and Learn page"]
```

If the shape of a block changes later, a database migration converts the saved copies. They are never rebuilt from the block tables, because those hold the drafts.

### 5C.2. Expected Behavior

1. Open a lesson and add a section.
2. Choose a block type and fill it in. Every change is saved as it is made.
3. Reorder blocks by dragging their grip, or with ↑ and ↓; move whole sections with their own ↑ and ↓. A live outline of the headings updates with every change.
4. Preview the saved draft. A checklist shows anything missing.
5. Publish, which replaces the version readers see.

**Edge cases handled:** leaving with unsaved changes (the browser asks first), a failed save (the text is kept, with Try again), empty blocks (refused when publishing, by name), unsafe links and HTML typed into text (shown as plain text), and a page that is out of date (a save that would lose a block is refused with "reload"). A quiz edit naming a question the quiz doesn't have is refused the same way.

### 5C.3. Editor Screen

The editor sits in the lesson form, below the lesson's details, and follows `block-editor.html`.

- **Saving as you go:** typing is saved after a short pause or when leaving the field; adding, deleting and moving are saved at once. Saves go one at a time, in order, and a status line says "Saving…", "All changes saved" or what went wrong. Publish waits for any unsaved typing first.
- **Moving blocks:** each block has a grip at the top right of its bar, on the right so a finger on a tablet does not cover the block. Dragging fades the block, shows a copy under the finger and a terracotta line where it will land, and scrolls the page near its edges. ↑ and ↓ move a block one place and cross into the next section at an edge. A move saves the whole lesson's layout in one request, so a block can never be lost between two sections.
- **Beside the editor:** the "Ready to publish?" list checks the content with the same rules the API uses, and the outline lists each section and its headings; choosing one puts the cursor in it. From tablet width, this column stays in view and scrolls on its own.
- **Quizzes:** each question has its text, 2 to 4 answers with a round button for the correct one, and "Why is it correct?". Adding or removing a question or answer saves at once, so the API can give it an ID, and anything typed meanwhile is kept. On a phone, each answer's Remove button moves below it, so the answer keeps its width.
- **Preview:** saves everything, then shows the draft drawn by the same component as the public page, with any gaps named ("Untitled section 2").
- **Only the owner edits:** the editor is used by mouse and touch, without a keyboard drag mode or spoken move announcements (ADR-0018). Its controls are still named, 44 px buttons, and its pages pass the same automated accessibility checks as the rest of the site.

### 5C.4. Reader

- Public pages read only the published copy: the title, "In short", area, languages and tools, and the sections, never the drafts. "Updated" is the latest publish.
- Each block type has its own component. Text is a small Markdown subset, parsed into a tree and drawn by React, so HTML typed into a lesson shows as text. A link becomes one only for `http`, `https` or a page on this site; `javascript:` and other addresses keep their words as plain text.
- The page shows the summary first, then "On this page" (beside the lesson on wide screens; above it, folded up, below 1280 px, so the lesson starts near the top), then the sections. Code scrolls sideways inside its own box and has a Copy code button whose result is announced.
- Key words are listed under "Vocabulary" in lesson order: in a column to the right of the lesson on wide screens, and folded up between "On this page" and the lesson on smaller ones. Choosing a word opens its definition in the browser's own modal dialog, which Escape, Close or a click outside closes, with focus back on the word. A lesson with no key words has no list.
- Images show with their description as the text screen readers read, and their caption below. Their width and height keep their space while they load, and Cloudinary sends each screen its own size: a phone gets a copy about 640 px wide.
- A quiz sits in a sea glass box, "Check what you learned". Each question is a group of answer buttons. A wrong pick is marked "✗ Not this one" with a dashed edge and the line below says "Not quite. Try another answer."; the right one is marked "✓ Correct" and the line below gives the explanation. Screen readers hear the result, and right and wrong never rely on color alone. Nothing is saved, and no account is needed.

### 5C.5. Verification & Testing Scenarios

| Scenario | How it is checked | Result |
|---|---|---|
| Unpublished edits stay hidden | API tests edit a published lesson's details, a section and a block, then read the public page, the list and the filters | Readers see the published version until "Publish changes" |
| Publishing checks the content | API tests with no sections, untitled sections, empty blocks and an archived lesson | Each problem is named by section number; nothing is saved |
| A layout that would lose a block | API tests send a missing, repeated, unknown or other lesson's block or section | Refused with "reload", and nothing changes |
| A block's type cannot change | API test edits a heading as code | Refused |
| Unsafe Markdown | Parser tests and a browser test with a `javascript:` link and `<b>` typed into text | Shown as plain text, never a link or HTML |
| The whole editor in a browser | Playwright writes a lesson, moves blocks and sections by arrow and by drag, checks the outline and preview, reloads, publishes and reads it as a visitor, at four screen sizes | Passed, with axe checks along the way |
| Images | API tests for the upload checks (a fake PNG, too large, empty, the hourly limit, a failed save that deletes the stored file), an image from another lesson, the publish checks, and when an image is deleted or kept, with the real save in between; a browser test refuses a fake PNG, a GIF and a file over 4 MB; one upload, publish and deletion checked by hand against Cloudinary | Passed; the file was gone from Cloudinary after "Publish changes" |
| Key words | API tests for the term limit, the definition limit, a trimmed term and each missing part when publishing; a browser test adds one, checks it is left out of the lesson text, opens it from the Vocabulary list and closes it three ways | Passed at four screen sizes, with an axe check while the definition is open |
| Quizzes | API tests for adding and editing a quiz (IDs kept, questions and answers added and removed), a question or answer from another quiz, the same question twice, deleting a quiz, every length and count limit, the published copy and each publishing check; a browser test writes one, adds and removes answers and questions, then answers it as a visitor, wrong first | Passed at four screen sizes, with axe checks in the editor and on the lesson page; removing the "Not this one" words fails the test |
| Touch dragging on a real tablet | A throwaway trial page, then the editor itself, on my Android tablet | Works; the trial showed the browser's drag picture jumping sideways, so the editor draws its own |

---

## 5D. Articles

Articles will cover technology news and what is coming next. They show visitors that the site is active and give the author a regular reason to follow the industry.

- **Rules:** Articles stand alone, have a publish date and can link to courses. News articles cite their sources. Each article has up to five free-form topics; while typing a topic, the editor suggests existing ones so near-duplicates are not created. An article edited after publishing shows an "Updated" date. There is no author line and no cover image.
- **Design:** The article page reuses the lesson layout but reads like a blog post: one continuous page, a larger first paragraph and pull quotes, with an outline in the side column. The list features the newest article, can be filtered by topic, sorted, and extended with "Show more articles".
- **Visitor:** Browse the newest articles → open one → follow links to sources or related lessons.
- **Later:** implementation and test results.

---

## 6. Testing & Quality Assurance

### 6.1. Testing Strategy

Rules and permissions are tested automatically, because they are easy to break unnoticed. Layout, reading comfort and first impressions will be checked by people.

| Test type | Tool / method | What it covers | Status |
|---|---|---|---|
| Unit tests | JUnit, Mockito | Validation, registration and rate limits | Written |
| Architecture tests | ArchUnit | Controllers never use entities or repositories; each domain keeps its internals private | Written |
| API contract | springdoc, openapi-typescript | The website's types match the API's document | Checked in CI |
| Database / integration tests | Spring Boot Test, MockMvc, Testcontainers (MySQL 8.0) | Endpoints, security and stored data | Written for accounts and lessons |
| UI tests | Playwright | Page title, one heading and main area, the skip link, no sideways scrolling, the not-found page, the log in form's errors and password button, signing in and out as the admin, the admin lesson screens from a new lesson to finding it archived, the block editor (writing, moving by arrow and by drag, outline, checks, preview), an image block's file checks, writing a quiz, a published lesson's page with its sections, copy button, vocabulary list and quiz, and the header's Menu, and the home page reaching a new lesson, at four screen sizes; plus the Markdown rules | Written (68 tests) |
| Security tests | MockMvc, Playwright, log capture | Security headers on the API and the website, the content security policy blocking nothing on our own pages, unknown paths refused, request IDs, no secrets in logs, and nothing personal in error reports | Written |
| Accessibility tests | axe in Playwright | WCAG 2.2 A and AA on every page, at four screen sizes, including the admin pages once signed in and a published lesson's page | Written (16 tests, plus checks inside the sign-in and lesson tests) |
| Manual / user testing | Short sessions with learners | Navigation and clarity | Planned |

There are 507 automated tests as of 2026-12-31: 407 for the API and 100 in the browser. GitHub Actions runs them on every pull request, together with a coverage minimum for the API (90% of lines and 80% of branches, from 96% and 89% measured) and formatting, lint and build checks. The browser tests run against the production build, as the hosted site serves it. Each run starts a fresh MySQL 8.0 database in Docker with Testcontainers and throws it away afterwards, so tests that delete accounts can never touch real data. For the browser tests, CI also starts a throwaway MySQL and the real API, so the sign-in test goes through the same path as a visitor. MySQL 8.0 was chosen because TiDB, the hosted database, behaves like it.

### 6.2. User Testing & Stakeholder Feedback

**Later:** ask three to five learners to find a starting course and read one lesson. Record what they said and what changed.

### 6.3. Known Bugs & Issues

| Issue | Impact | Planned fix |
|---|---|---|
| The admin logs in with a password only | A leaked password would be enough to get in | Two-factor login in milestone 9, before the first public release |
| Sessions and rate limits are kept in memory | A restart logs everyone out and resets the limits | Milestone 9 |
| An unpublished or archived lesson stays visible for up to 5 minutes | Something published by mistake cannot be taken down at once | Accepted for now: public pages keep answers for 5 minutes on purpose; the admin's messages say so |
| Lessons cannot be deleted | Test lessons pile up as archived ones, including from each browser test run on a developer's machine | Deleting, blocked while a course uses the lesson, in milestone 7 |
| Saving a published lesson's details still requires an "In short" sentence and an area | Removing them while reworking a published lesson is refused, even though readers keep seeing the published copy | Revisit if it gets in the way; it keeps every published lesson ready to publish again |
| The editor has no undo | Something deleted by mistake has to be written again | Deleting anything with content asks first; undo may come later |
| Two lessons that add the same new language or tool at the same moment | The second save fails with a server error instead of reusing the name | Not planned; unlikely with one admin |

The complete list is kept in [AGENTS.md](../../AGENTS.md).

---

## 7. Technical Decisions & Challenges

### 7.1. Key Technical Decisions

| Decision | Alternatives considered | Why this choice | Trade-off |
|---|---|---|---|
| Java and Spring Boot API | Next.js backend, NestJS, Supabase | Deeper backend experience and full control | More to learn and build |
| Session cookie login | Token in browser storage | Page scripts cannot read an HTTP-only cookie | Needs CSRF protection |
| 4-hour idle session | 30 minutes, Spring's default | Reading a lesson sends no requests, so a short timeout logs readers out mid-lesson | An unattended device stays signed in longer |
| Modular monolith | Microservices | Right size for one developer | Parts cannot scale separately |
| [Reusable lessons](../decisions/0001-reusable-lessons.md) | Each lesson belongs to one course | One copy to write and correct | Lessons must stand alone |
| [Limited admin powers](../decisions/0002-admin-cannot-change-user-credentials.md) | Admin edits any account | Less harm if the admin account is compromised | Needs password reset |
| [Course hierarchy](../decisions/0003-learning-content-hierarchy.md) | Fewer levels, or subjects as a level | Clear order without tying courses to one path | One more level to manage |
| [Free hosting](../decisions/0005-free-hosting.md) | Own server, PostgreSQL, Azure SQL | No cost, and keeps the MySQL setup | The API sleeps when idle, so an uptime check every five minutes keeps it awake (ADR-0014) |
| [Shared block editor](../decisions/0004-shared-block-editor.md) | Separate editors, or articles as lessons | Build each block once | Changes affect both uses |
| [Separate draft and published versions](../decisions/0006-draft-and-published-content.md) | Edit live pages, or keep two sets of blocks | Readers never see unfinished edits | Content is stored twice, with no version history |
| [Cloudinary for images](../decisions/0007-image-storage.md) | Vercel Blob, Cloudflare R2, or the database | Free, and images load while the API sleeps | Depends on one more outside service |
| [One JSON format for errors](../decisions/0008-api-error-format.md) | Plain text, or a custom format | Built into Spring, and the website reads every error the same way | Changing the format later affects both the API and the website |
| [Browser reaches the API through the website](../decisions/0009-website-to-api-connection.md) | Calling the API directly with CORS | The login cookie works in every major browser and is better protected | The API needs a safe way to learn each visitor's address |
| [MySQL in Docker for tests and development](../decisions/0010-mysql-in-docker-for-tests-and-development.md) | Sharing the development database, or a second database on it | Tests start from an empty database every run and can never delete real data | Docker must be running to test, and MySQL 8.0 is not exactly TiDB |
| [Domains share data by ID and through services](../decisions/0011-how-domains-share-data.md) | Sharing entities across domains, or communicating only through events | A change inside one domain cannot break another, private user fields stay in one place, and an automated test checks the rule | More small service methods and DTOs, and combined screens need a second lookup |
| [Website types generated from the API's OpenAPI document](../decisions/0012-generated-api-contract.md) | Writing TypeScript types by hand, or writing the OpenAPI file first | A renamed or removed API field becomes a build error in the website instead of a bug in the browser | Two generated files to keep current, checked by CI |
| [A fixed content security policy](../decisions/0013-content-security-policy.md) | A new random value (nonce) on every request, or script hashes | Published pages can still be built in advance, so they load fast and work while the free API sleeps; only the admin writes content, which is Markdown and never raw HTML | An injected inline script would not be blocked, so the build forbids raw HTML, and four conditions for tightening the policy are written down |
| [Free monitoring and analytics](../decisions/0014-free-monitoring-and-analytics.md) | Reading the hosts' logs only, or letting the free API sleep with a "waking up" message | Errors and outages reach me before a visitor reports them, and visitors never wait a minute for the API to wake | Three more accounts to protect, Render's free hours almost all used by one service, and privacy rules so nothing personal reaches Sentry |
| [Lessons readable on their own](../decisions/0015-lessons-readable-on-their-own.md) | Lessons only inside a course, or one lesson page with the course in the query string | A learner can go straight to the one lesson they need, and a shared lesson has one main address | Two lesson pages to build, and publishing a lesson makes it public before its courses are |
| [One shared list of topics](../decisions/0016-shared-topics.md) | A separate list for each kind of content, or topics as text on each row | "Java" means the same thing everywhere, so one filter finds lessons, courses and articles | One more table, and a join table for each kind of content |
| [A `type` field chooses the shape of a block's JSON](../decisions/0017-typed-block-bodies.md) | Separate endpoints for each block type, or one body with every field optional | One set of endpoints serves every block type, each type checks its own fields, and the website knows exactly which fields each type has | Jackson's subtype annotations to learn, and a line added to the subtype list for each new type |
| [Pragmatic drag and drop for reordering blocks](../decisions/0018-drag-and-drop-library.md) | dnd-kit, @hello-pangea/dnd or React Aria | Small, maintained, and leaves the approved look to us; tried on my own Android tablet before choosing | Android centres the browser's drag picture under the finger, so the editor draws its own; there is no keyboard drag mode, since I am the only admin, with ↑ and ↓ buttons as the backup |
| [Quiz questions belong to their quiz block](../decisions/0019-quiz-questions-belong-to-their-block.md) | A separate question bank that lessons and tests share | Works like every other block type, with one form and stable IDs for each question; tests will have their own questions, so the bank's sharing isn't needed | A question wanted in two lessons is typed twice, and the answers can be read from the page, so quizzes are only for practice |
| Public pages keep published answers for 5 minutes | Asking the API on every visit, or the API telling the website to refresh when something is published | Pages stay quick and keep working while the free API sleeps, and the API never has to call the website | An unpublished lesson can stay visible for up to 5 minutes |

### 7.2. Challenges Encountered & Solutions

#### Challenge 1: Disabled users stayed logged in

- **Problem:** Disabling an account blocked new logins, but someone already logged in kept their access.
- **Solution:** Active sessions are recorded at login. Disabling an account expires that person's sessions, and a filter refuses their next request.
- **Result:** An integration test logs a user in, disables them and checks that the old session is refused.

**TODO:** This was drafted from the code. Rewrite it in your own words: what did you notice first, and what did you try?

#### Challenge 2: Running Flyway migrations on TiDB

- **Problem:** The hosted database is TiDB Cloud, which is compatible with MySQL but is not MySQL. Flyway's documentation lists a separate TiDB module, but that module stopped at version 10, and the project uses Flyway 12, which has no TiDB support at all.
- **Solution:** Instead of adding a module that would not match Flyway 12, I checked the migrations for features TiDB handles differently and ran the API against TiDB once from my own machine. TiDB presents itself as MySQL 8, so Flyway's MySQL support applied both migrations. The connection also requires TLS with a checked certificate, so the API refuses to start if the connection is not encrypted.
- **Result:** Both migrations applied on TiDB, and the hosted API reports healthy. One difference to remember: TiDB hands out `AUTO_INCREMENT` IDs in batches, so the code looks roles up by name, never by number.

#### Challenge 3: Testing a sign-in that happens on the server

- **Problem:** The log in form's tests answer the API's replies themselves, so they run in CI without an API. The admin area could not be tested that way: it asks the API who is signed in from the website's server, and the browser test tool only catches requests the browser makes. CI had no API or database to answer instead.
- **Solution:** The website job in CI now starts a throwaway MySQL 8.0 database and the real API before the browser tests, and waits until the API reports healthy. The sign-in test reads the admin's details from the same throwaway secrets the API uses, never from the code. On a developer's machine it skips itself, with a reason, when the API is not running, but in CI it never skips.
- **Result:** Every pull request signs in, checks the admin page for accessibility problems and signs out, at four screen sizes, through the same path a visitor uses.

**TODO:** This was drafted from the code. Rewrite it in your own words, and add what surprised you.

#### Challenge 4: Keeping a secret out of error reports

- **Problem:** The website passes every request on to the API with two headers of its own: a shared secret that proves the request came through the website, and the visitor's address. When I added Sentry, its Spring Boot module attaches a request's headers to each error report. With personal data switched off it removes the headers it recognises as sensitive, such as cookies, but it had no way to know about these two, so every error report would have sent the shared secret and a visitor's address to an outside service. The website's Sentry package went further: its current version collects addresses, cookies and headers unless told not to.
- **Solution:** Rather than list the headers to hide, which a header added later could slip past, every error report has all of its headers, cookies, body, query string and user details removed just before it is sent, in both the API and the website. The website's data collection settings are also switched off, as a second layer. Only unexpected errors are reported: mistakes a visitor can fix, such as a wrong password, never are.
- **Result:** A test fills an error report with a fake secret, address, cookie and password and checks that none of them survive; another checks that a failed login reports nothing. In the browser, a deliberate error with a session cookie and an email in the page address produced a report containing neither.

**TODO:** This was drafted from the code. Rewrite it in your own words, and say how you felt when the leak turned up.

#### Challenge 5: A page the build tried to draw without the API

- **Problem:** After I added the Learn page, Vercel's build failed with "fetch failed". While building, Next.js draws pages in advance when it can. The Learn page asked the API for its filter choices before reading the page's address, so Next.js treated it as a fixed page and called the API during the build, which Vercel's build cannot reach. CI hadn't caught it, because there the API is started before the website is built.
- **Solution:** The page reads its address first. Its content depends on the address (`?area=…`), and reading it tells Next.js the page must be drawn for each visit, so the build never calls the API. The API's answers are still kept for 5 minutes.
- **Result:** I rebuilt the failing commit with only that change, in a clean copy of the repository and with the API unreachable on purpose, and the build passed.

**TODO:** This was drafted from the work. Rewrite it in your own words, and add what you thought when the build failed.

#### Challenge 6: Dragging on an Android tablet

- **Problem:** I edit lessons on an Android tablet, so before choosing a drag and drop library I tried it on a throwaway page there. Dragging worked, but as soon as I picked a block up by its grip, the block jumped sideways by half its width. The library's own notes explained why: Android always centres the browser's drag picture under the finger, whatever the page asks for, so a block grabbed near its edge moves under the finger's centre.
- **Solution:** A smaller drag picture did not help, because it was still centred. Instead, the editor hides the browser's picture and draws its own copy of the block, placed where the block was and moved with the finger from the point it was grabbed. I also moved the grip to the right of each block, so my finger no longer covers the block while dragging.
- **Result:** On the tablet, a block now stays exactly where I grabbed it. The library choice and this fix are recorded in ADR-0018.

**TODO:** This was drafted from the work. Rewrite it in your own words, and add how it felt to find the problem on your own device before building on it.

#### Challenge 7: A drag test that dropped nowhere

- **Problem:** The browser test for dragging a block passed nothing: the block never moved, though dragging worked by hand. My first guess was that the text boxes inside each block were swallowing the drop, and I added a change to stop them.
- **Solution:** Instead of trusting the guess, I logged what the browser saw during the drag. The drop point was below the bottom of the window, so there was nothing under the pointer to drop on: Playwright's drag jumps straight to its target without scrolling, as a person's drag would. A second test then proved that dropping over a text box works, so I removed my first change again, and the test now scrolls first and moves the pointer in steps.
- **Result:** The editor kept only the code it needs, and the drag tests pass at all four screen sizes.

**TODO:** This was drafted from the work. Rewrite it in your own words.

#### Challenge 8: Keeping quiz questions' IDs while saving as you type

- **Problem:** ADR-0019 says every quiz question and answer keeps its ID, so a learner can later save a question and find it again. But the editor saves a whole quiz at a time, and a question added in the browser has no ID until the API creates one. If the editor kept sending it without an ID, the API would treat it as new every time: it would delete the old row and make another, so the ID would change with every keystroke.
- **Solution:** Adding or removing a question or answer is saved at once, and the editor takes the new IDs from the API's reply. Anything typed while that save was on its way is kept, matched by ID. Typing still waits for a pause before saving. While writing this I noticed a second trap: choosing the correct answer saves at once, before React has drawn the page again, so a save that read the page's state would have sent the previous answer. Each save now sends the block's newest copy, kept as it changes.
- **Result:** The tests show a question keeping its ID through renames, added answers and a new question placed before it, and the API refuses an edit that names an ID the quiz doesn't have, asking the editor to reload.

**TODO:** This was drafted from the work. Rewrite it in your own words.

**Candidates for challenges 9-10:** the 403 errors in the PATCH tests, changing user IDs to UUIDs, letting people recover a deleted account, saving the order of dragged blocks, and the duplicate web address that only appeared when two browser tests saved at the same moment.

### 7.3. Lessons Learned & Key Takeaways

**Milestone 1 and the tooling branches**

- **Connecting the API to a database:** I learned how the API finds its database through environment variables, how Flyway builds the tables from versioned migrations, and how to require an encrypted, verified connection to the hosted TiDB database. Now I keep every connection setting out of the code and never weaken the security settings on the hosted site.
- **Docker:** I learned to run MySQL in a container for development and to give the tests a fresh, throwaway database on every run with Testcontainers. Now my tests can delete accounts safely, because they never touch real data.
- **Testing:** I learned to write unit tests with JUnit and Mockito, test endpoints with MockMvc, enforce the architecture with ArchUnit, measure coverage with JaCoCo, and run all of it on every pull request with GitHub Actions. Now each feature ships with its tests, and a broken rule fails the build before it can merge.
- **Prettier:** I learned to format the website's code automatically, including sorting Tailwind classes, and to have CI check the formatting. Now style never comes up in review, and every file looks the same.

**Milestone 2: Design basics**

- **Tailwind CSS theme:** I learned to set up Tailwind's theme as design tokens: the palette, fonts, corner radii, shadows, breakpoints and heading sizes, with Tailwind's own defaults switched off. Now every color and size comes from one file, and a value outside the design cannot slip in.
- **Browser and accessibility testing:** I learned to test the website in a real browser with Playwright at four screen sizes, and to check every page for accessibility problems with axe. Now a layout that breaks on a phone, or text without enough contrast, fails the pull request.

**Milestone 3: Admin login**

**TODO:** What did you learn while building the log in page and the admin area? For example: route groups, Server and Client Components, checking a session on the server, or testing with and without the API. Tell me in a few words and I will draft the lines, as for the milestones above.

**Security baseline**

- **Monitoring:** I learned to set up error monitoring with Sentry and uptime checks with UptimeRobot. The uptime checks also keep the free API awake, so visitors no longer wait for it to start. Now errors and outages reach me before a visitor has to report them.
- **Logging that protects people:** I learned to give every request an ID that appears on each log line, to log security events such as failed logins, and to keep passwords, tokens and full emails out of the logs and out of error reports. Now the logs help me investigate a problem without exposing anyone's information.
- **Deny by default:** I learned why the API should refuse any path that is not on its list of allowed ones, and to write the tests that prove unknown paths are refused while the listed ones still work. Now a new endpoint stays closed until I open it on purpose.
- **Security headers:** I learned what each security header does, including the content security policy, which tells the browser where scripts and connections may come from, and to test that every response carries them. Now the browser itself blocks framing and scripts from other sites.

**Milestone 4: Lessons**

**TODO:** What did you learn while building lessons? For example: JPA relationships and join tables, paging and filtering in one query, keeping a page's filters in its address, caching public pages, writing browser tests against the real API, or the Vercel build that failed. Tell me in a few words and I will draft the lines, as for the milestones above.

**Milestone 5: Lesson editor and reader**

**TODO:** What did you learn while building the editor and reader? For example: storing each block type in its own table with JPA inheritance, one JSON shape chosen by a `type` field, keeping a published copy apart from the drafts, saving as you type, drag and drop on touch screens, or turning Markdown into safe React elements. Tell me in a few words and I will draft the lines, as for the milestones above.

**TODO:** Add an "I expected..." opening to any line, and a line of your own for anything else you learned.

---

## 8. Results & Impact

**Later.** Use real numbers only, and compare them with the goals in 2.2.

| Measure | Before | After | How measured |
|---|---|---|---|
| Testers who find the right first lesson | | | User testing |
| Time to publish a lesson | | | Timed by the author |
| Published lessons and articles | | | Database |
| Monthly visitors | | | Privacy-friendly analytics, if added |

---

## 9. Current Stage & Future Development

### 9.1. Current Development Stage

- **Core system state:** The account API is built, with known gaps. Lessons are built from database to screen, including their sections and blocks: the admin writes them in a block editor, previews and publishes them, and anyone can find and read them. The learning blocks are built: key words, shown in a vocabulary list beside the lesson; images, stored in Cloudinary; and quizzes, answered inside the lesson. Courses and articles are not built yet.
- **Foundation:** Roles, migrations, security rules, monitoring and the test setup are ready for content features to build on.

### 9.2. Current Capabilities & Limitations

| Area | Current capability | Limitation |
|---|---|---|
| Accounts | Register, log in, delete | No screens; details cannot be changed |
| Admin | Sign in and out in a browser; write, publish, unpublish, archive and restore lessons; view, disable and enable users through the API | No user management screens; cannot delete users or lessons |
| Content | Lessons with an area, languages and tools, "In short", and sections of heading, text, code, key word, image and quiz blocks, published as a separate copy | No courses or articles yet; quiz answers are not saved |
| Website | Design system, page shell, home page, admin log in, the admin lesson screens with the block editor and preview, the Learn page and lesson pages | An unpublished lesson stays visible for up to 5 minutes |
| Security and monitoring | Security headers, logging, error reports, uptime checks, visitor counts | Firewall bot protection only records bots so far; the free API host's hours are almost all used keeping it awake |

**Readiness vs. UI gap:** Signing in and out works in the browser. The other account features exist only in the API until learner accounts in milestone 11.

### 9.3. Future Development Objectives

- **Technical:** Deliver complete features from database to screen, with automated checks on every change.
- **Professional:** Record decisions clearly and practice a pull-request workflow.
- **Product:** Publish a first course and keep adding to it.
- **UI/UX and long term:** Guide learners through full paths, then support mobile.

### 9.4. Future Technical Scope

- **Architecture and infrastructure:** Hosting, backups, automated builds
- **Core features:** Flashcards, tests, learning paths, progress
- **Discovery:** Search, subjects and related content
- **UI/UX:** Accessibility testing and a mobile app
- **Research:** Learner interviews and user testing

### 9.5. Planned Deliverables & Timeline

| Phase | Deliverables | Target date | Status |
|---|---|---|---|
| 1. Foundation | Safe login, design basics, admin login, security baseline | December 2026 | Done (2026-12-25) |
| 2. Content | Courses, lessons, block editor, articles, key words, images, lesson quizzes | **TODO** | In progress: lessons done (milestone 4, 2026-12-27); lesson editor and reader done (milestone 5, 2026-12-28); learning blocks done (milestone 6, 2026-12-30: key words, images, quizzes); home page done (2026-12-31) |
| 3. First release | Security fixes, hosting, backups | **TODO** | Planned |
| 4. Study tools and accounts | Flashcards, learner accounts, highlight to flashcard, progress | After launch | Planned |
| 5. Finding the way | Search and learning paths | After launch | Planned |

The [roadmap](../planning/roadmap.md) breaks these into milestones with "done when" checks.

### 9.6. Expansion Options & Trade-Off Analysis

A future decision: how to support phones beyond the responsive website. React Native is the current plan; an installable website is the simpler alternative.

| Criteria | Installable website | React Native app |
|---|---|---|
| Cost | Low | Higher, including app store fees |
| Complexity | Low | A second application to maintain |
| Platform reach | Modern browsers | iOS and Android stores |
| Fit with current code | Reuses the website | Reuses the API |

This does not need settling before the first release.

### 9.7. Future Improvements to UI & Data Management

- **Progress dashboard:** Show what is finished and what comes next.
- **Navigation:** Suggest related lessons and missing prerequisites.
- **Backup and export:** Protect written content and allow it to be exported.

### 9.8. Risks

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Scope keeps growing | High | High | Keep to the MVP table; new ideas go to "Later" |
| The block editor takes longer than expected | High | Medium | Start with three block types, then add key words, images and quizzes in that order |
| The site launches and looks empty | Medium | Medium | Publish one short course and one article before sharing it |
| A security mistake | Medium | High | Fix known gaps before launch; keep registration closed |
| Written content is lost | Low | High | Automatic backups and a tested restore |
| A lesson contains mistakes | Medium | Medium | Cite sources and make corrections easy |

---

## 10. Conclusion

**Later.** Write this after the first release.

### 10.1. Project Summary

Problem, solution, stack and key numbers from Chapter 8.

### 10.2. Skills Demonstrated

Likely areas: API design, relational data modeling, application security, automated testing, frontend development, accessibility and technical writing. Include only those the finished project proves.

### 10.3. Next Steps

Three to five immediate steps, then short-, mid- and long-term milestones.

---

## Appendix

### Glossary

- **API:** The part of the system that other programs send requests to.
- **Block:** One editable piece of a page, such as a heading or code sample.
- **CSRF:** An attack that makes a logged-in person's browser send a request they didn't intend.
- **Migration:** A versioned change to the database structure.
- **Session:** The server's record that someone is logged in.
- **Slug:** The readable part of a web address, such as `spring-boot-fundamentals`.

### References & Resources

**TODO:** Add the documentation and tutorials you actually used.

### Links

- [Repository](https://github.com/AllisonG399/AbodeBase)
- [Roadmap](../planning/roadmap.md)
- [Decision records](../decisions/README.md)
- Design files: [site mockup](../design/style-options.html), [block editor mockup](../design/block-editor.html)
- Live site and video: to come
