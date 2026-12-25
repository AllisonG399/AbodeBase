# ADR-0014: Free error monitoring, uptime checks and visitor analytics

- **Status:** Accepted
- **Date:** 2026-12-24
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0005, ADR-0009, ADR-0013

## 1. Context

The API now logs security events with a request ID, but nobody reads the logs unless something already seems wrong. A failure on the hosted site would be noticed only when a visitor says so, and the threat model (`docs/security/threat-model.md`, A10) has no early warning that the site is down.

The free Render plan (ADR-0005) stops the API after 15 minutes without a request and takes about a minute to start again. Render gives each account 750 free hours a month, and only a running service uses them. One service kept running all month uses 720 to 744 hours. Running out suspends every free service on the account until the next month.

There are also no visitor numbers, so the success measures in case study 2.2 cannot be checked.

Any service added must be free, must not send learners' personal details anywhere, and must work with the fixed content security policy (ADR-0013), which allows connections only to the site itself.

## 2. Decision Drivers

- Hear about errors and outages before a visitor reports them
- Free plans only (ADR-0005)
- No passwords, emails, cookies or tokens sent to an outside service, the same rule as the logs
- The content security policy stays `connect-src 'self'` where possible
- Visitors should not wait a minute for the API to wake
- Little code, and easy to remove

## 3. Options Considered

### Option A: Sentry for errors, UptimeRobot keeping the API awake, Vercel Web Analytics

#### Advantages

- An email with the error and the line of code for both the API and the website
- Outages are reported within 5 minutes, and the API never sleeps, so the first visitor never waits
- Visitor numbers with no cookies, from the host already in use
- All free: Sentry Developer (5,000 errors a month, one user), UptimeRobot (50 checks every 5 minutes, commercial use allowed), Vercel Web Analytics on Hobby (50,000 events a month)

#### Disadvantages

- Three more accounts to protect (threat model A14)
- The most code of the three options: a Sentry SDK in each half, set up so that it sends nothing personal
- The API uses nearly all of Render's free hours, so a second free Render service would need a paid plan (about $7 a month per service)
- Analytics stops counting for the rest of the month past 50,000 events

### Option B: Logs and an uptime check only

#### Advantages

- No new SDKs or code
- One new account instead of three

#### Disadvantages

- No alert when the API returns a 500 or a page breaks in the browser; errors are found only by reading Render's and Vercel's logs
- Browser errors are not recorded anywhere

### Option C: Let the API sleep and show a "waking up" message

#### Advantages

- Uses Render's free hours only when people visit, leaving room for another free service

#### Disadvantages

- The first visitor after a quiet spell waits about a minute
- An uptime check on the API would keep it awake, so only the website could be checked, and an API outage would go unnoticed
- In-memory sessions are lost every time it sleeps

## 4. Decision

**Option A.** Option B is rejected because errors would still reach the owner only through a visitor. Option C is rejected because waiting a minute is the worst first impression for a learning site, and because it rules out checking the API at all.

- **UptimeRobot** checks the API's Render address at `/actuator/health` every 5 minutes, and the website's home page. It emails the owner when either fails. The health check includes the database, so a TiDB outage is caught too. These checks keep the API awake.
- **Sentry** has one project for the API and one for the website. Each reads its address (the DSN) from an environment variable and does nothing when it is unset, so local runs, tests and CI send nothing.
- **Vercel Web Analytics** counts page views on the website. It sets no cookies, and its script and reports go to the site's own address (`/_vercel/insights/...`), so `'self'` already allows them.

**Privacy rules for Sentry**, matching the logging rules:

- Default personal data is off (`sendDefaultPii: false` and `send-default-pii: false`).
- No request bodies, cookies or headers, and no user email or username. A user ID may be attached.
- "Prevent storing of IP addresses" is on in both projects.
- Session Replay is off.
- Only unexpected errors are sent. Mistakes a user can fix (400, 401, 403, 429) are not errors.
- Each API event carries the request ID, so it can be matched with the log lines.

**Revisit this decision when any of these happens:**

1. A second service is needed on Render: pay for one of them, or let one sleep.
2. Sentry's 5,000 errors or Vercel's 50,000 events run out in a month.
3. Learner accounts open (milestone 11): name all three services in the privacy policy.
4. Any of the three free plans changes its terms or limits.

## 5. Consequences

### Positive

- Errors and outages reach the owner first, with the request ID to find the matching logs
- Visitors never wait for the API to wake, and sessions are no longer lost to sleeping
- Visitor numbers to check the success measures, without a cookie banner
- The content security policy stays as ADR-0013 set it, apart from any change the Sentry tunnel turns out to need

### Negative / Trade-offs

- Three more outside services and accounts
- Render's free hours are almost all used by one service
- Sentry adds setup files to the website and wraps `next.config.ts`
- Free quotas can run out in a busy month, and then errors or visits go unrecorded until the next one

### Risks and Mitigations

- **Personal data reaches Sentry:** the privacy settings above, and a test that a failed login sends nothing to Sentry, like `LoggingTest`
- **One of the new accounts is taken over:** two-factor login on Sentry, UptimeRobot and the Vercel account already protected (A14)
- **The browser SDK is blocked by the content security policy:** Sentry's tunnel sends browser reports through the website's own address (`/monitoring`), so `connect-src 'self'` still holds; `e2e/security-headers.spec.ts` would show a blocked request
- **An error loop uses up Sentry's quota in a day:** Sentry's spike protection, plus email alerts on the first event of each new issue only
- **Render's hours run out anyway (a 31-day month uses 744):** the health check is the only thing keeping the API awake, so the uptime check can be paused if a month gets close

## 6. Implementation Notes

- **API:** `io.sentry:sentry-spring-boot-4` (the Spring Boot 4 module; check the latest version when adding it), configured in `application.yaml` from `SENTRY_DSN`. `GlobalExceptionHandler` catches every `Exception` and answers 500, so Sentry's own handler never sees those errors: the catch-all handler must report them itself. Copy the `requestId` from the logging context onto each event.
- **Website:** `@sentry/nextjs` with `tunnelRoute: "/monitoring"`, which `src/proxy.ts` (it matches only `/api/...`) does not intercept. The DSN is not a secret; a source-map upload token is, and it lives only in Vercel's settings if source maps are uploaded. Check Sentry's Next.js 16 and Turbopack guide first.
- **Analytics:** `@vercel/analytics` with `<Analytics />` in the root layout. Check what it loads in development and in a local production build, where `/_vercel/insights/` does not exist, so the console check in `e2e/security-headers.spec.ts` keeps passing.
- **Uptime:** UptimeRobot is set up in its own dashboard; no code.
- New environment variables go in `AGENTS.md`, and the threat model's A10 row moves to "in place".

## 7. References

- Relevant documentation: [Render free plan](https://render.com/docs/free); [Sentry pricing](https://sentry.io/pricing/); [Sentry for Spring Boot](https://docs.sentry.io/platforms/java/guides/spring-boot/); [Sentry for Next.js, build options](https://docs.sentry.io/platforms/javascript/guides/nextjs/configuration/build/); [UptimeRobot free plan](https://help.uptimerobot.com/en/articles/11604710-who-should-use-uptimerobot-s-free-plan); [Vercel Web Analytics limits](https://vercel.com/docs/analytics/limits-and-pricing) and [privacy](https://vercel.com/docs/analytics/privacy-policy)
- Related ADRs: ADR-0005 (free hosting), ADR-0009 (website to API connection), ADR-0013 (content security policy)
- External technical references: `docs/security/threat-model.md` (A10, A14)
