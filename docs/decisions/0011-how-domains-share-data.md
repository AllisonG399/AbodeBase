# ADR-0011: Domains share data by ID and through services

- **Status:** Accepted
- **Date:** 2026-12-20
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0003, ADR-0010

## 1. Context

The API is a modular monolith organized by domain under `com.abodebase.api`. Today there is one domain, `auth`, which owns users and roles.

Milestone 4 adds a second domain for content (courses, modules, lessons, articles and their blocks), and later milestones add study data (flashcard sets, lesson progress) that belongs to a user. Those domains need to refer to each other: a personal flashcard set has an owner, and a progress row links a user to a lesson.

Without a rule, the easy path is to import another domain's entity or repository directly, for example a `@ManyToOne User owner` field on a flashcard set. Each shortcut is small, but together they tie every domain to every other one, and a change to `User` could then break content or study code. `ArchitectureTest` already keeps entities and repositories out of controllers; this decision sets the matching rule between domains, so it can be enforced the same way.

## 2. Decision Drivers

- A change inside one domain does not break another
- Private fields such as `passwordHash` never leave the `auth` domain
- The database still guarantees that a reference points to a real row
- Simple enough for one developer, with no extra infrastructure
- Can be checked automatically by ArchUnit

## 3. Options Considered

### Option A: Share entities and repositories freely

Any domain can import any entity or repository, and JPA relationships (`@ManyToOne` and so on) cross domains.

#### Advantages

- Least code: no service methods or DTOs to add
- JPA loads related rows automatically

#### Disadvantages

- Every domain depends on the internals of every other
- A `User` entity in study code can leak `passwordHash` or be changed by accident
- Lazy loading across domains is easy to get wrong, and `open-in-view` is off
- Nothing to enforce, so the structure decays as features are added

### Option B: Refer by ID, and ask the owning domain's service

A table in one domain stores the other domain's ID (for example `owner_id BINARY(16)`), with a database foreign key. The code holds that ID as a `UUID`, with no JPA relationship across domains. When it needs more, it calls the owning domain's service, which returns a DTO.

#### Advantages

- Each domain's entities and repositories stay private to it
- The database still checks every reference
- One clear rule that ArchUnit can check
- Domains could be split out later without rewriting their data model

#### Disadvantages

- Some extra code: service methods and small DTOs for what other domains need
- A screen that combines domains needs two calls instead of one join, which can be slower

### Option C: Domains communicate only through events

Domains never call each other. They publish events, such as "user deleted", and others react.

#### Advantages

- The loosest coupling
- Natural fit if domains later become separate services

#### Disadvantages

- Much harder to follow and debug for one developer
- Needs care with transactions and failure handling
- Microservices are rejected for this project, so most of the benefit is never used

## 4. Decision

Option B.

- **Domains:** `auth` (accounts and roles) exists. Content and study domains are added when their milestones start; their exact names are chosen then.
- **References across domains are IDs.** The column has a database foreign key; the entity has a `UUID` field, never an entity from another domain.
- **Each domain's service is its public interface.** Other domains call it and receive DTOs. Entities, repositories and their packages are used only inside their own domain.
- **Inside a domain, JPA relationships are fine**, for example course to module to lesson in the content domain.
- **ArchUnit enforces it:** classes in one domain must not depend on another domain's `entity` or `repository` packages.

Option A was rejected because it ties every domain together and puts private fields within reach of all code. Option C was rejected as more complex than a one-developer modular monolith needs.

## 5. Consequences

### Positive

- `auth` can change how it stores users without touching other domains
- Private user data stays in `auth`
- The rule is checked on every pull request, not remembered

### Negative / Trade-offs

- More service methods and DTOs to write
- Combined views, such as an admin list of flashcards with owner usernames, need a second lookup

### Risks and Mitigations

- **Many small lookups slow a page down (N+1 across domains):** give services batch methods that take a list of IDs, such as usernames for several user IDs at once.
- **Deleting a user leaves rows in other domains:** decide per table when it is created. User-owned rows such as progress and personal flashcards can use `ON DELETE CASCADE` on their foreign key.
- **Shared code has no home:** code every domain needs, such as `BadRequestException` and `GlobalExceptionHandler`, should not sit in `auth`. Move it to a `common` package, which every domain may use, before the second domain arrives.

## 6. Implementation Notes

- Add the ArchUnit rule in `chore/dev-tooling`. With only `auth` today, it passes trivially; it starts to bite in milestone 4.
- Move the shared exception and error-handling classes from `auth.exception` to `common` when the content domain is created, and allow `common` in the rule.
- Cross-domain foreign keys still go in Flyway migrations as usual.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md), `AGENTS.md` (API conventions)
- Related ADRs: ADR-0003 (content hierarchy, inside one domain), ADR-0010 (where the architecture tests run)
- External technical references: [ArchUnit user guide](https://www.archunit.org/userguide/html/000_Index.html)
