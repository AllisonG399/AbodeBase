import type { Metadata } from "next";
import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { EmptyState } from "@/components/ui/empty-state";

export const metadata: Metadata = { title: "Page not found" };

/** Shown for any URL that matches no page. */
export default function NotFound() {
  return (
    <main className="mx-auto w-full max-w-2xl p-4 md:p-8">
      <EmptyState as="h1" title="Page not found">
        <p>
          There&apos;s nothing at this address. It may have moved, or the link
          may be mistyped.
        </p>
        <Link href="/" className={buttonClasses("primary", "self-start")}>
          Go to the home page
        </Link>
      </EmptyState>
    </main>
  );
}
