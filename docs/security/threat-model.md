# Threat model

What AbodeBase protects, who might attack it, and what stops them. Kept short on purpose: one page, updated when a feature changes what is at risk.

Last reviewed: 2026-12-23, before milestone 4.

## 1. Assets

What would hurt if it were stolen, changed or made unavailable.

| Asset | Why it matters | Where it lives | Exists now? |
|---|---|---|---|
| The admin account and its session | Whoever controls it can publish, change or delete any content and disable any user | `users` table (password as a BCrypt hash); the session in the API's memory and the browser's cookie | Yes |
| Learner emails and password hashes | Personal data; people reuse passwords, so a leak hurts them elsewhere too | `users` table | From milestone 11 |
| Published lessons and articles | Readers trust them to be correct and safe to open: changed content could teach something wrong, or run a script in every reader's browser | A published lesson's details (title, "In short", area, languages) from milestone 4, kept by the website for 5 minutes; `published_content`, read by the public pages, from milestone 5 | Now |
| Drafts | Unfinished work, not meant to be seen; losing it costs hours of writing | Draft lessons' details from milestone 4; the block tables, edited in the admin area, from milestone 5 | Now |
| Secrets | The database password, the proxy secret and the admin password give direct access to the data or let someone pose as the website; later the Cloudinary keys and an email service | Render and Vercel settings, GitHub Actions secrets, the owner's password manager; never in the repo | Yes |
| The database as a whole | Holds every account and every word of content; a deletion with no backup is permanent | TiDB Cloud (hosted), MySQL in Docker (local, throwaway data) | Yes; backups from milestone 9 |
| The site staying up | Readers cannot learn from a site that is down, and the free plans have small limits that heavy traffic can use up | Vercel, Render and TiDB free plans | Yes |
| Source code, CI and dependencies | The repo is public: anyone can read it, so it must hold no secrets, and a harmful package or workflow change would reach the live site | GitHub, npm and Maven packages, GitHub Actions | Yes |
| Uploaded images and the Cloudinary account | A harmful file could reach every reader, and a misused account could use up the free storage | Cloudinary; only the ID, URL, size, description and caption in the database | From milestone 6 |
| Learners' flashcards and progress | Their own work and study history: private to them, and frustrating to lose | Flashcard and progress tables | From milestones 10–12 |

## 2. Attackers and entry points

### Who might attack

| Attacker | What they want | How likely |
|---|---|---|
| Automated bots | Any site that accepts a password, or has a known weak spot: they try leaked passwords and scan for common admin and debug addresses | Certain: every public site gets this within days |
| A curious visitor | To see what happens if they open `/admin`, change a request in the browser's developer tools, or paste a script into a field | Likely |
| A signed-in learner (from milestone 11) | Someone else's flashcards or progress, or the admin's powers | Possible once accounts open |
| Someone holding a stolen password or secret | Leaked from another site the owner uses, phished, or committed by mistake | Unlikely, but the damage is the highest |
| A harmful or broken package | A library or GitHub Action that is taken over, or has a known security bug | Unlikely for any one package, likely across hundreds over time |

Out of scope: attackers with the resources of a government, and staff at the hosting companies. A free-tier learning site cannot defend against them, and holds nothing that would interest them.

### Entry points

The doors into the system. Each attack below comes in through one of them.

| Entry point | What is behind it |
|---|---|
| The log in form (`/api/auth/login`), and later registration and password reset | Accounts, and the admin's powers |
| The website's `/api` passthrough | Every API endpoint |
| The API's own address on Render | The same endpoints, reachable directly without the website, so the API must never trust the website to have checked anything; also any path outside `/api`, such as Actuator and the API docs |
| The admin pages (`/admin`) | The admin area; the API still checks every admin request |
| Content shown to readers | Text, links and later images in every reader's browser |
| Image uploads (from milestone 6) | Cloudinary, and every reader who later sees the image |
| The GitHub repository, pull requests and CI | The code that is deployed, and the CI secrets |
| The owner's accounts at GitHub, Vercel, Render, TiDB and later Cloudinary | Everything: settings, secrets, deployments and the data |

## 3. Likely attacks

