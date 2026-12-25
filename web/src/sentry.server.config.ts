import * as Sentry from "@sentry/nextjs";
import { sentryPrivacy } from "@/lib/sentry";

// Errors in Server Components and the proxy (ADR-0014). Sends nothing without a DSN.
Sentry.init({
  dsn: process.env.NEXT_PUBLIC_SENTRY_DSN,
  ...sentryPrivacy,
  // Answers the browser's reports at /monitoring and passes them to Sentry.
  integrations: [Sentry.serveTunnelIntegration({ path: "/monitoring" })],
});
