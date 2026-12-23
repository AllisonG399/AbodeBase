## What and why

<!-- One or two sentences: what changed and why. -->

- **Roadmap branch and subtasks:**
- **ADRs:** <!-- link any new or affected ADR, or write "none" -->

## How it was tested

- [ ] `.\mvnw.cmd verify` passes in `api/` (tests and the coverage minimum)
- [ ] `npm run format:check`, `npm run lint` and `npm run build` pass in `web/` (if `web/` changed)
- [ ] `npm run test:e2e` passes in `web/`: the Playwright and axe tests at phone, tablet, laptop and desktop sizes, with any new page added to the axe list, and with the API running locally so the sign-in test does not skip (if `web/` changed)
- [ ] If a controller or DTO changed: `api/openapi.json` and `web/src/lib/api/schema.d.ts` regenerated and committed
- **Checked by hand:**
- **Not tested:** <!-- be honest about gaps -->

## Checklist

Delete a line that does not apply, rather than ticking it.

**Build**

- [ ] A vertical slice: migration, API, tests, then UI
- [ ] Tests cover success, invalid input, 401, 403, missing CSRF and unknown ID
- [ ] New screens have loading, empty and error states

**Security**

- [ ] Every new endpoint checks permissions in the API, with tests
- [ ] Every input has a type, length and format limit
- [ ] No secrets committed
- [ ] Nothing sensitive in logs or error messages

**Architecture**

- [ ] New lists are paginated and new queries are indexed
- [ ] Any decision that is costly to reverse has an ADR

**Mobile and accessibility** (UI changes only)

- [ ] Checked at 320, 768, 1280 and 1440 wide, with no sideways scrolling
- [ ] Touch targets are at least 44 px and everything works by touch
- [ ] Usable by keyboard alone, with visible focus
- [ ] Labels, headings and landmarks are correct, and errors are announced
- [ ] Contrast meets WCAG AA, and nothing relies on color alone
- [ ] Animations stop under reduced motion

**Docs**

- [ ] `AGENTS.md` updated (endpoints, rules, known gaps, current state)
- [ ] Case study, ADR index and `docs/planning/roadmap.md` updated where needed

---

Merge with a **merge commit**, not squash. Then merge `working` into `main`.
