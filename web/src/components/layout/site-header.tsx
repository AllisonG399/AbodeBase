import Link from "next/link";
import { Logo } from "@/components/ui/logo";

/** The bar at the top of every public page: the logo links home, the top bar sits on the right. */
export function SiteHeader() {
  return (
    <header className="border-b border-line bg-surface">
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
