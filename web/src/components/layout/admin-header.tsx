import Link from "next/link";
import type { ReactNode } from "react";
import { SkipLink } from "@/components/layout/skip-link";
import { Logo } from "@/components/ui/logo";

/**
 * The bar at the top of every /admin page: a skip link, the logo, and, once the
 * admin is signed in, the menu and log out button. Those come from the admin
 * layout as props, because components/layout may not import from features/.
 */
export function AdminHeader({
  menu,
  account,
}: {
  menu?: ReactNode;
  account?: ReactNode;
}) {
  return (
    <header className="border-b border-line bg-surface">
      <div className="relative mx-auto flex max-w-page flex-wrap items-center gap-x-6 gap-y-2 px-gutter py-3">
        <SkipLink />
        <Link
          href="/"
          className="mr-auto inline-flex min-h-11 items-center gap-2 font-heading text-2xl text-ink md:mr-0"
        >
          <Logo className="h-9 w-auto" />
          AbodeBase
        </Link>
        {menu && (
          <div className="order-last basis-full md:order-none md:mr-auto md:basis-auto">
            {menu}
          </div>
        )}
        {account}
      </div>
    </header>
  );
}
