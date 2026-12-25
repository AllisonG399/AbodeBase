import { SiteHeader } from "@/components/layout/site-header";
import { SiteFooter } from "@/components/layout/site-footer";
import { SiteAnalytics } from "@/components/layout/site-analytics";

/** The frame for public pages. The admin area has its own, without the footer or analytics. */
export default function PublicLayout({ children }: LayoutProps<"/">) {
  return (
    <>
      <SiteHeader />
      {/* The only <main>: pages must not add their own. tabIndex lets the skip link move focus here. */}
      <main id="main" tabIndex={-1} className="flex flex-1 flex-col">
        {children}
      </main>
      <SiteFooter />
      <SiteAnalytics />
    </>
  );
}
