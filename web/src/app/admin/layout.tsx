import type { Metadata } from "next";
import { AdminHeader } from "@/components/layout/admin-header";

// Every /admin page inherits this, so search engines never list the admin area.
export const metadata: Metadata = {
  robots: { index: false, follow: false },
};

/** The frame for /admin pages: the logo-only header and no footer. */
export default function AdminLayout({ children }: LayoutProps<"/admin">) {
  return (
    <>
      <AdminHeader />
      {/* The only <main>: pages must not add their own. tabIndex lets the skip link move focus here. */}
      <main id="main" tabIndex={-1} className="flex flex-1 flex-col">
        {children}
      </main>
    </>
  );
}
