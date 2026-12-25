// The website's server-side way to read from the API (ADR-0012), used by
// Server Components such as the admin pages.
//
// Server only: it passes the visitor's session cookie on to the API. It only
// reads (GET), so it needs no CSRF token, and it keeps nothing between requests.
import "server-only";

import createClient from "openapi-fetch";
import { cookies } from "next/headers";

import type { paths } from "./schema";

const apiUrl = process.env.API_URL ?? "http://localhost:8080";

/**
 * A client for one request, carrying the visitor's cookies to the API.
 * Make a new one each time: it must never be shared between visitors.
 */
export async function serverApi() {
  const cookieStore = await cookies();

  return createClient<paths>({
    baseUrl: apiUrl,
    headers: {
      cookie: cookieStore.toString(),
      // These calls skip src/proxy.ts, so they need their own ID for the API's
      // logs. Every call this client makes shares it, as one page's work.
      "x-request-id": crypto.randomUUID(),
    },
    // Every request asks the API afresh, never a cached answer.
    cache: "no-store",
  });
}
