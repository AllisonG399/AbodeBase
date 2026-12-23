// The only way the website talks to the API (ADR-0012).
//
// Browser only: the CSRF token below is cached in this module, which on the
// server would be shared between visitors. A server-side client for checking
// the session in layouts comes with the admin area (milestone 3).
import "client-only";

import createClient, { type Middleware } from "openapi-fetch";

import type { components, paths } from "./schema";

// ============================================
// Errors
// ============================================

// The API's error format (ADR-0008, RFC 9457). springdoc does not list error
// responses, so this is the one API type written by hand.
export type ProblemDetail = {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  // Form errors: every message for each field, by field name.
  errors?: Record<string, string[]>;
};

const FALLBACK_MESSAGE = "Something went wrong. Please try again.";

export class ApiError extends Error {
  readonly status: number;
  readonly problem: ProblemDetail;

  constructor(status: number, problem: ProblemDetail) {
    super(problem.detail ?? FALLBACK_MESSAGE);
    this.name = "ApiError";
    this.status = status;
    this.problem = problem;
  }

  // Messages by field name, for showing next to form inputs.
  get fieldErrors(): Record<string, string[]> {
    return this.problem.errors ?? {};
  }
}

function toProblem(body: unknown): ProblemDetail {
  return typeof body === "object" && body !== null
    ? (body as ProblemDetail)
    : {};
}

// ============================================
// CSRF
// ============================================

const UNSAFE_METHODS = new Set(["POST", "PUT", "PATCH", "DELETE"]);

// These responses replace or end the session, so the token must be fetched again.
const SESSION_CHANGING_PATHS = new Set([
  "/api/auth/login",
  "/api/auth/logout",
  "/api/users/me",
  "/api/users/me/permanent",
]);

let csrfToken: string | null = null;
let pendingCsrfToken: Promise<string> | null = null;

async function getCsrfToken(): Promise<string> {
  if (csrfToken) {
    return csrfToken;
  }

  // Requests sent at the same time share one token request.
  pendingCsrfToken ??= fetch("/api/auth/csrf", { credentials: "same-origin" })
    .then(async (response) => {
      if (!response.ok) {
        throw new ApiError(
          response.status,
          toProblem(await readJson(response)),
        );
      }

      const body =
        (await response.json()) as components["schemas"]["CsrfTokenResponse"];
      csrfToken = body.token;

      return body.token;
    })
    .finally(() => {
      pendingCsrfToken = null;
    });

  return pendingCsrfToken;
}

function forgetCsrfToken(): void {
  csrfToken = null;
}

const csrfMiddleware: Middleware = {
  async onRequest({ request }) {
    if (UNSAFE_METHODS.has(request.method)) {
      request.headers.set("X-CSRF-TOKEN", await getCsrfToken());
    }

    return request;
  },

  onResponse({ request, response }) {
    const path = new URL(request.url).pathname;

    // A 403 on a change may be a stale token, so the next attempt gets a fresh one.
    const staleToken =
      response.status === 403 && UNSAFE_METHODS.has(request.method);

    if (SESSION_CHANGING_PATHS.has(path) || staleToken) {
      forgetCsrfToken();
    }

    return response;
  },
};

// Login and registration pages call this when they open, so the token is ready
// and the sleeping API host starts waking while the visitor types. A failure is
// ignored: the submit asks for a token again.
export function prepareCsrfToken(): void {
  getCsrfToken().catch(() => {});
}

// ============================================
// Client
// ============================================

// An empty base URL sends requests to this website's /api passthrough (ADR-0009),
// so the browser includes the session cookie by itself.
export const api = createClient<paths>({ baseUrl: "" });

api.use(csrfMiddleware);

// Returns the data of a successful call, or throws an ApiError.
//
//   const me = await unwrap(api.GET("/api/auth/me"));
export async function unwrap<Data>(
  call: Promise<{ data?: Data; error?: unknown; response: Response }>,
): Promise<Data> {
  let result: Awaited<typeof call>;

  try {
    result = await call;
  } catch (error) {
    if (error instanceof ApiError) {
      throw error;
    }

    // The network failed, or the free API host is still waking up.
    throw new ApiError(0, {
      detail: "Could not reach the server. Please try again in a minute.",
    });
  }

  if (!result.response.ok) {
    throw new ApiError(result.response.status, toProblem(result.error));
  }

  return result.data as Data;
}

// Logout is handled by Spring Security, not a controller, so it is not in the
// generated types and is called here by hand.
export async function logout(): Promise<void> {
  const response = await fetch("/api/auth/logout", {
    method: "POST",
    credentials: "same-origin",
    headers: { "X-CSRF-TOKEN": await getCsrfToken() },
  });

  forgetCsrfToken();

  if (!response.ok) {
    throw new ApiError(response.status, toProblem(await readJson(response)));
  }
}

async function readJson(response: Response): Promise<unknown> {
  try {
    return await response.json();
  } catch {
    return null;
  }
}
