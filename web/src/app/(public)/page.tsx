import { EmptyState } from "@/components/ui/empty-state";

/** The public home page. Until a course is published it welcomes visitors and says lessons are coming. */
export default function Home() {
  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-8 px-4 py-8 md:px-8 md:py-12">
      <div className="flex flex-col gap-3">
        <h1 className="text-3xl md:text-4xl">Welcome to AbodeBase</h1>

        <p className="max-w-prose text-lg text-ink-muted">
          Clear, step-by-step lessons on building software, from the front end
          to the database.
        </p>
      </div>

      <EmptyState as="h2" title="The first course is on its way">
        <p>
          Lessons are being written now. Check back soon. You won&apos;t need an
          account to read them.
        </p>
      </EmptyState>
    </div>
  );
}
