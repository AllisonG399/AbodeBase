// The website's server-side way to read published content from the API, for
// public pages (ADR-0012).
//
// Unlike serverApi(), it sends no cookies: every visitor sees the same
// published lesson, so one answer can be kept and shared. Each answer is kept
// for a few minutes, so pages stay quick and still work for a while if the
// API is asleep, and an edit shows within that time.
import "server-only";

import createClient from "openapi-fetch";

import type { paths } from "./schema";

const apiUrl = process.env.API_URL ?? "http://localhost:8080";

/** How long, in seconds, a published answer is kept before it is asked for again. */
export const PUBLIC_CACHE_SECONDS = 300;

/**
 * A client for published content. No request ID header: a new one on every
 * call would make each request different, and the cache would never be used.
 */
export function publicApi() {
  return createClient<paths>({
    baseUrl: apiUrl,
    fetch: (request) =>
      fetch(request, { next: { revalidate: PUBLIC_CACHE_SECONDS } }),
  });
}
