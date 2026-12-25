"use client"; // Next.js requires error boundaries to be client components.

import { useEffect } from "react";
import { ErrorState } from "@/components/ui/error-state";
import * as Sentry from "@sentry/nextjs";

/** Catches a crash in any page below the root layout. */
export default function ErrorPage({
  error,
  retry,
}: {
  error: unknown;
  retry: () => void;
}) {
  useEffect(() => {
    // A crash caught here never reaches Sentry's own handlers, so report it (ADR-0014).
    Sentry.captureException(error);
  }, [error]);

  return (
    <main className="mx-auto w-full max-w-2xl p-4 md:p-8">
      {/* Client components cannot export metadata, so the title is written out in full. */}
      <title>Something went wrong – AbodeBase</title>
      <ErrorState as="h1" onRetry={retry}>
        <p>This page didn&apos;t load. Please try again.</p>
      </ErrorState>
    </main>
  );
}
