import { Logo } from "@/components/ui/logo";

/** The bottom of every public page: the logo and the tagline. */
export function SiteFooter() {
  return (
    <footer className="mt-11 border-t border-line">
      <div className="mx-auto flex max-w-page flex-wrap items-center justify-between gap-x-8 gap-y-3 px-4 py-6 md:px-8">
        <p className="flex items-center gap-2 font-heading text-xl text-ink">
          <Logo className="h-8 w-auto" />
          AbodeBase
        </p>
        <p className="text-ink-muted">Your home base for tech education</p>
      </div>
    </footer>
  );
}
