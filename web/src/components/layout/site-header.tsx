import Link from "next/link";
import { SkipLink } from "@/components/layout/skip-link";
import { Logo } from "@/components/ui/logo";

/** The bar at the top of every public page: a skip link, the logo linking home, and later the top bar. */
export function SiteHeader() {
  return (
    <header className="border-b border-line bg-surface">
      <div className="relative mx-auto flex max-w-page flex-wrap items-center gap-x-3 gap-y-1.5 px-gutter py-3">
        <SkipLink />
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
