import Link from "next/link";
import { SiteNav } from "@/components/layout/site-nav";
import { SkipLink } from "@/components/layout/skip-link";
import { Logo } from "@/components/ui/logo";

/**
 * The bar at the top of every public page: a skip link, the logo linking home,
 * and the main links (folded into a Menu button below 1280 px). Below 400 px
 * only the house shows; "AbodeBase" stays for screen readers.
 */
export function SiteHeader() {
  return (
    <header className="border-b border-line bg-surface">
      <div className="relative mx-auto flex max-w-page flex-wrap items-center gap-x-3 gap-y-1.5 px-gutter py-3">
        <SkipLink />
        <Link
          href="/"
          className="inline-flex min-h-11 items-center gap-2 font-heading text-2xl text-ink"
        >
          <Logo className="h-9 w-auto" />
          <span className="max-[25rem]:sr-only">AbodeBase</span>
        </Link>
        <SiteNav />
      </div>
    </header>
  );
}
