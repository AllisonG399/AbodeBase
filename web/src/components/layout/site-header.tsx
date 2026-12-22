import Link from "next/link";
import { Logo } from "@/components/ui/logo";

/** The bar at the top of every public page: a skip link, the logo linking home, and later the top bar. */
export function SiteHeader() {
  return (
    <header className="relative border-b border-line bg-surface">
      {/* The first thing a keyboard reaches. Hidden until focused, then it
          floats just below the header, whatever the header's height. */}
      <a
        href="#main"
        className="sr-only focus:not-sr-only focus:absolute focus:top-full focus:left-4 focus:z-10 focus:mt-2 focus:inline-flex focus:min-h-11 focus:items-center focus:rounded-md focus:border focus:border-line focus:bg-surface focus:px-4 focus:font-semibold focus:text-palm focus:shadow-overlay md:focus:left-8"
      >
        Skip to content
      </a>
      <div className="mx-auto flex max-w-page flex-wrap items-center gap-x-3 gap-y-1.5 px-4 py-3 md:px-8">
        <Link
          href="/"
          className="mr-auto inline-flex min-h-11 items-center gap-2 font-heading text-2xl text-ink"
        >
          <Logo className="h-9 w-auto" />
          AbodeBase
        </Link>
        {/* The top bar links come next. */}
      </div>
    </header>
  );
}
