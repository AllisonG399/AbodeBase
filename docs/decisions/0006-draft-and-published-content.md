# ADR-0006: Keep the published version separate from the draft

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0001, ADR-0004

## 1. Context

The admin will keep improving lessons and articles that are already live. Readers should keep seeing the last published version until the admin presses "Publish changes". The planned tables hold only one version of each block, so every saved edit would appear on the site at once. This must be settled before the content tables are created.

## 2. Decision Drivers

- Readers never see half-finished edits
- Publishing happens completely or not at all
- Block IDs stay the same, because learners' flashcards will point to the block they came from
- Adding a block type stays simple

## 3. Options Considered

### Option A: One version, edited live

#### Advantages

- No extra tables

#### Disadvantages

- Readers see unfinished work, which the owner has ruled out

### Option B: Two full sets of sections and blocks

One set for the draft and one for readers. Publishing copies the draft set over the published set.

#### Advantages

- Both versions use the same ordinary tables

#### Disadvantages

- Copied blocks get new IDs, so a second, permanent ID is needed
- Publishing must copy every block table, including each new one added later

### Option C: A saved copy of the published page

The tables hold the draft. Publishing saves the whole page as JSON in one row, and readers are served that row.

#### Advantages

- Publishing writes one row, so it cannot be left half done
- Block IDs are unchanged
- Readers load a page with one query

#### Disadvantages

- The same content is stored twice, in two forms
- Old copies must stay readable when a block type changes

## 4. Decision

Option C.

```text
content_documents -- published_content (document_id, title, summary, content JSON, format_version, published_at)
```

The admin editor reads and writes the block tables. Public pages read only `published_content`. Option A was rejected because it shows unfinished work, and option B because it complicates block IDs and every future block type.

This does not change the rule that each block type has its own table. Those tables remain the source of truth; the JSON is a read-only copy made from them.

## 5. Consequences

### Positive

- The admin can save unfinished edits to a live page safely
- Drafts cannot leak through the public endpoints, because those never read the draft tables

### Negative / Trade-offs

- Fixing a typo on a live page takes two steps: save, then publish
- Only the latest published version is kept, so there is no version history

### Risks and Mitigations

- **A block type changes after pages are published:** store `format_version`, and rebuild or convert older copies in the same release.
- **A flashcard points to a block that was later deleted:** the flashcard keeps its own text, and its link back to the lesson can be empty.

## 6. Implementation Notes

- Lists such as the course page use the published title and summary, not the draft ones.
- Archiving hides the page but keeps its published copy.
- Publishing a shared lesson updates it in every course that uses it (ADR-0001).
- Test that a saved edit is invisible to readers until it is published.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md), [block editor mockup](../design/block-editor.html)
- Related ADRs: ADR-0001, ADR-0004
- External technical references: none
