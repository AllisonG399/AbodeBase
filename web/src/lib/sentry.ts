import type { init } from "@sentry/nextjs";

type SentryOptions = NonNullable<Parameters<typeof init>[0]>;

/**
 * Privacy settings for every Sentry.init in the website (ADR-0014).
 * Version 11 collects IP addresses, cookies and headers unless told not to,
 * and the session cookie must never leave the site.
 */
export const sentryPrivacy = {
  dataCollection: {
    userInfo: false,
    cookies: false,
    httpHeaders: false,
    httpBodies: [],
    urlQueryParams: false,
  },
  // A second guard, as in the API's SentryConfig: remove request details
  // and the user from every event, whatever the settings above miss.
  beforeSend(event) {
    if (event.request) {
      delete event.request.headers;
      delete event.request.cookies;
      delete event.request.data;
      delete event.request.query_string;
      delete event.request.env;
    }
    delete event.user;
    return event;
  },
} satisfies SentryOptions;
