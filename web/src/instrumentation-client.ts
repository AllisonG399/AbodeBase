import * as Sentry from "@sentry/nextjs";
import { sentryPrivacy } from "@/lib/sentry";

// Errors in the browser (ADR-0014). Sends nothing without a DSN.
Sentry.init({
  dsn: process.env.NEXT_PUBLIC_SENTRY_DSN,
  ...sentryPrivacy,
  // Send through our own site, so the content security policy can stay
  // connect-src 'self'. The server forwards it to Sentry.
  tunnel: { path: "/monitoring" },

  // Errors only (ADR-0014): no report on every page load to count visits.
  integrations: (defaults) =>
    defaults.filter((integration) => integration.name !== "BrowserSession"),
});
