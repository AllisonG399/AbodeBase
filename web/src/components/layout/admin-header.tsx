import Link from "next/link";
import { SkipLink } from "@/components/layout/skip-link";
import { Logo } from "@/components/ui/logo";

/** The bar at the top of every /admin page: a skip link and the logo only, never the public top bar. */
export function AdminHeader() {
  return (
    <header className="border-b border-line bg-surface">
      <div className="relative mx-auto flex max-w-page items-center gap-3 px-gutter py-3">
        <SkipLink />
        <Link
          href="/"
          className="inline-flex min-h-11 items-center gap-2 font-heading text-2xl text-ink"
        >
          <Logo className="h-9 w-auto" />
          AbodeBase
        </Link>
      </div>
    </header>
  );
}