| # | Attack | Through | Harms | When |
|---|---|---|---|---|
| A1 | **Credential stuffing and password guessing:** trying leaked or common passwords on the log in form | Log in form | Admin account, learner accounts | Now |
| A2 | **Session theft:** stealing the session cookie to act as the admin without the password | Content (through A4), an unencrypted connection | Admin account | Now |
| A3 | **Cross-site request forgery (CSRF):** another website makes the signed-in admin's browser send a request, such as deleting a course | Any other website the admin visits | Admin account, content | Now |
| A4 | **Cross-site scripting (XSS) through content:** a script hidden in a lesson, a `javascript:` link or raw HTML runs in readers' browsers | Content shown to readers | Readers, admin session, published content | Now (milestone 5) |
| A5 | **Broken access control:** calling an admin endpoint directly, or changing an ID in a request to reach someone else's data | `/api` passthrough, the API's own address | Admin powers, learner data, drafts | Now; more endpoints from milestone 4 |
| A6 | **Injection:** text in a field that the database runs as a command (SQL injection) | Any input | Database | Now |
| A7 | **Upload abuse:** an SVG or a disguised file that carries a script, a huge file, or a photo that reveals a location | Image uploads | Readers, Cloudinary account | From milestone 6 |
| A8 | **Leaked secret:** a password or key committed to the public repo, printed in a log or shown in an error message | Repository, logs, error responses | Secrets, database | Now |
| A9 | **Harmful or vulnerable dependency** | Packages and GitHub Actions | Everything that is deployed | Now |
| A10 | **Flooding:** so many requests that the free plans run out or the site slows to a stop | Any public address | The site staying up | Now |
| A11 | **Clickjacking:** the site loaded invisibly inside another page, so a click there presses a button on AbodeBase | Any other website | Admin account | Now |
| A12 | **Spoofed visitor address:** sending a fake address header to dodge the rate limits | The API's own address | Rate limits (and so A1) | Now |
| A13 | **Account enumeration:** learning which emails have accounts from registration or reset messages | Registration, password reset | Learner privacy | From milestone 11 |
| A14 | **Hosting or GitHub account takeover** | The owner's accounts | Everything | Now |
| A15 | **Losing data by mistake:** a wrong migration, a deleted table, or the free database being removed | The owner, the hosts | Database, drafts | Now |

## 4. Defences

What stops each attack today, what is already planned, and what is missing. A gap is something no milestone covers yet; section 5 adds each one to the roadmap.

