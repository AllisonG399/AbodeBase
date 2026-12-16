# Architecture decision records (ADRs)

Big decisions are recorded in `docs/decisions/`, using `docs/decisions/0000-template.md`.

**Before designing or changing something significant,** read the index in `docs/decisions/README.md` and any ADR that applies. Follow accepted ADRs. If one seems wrong, say so and propose a replacement; don't quietly work around it.

**Write an ADR when a choice would be costly to reverse or a future reader would ask "why?"**, such as:

- Database structure or relationships between core entities
- Authentication, authorization, privacy or other security rules
- Adding or replacing a framework, major library, database or hosted service
- API conventions, or how `web` and `api` communicate
- Going against an existing ADR

Skip it for bug fixes, styling, small refactors and routine features.

**How**

1. Copy the template to `docs/decisions/NNNN-short-title.md` using the next number. Keep all seven sections, and keep them brief.
2. List only options that were genuinely considered, with their honest downsides.
3. Start as `Proposed`. Only the owner's agreement makes it `Accepted`. Don't build on a proposed ADR without asking.
4. Add it to the index, and update `AGENTS.md` if a project rule changed.
5. Include the ADR in the same PR as the change it describes.

Don't rewrite an accepted ADR when the decision changes. Write a new one, and set the old one's status to `Superseded by ADR-NNNN`.
