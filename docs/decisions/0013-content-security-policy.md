# ADR-0013: A fixed content security policy, set in the Next.js config

- **Status:** Accepted
- **Date:** 2026-12-23
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0005, ADR-0006, ADR-0007, ADR-0009

## 1. Context

The threat model (`docs/security/threat-model.md`) lists cross-site scripting through content (A4) and clickjacking (A11) among the likely attacks. A content security policy (CSP) is a response header that tells the browser which scripts, styles, images and connections a page may use, and whether other sites may frame it. It is a second line of defence: if a script ever reached a page, the browser would refuse to run it.

Next.js writes small inline scripts into every page, so a strict policy has to allow those and nothing else. The Next.js 16 guide offers three ways to do that, and they affect how pages are rendered:

- **Nonces** need every page to be rendered on each request.
- **Hashes** (Subresource Integrity) keep pages static, but the feature is marked experimental.
- **A fixed policy** keeps pages static, but must allow inline scripts.

The roadmap planned nonces through `src/proxy.ts`. Milestone 4 plans to build published pages in advance and refresh them on publish, so that they load fast and still work while the free API sleeps (ADR-0005). Nonces would rule that out.

Who can put content on a page matters too. Lessons and articles are written only by the admin. Learners' own flashcards (milestone 12) are shown only to the learner who made them. Content is stored as simple Markdown and rendered by React, never as raw HTML (ADR-0006).

## 2. Decision Drivers

- Published pages stay buildable in advance and cacheable, so they load fast and work while the API sleeps
- A real defence against framing, plugins, foreign scripts and connections to other sites
- A clear defence against scripts in content, sized to who can write content
- No experimental framework features in the security of the live site
- Easy to strengthen later, with the conditions for doing so written down
- Free hosting (ADR-0005)

## 3. Options Considered

### Option A: Nonces, generated in `src/proxy.ts`

A new random value on every request; only scripts that carry it may run.

#### Advantages

- The strongest protection: an injected inline script cannot run
- Fully supported by Next.js 16

#### Disadvantages

- Every page must be rendered on each request: nothing can be built in advance or served from Vercel's cache
- While the free API sleeps, a reader can wait up to a minute for a lesson
- Each visit uses server time on Vercel and requests on the API and TiDB, so cost grows with every reader
- Not compatible with Partial Prerendering

### Option B: A fixed policy in `next.config.ts`

One policy for every page, allowing the page's own inline scripts.

#### Advantages

- Pages can still be built in advance and cached
- Still blocks framing, plugins, scripts and connections from other sites, foreign form targets and the `<base>` trick, and forces HTTPS
- Simple: one header, no change to rendering

#### Disadvantages

- An inline script that somehow reached a page would be allowed to run, so this relies more on the other defences against A4

### Option C: Hashes (Subresource Integrity)

Next.js fingerprints each script at build time; only matching scripts may run.

#### Advantages

- Strong, like nonces, while pages stay static and cacheable

#### Disadvantages

- Marked experimental in Next.js 16: "may change or be removed"
- Cannot cover scripts created at request time

## 4. Decision

**Option B: a fixed content security policy, set for every page in `next.config.ts`.** Option A is rejected for now because its cost falls on every reader on every visit, while the risk it removes is small: an attacker would need both control of the content and a flaw in how it is displayed. Option C is rejected for now because it is experimental.

The policy:

| Directive | Value | Why |
|---|---|---|
| `default-src` | `'self'` | Anything not listed comes only from the site itself |
| `script-src` | `'self' 'unsafe-inline'`, plus `'unsafe-eval'` in development only | Next.js's own inline scripts; React needs `eval` only in development |
| `style-src` | `'self' 'unsafe-inline'` | Inline styles that Next.js and fonts add |
| `img-src` | `'self' data: blob:` | Adds Cloudinary's address in milestone 8 |
| `font-src` | `'self'` | `next/font` serves the fonts from the site |
| `connect-src` | `'self'` | The browser talks only to the site, which passes `/api` on (ADR-0009) |
| `object-src` | `'none'` | No plugins |
| `base-uri` | `'self'` | Stops an injected `<base>` tag redirecting links |
| `form-action` | `'self'` | Forms can only post to the site |
| `frame-ancestors` | `'none'` | No other site can frame AbodeBase (A11) |
| `upgrade-insecure-requests` | | Any `http` address is loaded over `https` |

Scripts in content are kept out by other means, which become required:

- React's `dangerouslySetInnerHTML` is never used. ESLint's `react/no-danger` rule fails the build if it is.
- Content is simple Markdown, never raw HTML, and links allow only `http` and `https`, with tests (milestone 6).

**Revisit this decision when any of these happens:**

1. Content written by one person becomes visible to other people, for example shared flashcards or the Friends feature: move to Option C, or Option A if C is still experimental.
2. Next.js marks Subresource Integrity as stable: move to Option C.
3. A way to inject a script into a page is found: strengthen straight away.
4. AbodeBase moves to paid hosting with an API that never sleeps: reconsider Option A, whose largest cost would then be gone.

## 5. Consequences

### Positive

- Published pages can be built in advance and cached, as milestone 4 plans
- Framing, plugins, foreign scripts and connections to other sites are blocked on every page
- The trade-off and the conditions for changing it are written down, not left to memory

### Negative / Trade-offs

- An inline script that reached a page would run; the policy does not stop it
- `'unsafe-inline'` makes some security scanners mark the policy as weak, which needs explaining

### Risks and Mitigations

- **A flaw in how lessons are displayed lets HTML through:** tests with `<script>`, raw HTML and `javascript:` links (milestone 6), and the `react/no-danger` lint rule
- **The admin account is taken over and content changed:** a strong password, rate limits and two-factor login (milestone 9); a policy would not prevent most of that harm anyway
- **A new service is added without updating the policy:** the browser blocks it, so the gap shows up at once in testing; adding Cloudinary or analytics includes updating the policy

## 6. Implementation Notes

- Set the header with `headers()` in `web/next.config.ts`, for every path, as the Next.js 16 guide shows under "Without Nonces"; the other website security headers go in the same place.
- Turn on `react/no-danger` in `web/eslint.config.mjs`.
- When Vercel Web Analytics is added, check the addresses it uses and add them to the policy.
- The API's own responses are JSON, not pages; their headers are set separately in Spring Security.
- A Playwright test checks that the header is present on the website's pages.

## 7. References

- Relevant documentation: the Next.js 16 guide `node_modules/next/dist/docs/app/guides/content-security-policy.md` in `web/`
- Related ADRs: ADR-0005 (free hosting), ADR-0006 (draft and published content), ADR-0007 (images), ADR-0009 (website to API connection)
- External technical references: MDN, [Content Security Policy](https://developer.mozilla.org/docs/Web/HTTP/CSP); OWASP, [Content Security Policy Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Content_Security_Policy_Cheat_Sheet.html)
