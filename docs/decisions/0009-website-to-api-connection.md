# ADR-0009: The browser reaches the API through the website

- **Status:** Accepted
- **Date:** 2026-12-16
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0005

## 1. Context

The website and the API run at different addresses: ports 3000 and 8080 locally, and Vercel and Render when hosted. Browsers limit requests and cookies between different sites, so a browser cannot log in yet. Login depends on a session cookie, which makes this a security choice as well as a technical one.

## 2. Decision Drivers

- Login works in every major browser
- The session cookie is as well protected as possible
- Few security settings that are easy to get wrong
- Works on the free hosting plans

## 3. Options Considered

### Option A: Through the website

The browser calls `/api/...` on the website, and Next.js passes the request to the API.

#### Advantages

- The cookie belongs to the website, so browsers treat it normally
- The cookie can use `SameSite`, which adds protection against forged requests
- No CORS rules are needed

#### Disadvantages

- The API sees the website's server as the sender of every request, which affects limits based on IP address
- Each request makes an extra stop

### Option B: Directly to the API

The browser calls the API's own address, and CORS rules list the sites that may do so.

#### Advantages

- Requests go straight to the API
- The API sees requests without the website's server in between

#### Disadvantages

- On the free Vercel and Render addresses the cookie comes from a different site, and some browsers block such cookies
- The cookie would need `SameSite=None`, leaving the CSRF token as the main protection against forged requests
- A CORS rule that is too loose could expose a signed-in user's data

## 4. Decision

Option A. Next.js only passes requests along. All business rules, permissions and CSRF checks stay in the Spring API.

The website's server also sends the visitor's IP address, so login and registration limits apply to each visitor. The API trusts that address only when the request includes a secret shared by the two servers. Otherwise it uses the address of the connection.

Option B was rejected because login could fail in some browsers and the cookie would have less protection.

## 5. Consequences

### Positive

- The browser deals with one site
- Forged requests face two protections: `SameSite` and the CSRF token

### Negative / Trade-offs

- Using the API from a browser depends on the website being up
- The two servers share one more secret that must be stored and can leak

### Risks and Mitigations

- **Visitors share one IP address:** a stranger could lock the admin out with five wrong passwords, or use up everyone's registration attempts. Build the visitor address fix before the trial deployment.
- **Someone fakes a visitor address:** the website replaces any address or secret sent by the browser, and the API ignores an address that arrives without the correct secret.
- **The API is called directly:** it still has a public address, so it must never rely on the website for security.
- **A request times out while the API wakes up:** test this in the trial deployment.

## 6. Implementation Notes

- The API's address and the shared secret are environment variables on the website's server. Never give them a `NEXT_PUBLIC_` name, which would send them to the browser.
- The API needs an endpoint that gives the browser a CSRF token.
- Next.js 16 can add request headers in `proxy.ts`, its new name for middleware.
- Check which header holds the visitor's address on Vercel during the trial deployment.
- Test that an address without the correct secret is ignored.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0005
- External technical references: [Next.js proxy](https://nextjs.org/docs/app/api-reference/file-conventions/proxy), [SameSite cookies](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Set-Cookie#samesitesamesite-value)
