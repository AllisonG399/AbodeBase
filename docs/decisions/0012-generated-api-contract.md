# ADR-0012: The website's API types are generated from the API's OpenAPI document

- **Status:** Accepted
- **Date:** 2026-12-20
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0008, ADR-0009

## 1. Context

The website calls the API through the `/api` passthrough (ADR-0009). From milestone 3 it needs to know the shape of every request and response: the login body, what `/api/auth/me` returns, and later dozens of course, lesson and block shapes for the editor.

The API is written in Java and the website in TypeScript, so nothing stops the two from disagreeing. If a field is renamed in a Java DTO and not in the website, the website still compiles, and the bug only appears in the browser.

springdoc now builds an OpenAPI document from the API's controllers and DTOs. This decision sets how the website uses it.

## 2. Decision Drivers

- A change to the API that breaks the website fails the build, not the browser
- One source of truth for request and response shapes
- Little to maintain by hand for one developer
- Changes to the API are visible in pull request diffs
- Works in CI without a running database or server

## 3. Options Considered

### Option A: Write the TypeScript types by hand

#### Advantages

- No tools or generated files
- Types can be shaped exactly as the website likes

#### Disadvantages

- Every API change must be copied by hand, and nothing warns when it is forgotten
- The number of shapes grows quickly from milestone 4

### Option B: Generate the document from the code, and the types from the document

springdoc writes the OpenAPI document from the Java code. It is saved as a committed file, and `openapi-typescript` turns it into TypeScript types for the website.

#### Advantages

- The Java code stays the only place shapes are written
- A breaking API change becomes a TypeScript error in `npm run build`
- The committed document shows every API change in the pull request diff

#### Disadvantages

- Two generated files to keep current, and CI checks to enforce it
- The document is only as accurate as the annotations springdoc can read; endpoints handled outside controllers, such as logout, are missing

### Option C: Write the OpenAPI document by hand first, and generate code on both sides

#### Advantages

- The contract is designed before the code
- Both sides are generated from one file

#### Disadvantages

- The Spring controllers already exist and would have to be rebuilt around generated interfaces
- Writing OpenAPI YAML by hand is slow and error-prone
- More tooling than one developer needs

## 4. Decision

Option B.

- The API's OpenAPI document, built by springdoc from the code, is the contract between `api` and `web`.
- A test in `api/` writes it to a committed file. CI fails if that file is out of date, so the document always matches the code.
- `openapi-typescript` generates the website's types from that file. They are never edited by hand, and CI fails if they are out of date.
- The website calls the API only through one typed client in `web/`, which also handles the CSRF token and ProblemDetail errors (ADR-0008).

Option A was rejected because it fails silently as the API grows. Option C was rejected because it means rebuilding working controllers and writing the contract by hand.

## 5. Consequences

### Positive

- Renaming or removing a field in the API shows up as a build error in the website
- API changes are reviewable as a diff of one JSON file

### Negative / Trade-offs

- Changing a DTO means regenerating two files before CI passes
- The website depends on a generator tool that must be kept up to date

### Risks and Mitigations

- **An endpoint is missing from the document:** logout is handled by Spring Security, not a controller. The typed client calls it by hand; add others the same way only when springdoc cannot see them.
- **The document is too loose to be useful:** check the generated types when adding DTOs, and add springdoc annotations where the types come out too vague (for example `required` fields).
- **The live document leaks the admin endpoints:** it stays off when hosted (`ABODEBASE_API_DOCS_ENABLED`). The committed file is in a public repository, but it holds no secrets and the endpoints are protected by the API.

## 6. Implementation Notes

- The test enables springdoc only in the test settings, so the switch stays off everywhere else.
- Paths of the generated files, and whether the types are committed or generated during the build, are settled in `chore/dev-tooling` and recorded in `AGENTS.md`.
- Add an "OpenAPI types regenerated" line to the pull request template.

## 7. References

- Relevant documentation: `AGENTS.md` (API description, Commands)
- Related ADRs: ADR-0008 (error format), ADR-0009 (website to API connection)
- External technical references: [springdoc-openapi](https://springdoc.org/), [openapi-typescript](https://openapi-ts.dev/)
