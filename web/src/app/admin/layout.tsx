import type { Metadata } from "next";
import { AdminHeader } from "@/components/layout/admin-header";
import { AdminNav } from "@/components/layout/admin-nav";
import { getCurrentUser } from "@/features/auth/session";
import { LogoutButton } from "@/features/auth/logout-button";

// Every /admin page inherits this, so search engines never list the admin area.
export const metadata: Metadata = {
  robots: { index: false, follow: false },
};

/** The frame for /admin pages: the admin header and no footer. */
export default async function AdminLayout({ children }: LayoutProps<"/admin">) {
  // The menu shows only for the admin. If the API cannot be reached (it may be
  // waking up), show the plain header rather than an error on the log in page;
  // protected pages still check with requireAdmin() and fail properly.
  const user = await getCurrentUser().catch(() => null);
  const isAdmin = user?.roles.includes("ADMIN") ?? false;

  return (
    <>
      <AdminHeader
        menu={isAdmin ? <AdminNav /> : undefined}
        account={isAdmin ? <LogoutButton /> : undefined}
      />
      {/* The only <main>: pages must not add their own. tabIndex lets the skip link move focus here. */}
      <main id="main" tabIndex={-1} className="flex flex-1 flex-col">
        {children}
      </main>
    </>
  );
}
