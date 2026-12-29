# ADR-0017: A `type` field chooses the shape of a block's JSON

- **Status:** Accepted
- **Date:** 2026-12-28
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0004, ADR-0006, ADR-0012

## 1. Context

A lesson is an ordered list of blocks (ADR-0004). Each block type holds different data: a heading has `text`, a text block has `markdown`, and a code block has `language` and `code`. Key words, images and quizzes follow in milestone 6, and more later. Each type already has its own table and entity class, so adding a type never changes the others.

The editor API (milestone 5) needs requests to add and edit a block, and responses that list a lesson's blocks. The same shapes will be used for the published copy that readers see (ADR-0006). The website's types are generated from the API's OpenAPI document (ADR-0012), so the shape chosen here is what the editor and the reader are written against. Changing it later would mean rewriting both, so it is settled before the first block endpoint.

## 2. Decision Drivers

- Adding a block type must not change the existing types, in the API or in the website
- Each type's fields are checked by their own rules (required fields, lengths)
- The generated TypeScript tells the editor and the reader exactly which fields each type has
- Few endpoints, so the editor handles every type the same way
- Works with springdoc and openapi-typescript as they are, without hand-written types

## 3. Options Considered

### Option A: One body for every block, with a `type` field that chooses its shape

`{ "type": "CODE", "language": "JAVA", "code": "..." }`. In Java, an abstract request and response with one subclass per type, chosen by Jackson from `type`.

#### Advantages

- One set of endpoints for every type: add, edit, delete and reorder
- Each subclass carries its own validation
- springdoc describes it as "one of these shapes" with `type` as the discriminator, and openapi-typescript turns that into a union, so checking `block.type === "CODE"` gives typed access to `block.code`
- A new type is a new subclass and one line in the list of subtypes

#### Disadvantages

- Jackson's subtype annotations are more to learn than a plain DTO
- The list of subtypes sits on the base class, so it gains a line for each new type
- An unknown `type` is refused while the JSON is read, before validation, so its error message must be checked

### Option B: Separate endpoints for each type

`POST .../blocks/heading`, `POST .../blocks/code` and so on, each with its own plain DTO.

#### Advantages

- The simplest DTOs, with no subtype annotations
- Each endpoint's body is obvious from its path

#### Disadvantages

- Endpoints multiply with every type: add and edit for each, so 18 for nine types
- Listing a lesson's blocks still needs one response holding every type, which brings back the problem of Option A
- The editor needs code to choose the right path for each type

### Option C: One flat body with every field of every type, all optional

`{ "type": "CODE", "text": null, "markdown": null, "language": "JAVA", "code": "..." }`.

#### Advantages

- One plain DTO, no subtype annotations

#### Disadvantages

- Validation cannot use annotations, since what is required depends on `type`; the service checks it by hand
- Every new type adds fields to the shared class, which is the change the drivers forbid
- The generated TypeScript has every field optional on every block, so the compiler catches nothing

## 4. Decision

Use **Option A**. Every block request and response has a `type` field holding the `BlockType` name (`HEADING`, `TEXT`, `CODE`), and the other fields depend on it.

- `BlockRequest` and `BlockResponse` are abstract, with `@JsonTypeInfo(use = NAME, property = "type")` and `@JsonSubTypes` listing one subclass per type (`HeadingBlockRequest`, `CodeBlockResponse` and so on). Each request subclass has its own validation annotations.
- In the service, one handler class per type creates its entity from a request, applies an edit, and builds its response. `BlockService` chooses the handler by type and holds no `switch` over types.
- Editing never changes a block's type: an edit whose `type` differs from the stored block is refused with a 400. To change type, delete the block and add a new one.
- The published copy (ADR-0006) uses the same `type` field for each block, so the reader handles one shape for drafts in the preview and for published lessons.

Option B is rejected because listing blocks needs a shape that holds every type anyway. Option C is rejected because it breaks the rule that a new type does not change the others, and loses the typed checks in the website.

## 5. Consequences

### Positive

- The editor and the reader map each `type` to a component with typed fields
- A new block type is new classes and one line in each subtype list, with no change to how existing types behave
- Five endpoints serve every block type

### Negative / Trade-offs

- The subtype lists on `BlockRequest` and `BlockResponse` gain a line per type
- Jackson's polymorphic reading needs tests for an unknown or missing `type`

### Risks and Mitigations

- **springdoc or openapi-typescript draws the union badly.** Check the generated `schema.d.ts` with the first two types before building the third.
- **An unknown `type` answers 500 instead of 400.** A controller test sends one and expects a 400 with a readable message.
- **Jackson creates any class named in the JSON.** Use `JsonTypeInfo.Id.NAME` with a fixed subtype list, never class names (`Id.CLASS`), so only the listed classes can be created.

## 6. Implementation Notes

- The `type` value is the `BlockType` enum name, which is also what Hibernate writes to `content_blocks.block_type`.
- The recipe for a new block type in `AGENTS.md` gains the request, response and handler classes.
- The published JSON keeps `format_version` (ADR-0006); a change to a type's shape there follows the migration rule in `AGENTS.md`.

## 7. References

- Relevant documentation: Jackson `@JsonTypeInfo` and `@JsonSubTypes`; OpenAPI 3.1 `oneOf` with `discriminator`
- Related ADRs: ADR-0004 (shared block editor), ADR-0006 (draft and published content), ADR-0012 (generated API contract)
- External technical references: springdoc-openapi polymorphism support; openapi-typescript discriminated unions
