"use client";

import { Analytics } from "@vercel/analytics/next";

/**
 * Counts page views with Vercel Web Analytics (ADR-0014). No cookies.
 * Only the page path is sent: never the part after ? or #, which may hold
 * search words or reset tokens later.
 */
export function SiteAnalytics() {
  // In development the package loads a script from another site, which the
  // content security policy blocks, so count only in production builds.
  if (process.env.NODE_ENV !== "production") {
    return null;
  }

  return (
    <Analytics
      beforeSend={(event) => {
        const url = new URL(event.url);
        return { ...event, url: url.origin + url.pathname };
      }}
    />
  );
}
