# ADR-0008: One JSON format for API errors

- **Status:** Accepted
- **Date:** 2026-12-16
- **Decision Owners:** Project Maintainers
- **Related Decisions:** None

## 1. Context

API errors came back in several forms: an empty body, plain text or Spring's default. The website could not show a message such as "Username is already taken". Every future endpoint will return errors, so the format should be settled before the website is built on it.

## 2. Decision Drivers

- The website can handle every error the same way
- Forms can show a message beside each field
- Errors do not reveal private or internal information
- Little code to write and maintain

## 3. Options Considered

### Option A: Keep status codes with empty or plain text bodies

#### Advantages

- No work

#### Disadvantages

- Users cannot see what went wrong
- The website must handle each kind of error separately

### Option B: Design our own JSON format

#### Advantages

- Contains only the fields we want

#### Disadvantages

- We would have to design, document and maintain it
- Spring's own errors would need converting to it

### Option C: Spring's `ProblemDetail`

#### Advantages

- Built into Spring and based on a published standard, RFC 9457
- Spring can return its own errors in the same format
- Extra fields can be added

#### Disadvantages

- Includes fields the website may not need, such as `title` and `instance`

## 4. Decision

Option C. Error responses use `ProblemDetail`, with a readable message in `detail`. Form errors also have an `errors` object that lists the messages for each field.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Please check the highlighted fields.",
  "errors": { "email": ["Email must be valid"] }
}
```

Option A was rejected because users could not correct their mistakes, and option B because it repeats what Spring already provides.

These security rules apply to every error:

- A wrong password, an unknown account and a disabled account return the same status and message.
- Users see only messages written for them. Unexpected errors return a general message, and the details go to the server log.
- Form errors name the field and the problem, never the value that was typed.

## 5. Consequences

### Positive

- The website needs one way to read errors
- New endpoints get the format without extra work

### Negative / Trade-offs

- The website will depend on this format, so changing it later means changing both sides

### Risks and Mitigations

- **An internal message reaches a user:** only `BadRequestException` and the rate limit exceptions pass on their own message. Use them only with text meant for users.
- **Registration reveals that an email has an account:** attempts are limited, and registration stays closed on the public site until milestone 11. Decide then whether email verification should hide this.

## 6. Implementation Notes

- `GlobalExceptionHandler` covers errors raised in controllers and services.
- `SecurityErrorHandler` covers requests that Spring Security refuses before they reach a controller.
- The general message for unexpected errors has no automated test yet.

## 7. References

- Relevant documentation: [AGENTS.md](../../AGENTS.md)
- Related ADRs: none
- External technical references: [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)
