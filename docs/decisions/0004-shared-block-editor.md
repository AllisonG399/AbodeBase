# ADR-0004: Articles and lessons share one block editor

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0001, ADR-0003

## 1. Context

Articles need the same custom building blocks as lessons: headings, text, code, images and so on. The planned tables tie sections directly to lessons, which would leave articles without a place to store blocks. This must be settled before the editor's tables are created.

## 2. Decision Drivers

- Articles have the same block options as lessons
- Adding a block type once makes it available to both
- The database prevents blocks from pointing at content that does not exist

## 3. Options Considered

### Option A: Separate block tables for articles

#### Advantages

- Lessons and articles can change independently

#### Disadvantages

- Every block type is built, tested and maintained twice

### Option B: A shared content document

A lesson or article has one document, and the document has the sections and blocks.

#### Advantages

- One editor, one renderer and one set of tables
- Ordinary foreign keys protect every link
- Future content types can reuse it

#### Disadvantages

- One extra table and join
- Deleting a lesson or article must also delete its document

### Option C: Treat an article as a kind of lesson

#### Advantages

- No new tables

#### Disadvantages

- Articles could end up in modules, and lesson-only features would need exceptions

## 4. Decision

Option B.

```text
lessons  -- content_documents
articles -- content_documents
content_documents --< content_sections --< content_blocks -- one table per block type
```

`lessons` and `articles` each have a unique `document_id`. Options A and C were rejected because A duplicates work and C mixes two things that behave differently.

## 5. Consequences

### Positive

- Articles cost little to build once the lesson editor works

### Negative / Trade-offs

- A change to a shared block affects lessons and articles

### Risks and Mitigations

- **Leftover documents after a delete:** delete the owner and its document in one transaction, and test it.

## 6. Implementation Notes

- Replaces the planned names `lesson_sections` and `lesson_content_blocks`.
- `articles` also needs a title, slug, summary, status and publish date.
- Articles about news should link to their sources.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0001, ADR-0003
- External technical references: none