| # | In place today | Planned | Gap |
|---|---|---|---|
| A1 | 5 failed logins per username and address in 15 minutes; BCrypt; the same message for every failed login; registration switched off; an admin password used nowhere else; failed logins and limit hits logged with the visitor's address and a masked email, and a request ID on every line; a Vercel Firewall rule allowing 10 log in requests a minute from each address through the website (2026-12-24) | The privacy policy says addresses are kept in logs for security events only (milestone 11); limits that survive restarts (gap 12, milestone 9); admin two-factor login (milestone 9) | None |
| A2 | Session cookie `HttpOnly`, `Secure` and `SameSite=Lax`; a new session ID at login; 4 hours idle timeout; logging out ends the session; HSTS and a content security policy from the website and the API (ADR-0013), checked by tests | None needed | None |
| A3 | A CSRF token on every POST, PUT, PATCH and DELETE, replaced at login; `SameSite=Lax` | None needed | None |
| A4 | Lesson text is simple Markdown parsed into a tree and drawn by React, so HTML typed into a lesson is shown as text (milestone 5); a link is only made for `http`, `https` or a path on this site, so `javascript:` and `data:` addresses stay plain text, with parser tests and a browser test; the build fails if `dangerouslySetInnerHTML` is used (ESLint `react/no-danger`); a content security policy that allows no outside scripts (ADR-0013); only the admin writes content; key words, image descriptions and captions, and quiz questions, answers and explanations are plain text that React escapes, and image uploads are checked by their contents (milestone 6) | None | None |
| A5 | Spring Security requires the admin role for `/api/admin/**`; deny by default, so any path not listed in `SecurityConfig` is refused, with tests; tests for 401 and 403; the website's `requireAdmin()` only decides which page is shown; the lesson endpoints (milestone 4) have 401, 403, missing CSRF and unknown ID tests, only GET is open under `/api/lessons`, and drafts and archived lessons answer "Lesson not found." exactly like unknown ones; the section and block endpoints (milestone 5) find a section or block only through the lesson in the address, so another lesson's ID answers "not found" like an unknown one, with tests | 401, 403 and unknown-ID tests with every endpoint; learners kept out of each other's flashcards, with tests (milestone 12) | None |
| A6 | Spring Data JPA sends values separately from the query; input validation | Length limits on every new text field (every milestone) | Email length (gap 10, milestone 11) |
| A7 | Only the admin can upload (`/api/admin/**`), with a CSRF token. A file is taken only as PNG, JPEG or WebP by its first bytes, never its name or claimed type, so SVG is refused; at most 4 MB, refused before it is read; at most 30 uploads an hour; Cloudinary stores a processed copy (`c_limit,w_2400,h_2400`), which removes GPS and other photo details; the key stays in the API; an image is deleted from Cloudinary once neither a draft nor a published copy uses it, with a nightly clean-up for uploads left behind | The upload limit is in memory (gap 12) | None |
| A8 | Secrets only in the hosts' settings and GitHub secrets; secret scanning and push protection on the repo; errors never include internal details; Swagger UI off when hosted; logs mask emails and never hold passwords, tokens or CSRF values, checked by `LoggingTest`; Sentry error reports carry no request headers, cookies, bodies or user details, so the proxy secret and visitors' addresses never leave the API (`SentryConfigTest`, ADR-0014); the website's Sentry collects no IP addresses, cookies, headers, bodies or query strings and sends through its own address (checked in a browser on 2026-12-24); Vercel Web Analytics uses no cookies, never counts `/admin`, and sends page addresses without the part after `?` or `#` | None needed | None |
| A9 | Dependabot alerts, security updates and weekly updates; exact versions in `package.json`; lock files; CI on every update; GitHub Actions pinned to a commit and the API's Docker images and the local MySQL image pinned to a digest, kept current by Dependabot (2026-12-24) | None | The CI MySQL service and the Testcontainers image use the `mysql:8.0` tag, because Dependabot cannot update them; they hold only throwaway data and throwaway CI secrets, and nothing from them is deployed |
| A10 | Login and registration limits; the hosts' own protection against floods; Vercel Firewall (2026-12-24): bot and AI bot protection in log mode, 10 log in requests a minute from each address, and Attack Challenge Mode ready for emergencies, all on the website's address only; UptimeRobot checks the API's health and the website's home page every 5 minutes and emails the owner when either fails, which also keeps the free API awake (2026-12-24, ADR-0014); Sentry reports unexpected errors from both halves (live 2026-12-25) | Bot protection moved from log mode to challenge once its log is checked; search and upload limits (milestones 6 and 13); a small load test (launch audit) | No general limit on other endpoints, and no plan for when a free plan runs out |
| A11 | `frame-ancestors 'none'` in the content security policy and `X-Frame-Options: DENY`, on the website and the API (ADR-0013), checked by `e2e/security-headers.spec.ts` and `SecurityHeadersTest` | None needed | None |
| A12 | The website sends the visitor's address with a shared secret; the API trusts the address only with that secret (`ClientIpService`) | None needed | None |
| A13 | Failed logins give the same message | Registration and password reset reveal nothing about which emails have accounts (milestone 11) | None |
| A14 | Strong, unique passwords in a password manager; two-factor login with an authenticator app on the owner's GitHub, Vercel, Render and TiDB accounts (2026-12-23) UptimeRobot and Sentry (2026-12-24), recovery codes kept in the password manager | Two-factor login on Cloudinary when it is set up (milestone 6) | None |
| A15 | Flyway migrations are never edited once applied; Hibernate only validates; tests run on a throwaway database | Backups with a tested restore (milestone 9) | None |

## 5. Gaps added to the roadmap

| Gap | Attack | Where it goes |
|---|---|---|
| Turn on two-factor login for the owner's GitHub, Vercel, Render and TiDB accounts | A14 | Done 2026-12-23 |
| Pin GitHub Actions to a commit and Docker base images to a digest, kept current by Dependabot | A9 | Done 2026-12-24 |
| Turn on what Vercel Firewall offers on the free plan; it guards the website and its `/api` passthrough, but not the API's own Render address | A1, A10 | Done 2026-12-24; bot protection still in log mode |
| Decide how to limit requests to the rest of the API, and what happens when a free plan runs out | A10 | Release hardening (milestone 9) |
