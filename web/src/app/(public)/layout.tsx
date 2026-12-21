import { SiteHeader } from "@/components/layout/site-header";

/** The frame for public pages. The admin area gets its own in milestone 3. */
export default function PublicLayout({ children }: LayoutProps<"/">) {
  return (
    <>
      <SiteHeader />
      {children}
    </>
  );
}
