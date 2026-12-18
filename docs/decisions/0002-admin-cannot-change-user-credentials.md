# ADR-0002: The admin cannot change other users' details

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** None

## 1. Context

Early notes allowed the admin to change any user's username, email and password. Account editing is about to be built, so the limits of the admin role need to be settled first.

## 2. Decision Drivers

- Limit the damage if the admin account is compromised
- Protect learners' privacy and control over their accounts
- Keep a way to deal with spam and abuse

## 3. Options Considered

### Option A: The admin can edit any account

#### Advantages

- The admin can help someone who is locked out

#### Disadvantages

- Anyone who gets into the admin account can take over every other account
- The admin could sign in as a learner without the learner knowing

### Option B: People edit only their own account

#### Advantages

- A compromised admin account cannot be used to sign in as other people
- Fewer sensitive endpoints to build and protect

#### Disadvantages

- Locked-out learners need another way back in

## 4. Decision

Option B. Everyone, including the admin, changes only their own username, email and password, and must enter their current password. For other accounts, the admin can only view, disable, re-enable or delete them. Option A was rejected because its one benefit is better met by a password reset email.

## 5. Consequences

### Positive

- The admin role has narrow, clear powers

### Negative / Trade-offs

- Until password reset exists, a learner who forgets their password cannot recover the account

### Risks and Mitigations

- **Learners get locked out:** build password reset before or together with public registration.
- **A compromised admin can still disable or delete accounts:** add two-factor login for the admin, as already planned.

## 6. Implementation Notes

- The admin delete endpoint is not built yet. It must refuse to delete the admin account.
- The session is identified by email, so changing an email must also refresh or end existing sessions.

## 7. References

- Relevant documentation: [AGENTS.md](../../AGENTS.md)
- Related ADRs: none
- External technical references: none
