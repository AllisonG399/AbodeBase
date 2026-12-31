# Architecture decision records

Each record explains one significant decision: the problem, the options, the choice and what it costs. To add one, copy [the template](0000-template.md) and use the next number.

| ADR | Decision | Status |
|---|---|---|
| [0001](0001-reusable-lessons.md) | Lessons can be shared between courses | Accepted |
| [0002](0002-admin-cannot-change-user-credentials.md) | The admin cannot change other users' details | Accepted |
| [0003](0003-learning-content-hierarchy.md) | Path, course, module and lesson hierarchy | Accepted |
| [0004](0004-shared-block-editor.md) | Articles and lessons share one block editor | Accepted |
| [0005](0005-free-hosting.md) | Free hosting for the first release | Accepted |
| [0006](0006-draft-and-published-content.md) | Keep the published version separate from the draft | Accepted |
| [0007](0007-image-storage.md) | Store images with Cloudinary | Accepted |
| [0008](0008-api-error-format.md) | One JSON format for API errors | Accepted |
| [0009](0009-website-to-api-connection.md) | The browser reaches the API through the website | Accepted |
| [0010](0010-mysql-in-docker-for-tests-and-development.md) | Run MySQL in Docker for tests and local development | Accepted |
| [0011](0011-how-domains-share-data.md) | Domains share data by ID and through services | Accepted |
| [0012](0012-generated-api-contract.md) | The website's API types are generated from the API's OpenAPI document | Accepted |
| [0013](0013-content-security-policy.md) | A fixed content security policy, set in the Next.js config | Accepted |
| [0014](0014-free-monitoring-and-analytics.md) | Free error monitoring, uptime checks and visitor analytics | Accepted |
| [0015](0015-lessons-readable-on-their-own.md) | Lessons can be read on their own | Accepted |
| [0016](0016-shared-topics.md) | One shared list of topics for lessons, courses and articles | Accepted |
| [0017](0017-typed-block-bodies.md) | A `type` field chooses the shape of a block's JSON | Accepted |
| [0018](0018-drag-and-drop-library.md) | Pragmatic drag and drop for reordering blocks | Accepted |
| [0019](0019-quiz-questions-belong-to-their-block.md) | Quiz questions belong to their quiz block | Accepted |

**Statuses:** `Proposed` (under discussion), `Accepted` (follow it), `Rejected`, `Superseded by ADR-NNNN`.
