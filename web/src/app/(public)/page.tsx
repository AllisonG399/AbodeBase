import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { Card } from "@/components/ui/card";

/**
 * The public home page. It welcomes visitors and sends them to the lessons.
 * It asks the API for nothing, so it is built in advance and loads even while
 * the free API sleeps.
 */
export default function Home() {
  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-8 px-gutter py-8 md:py-12">
      <div className="flex flex-col gap-3">
        <h1>Welcome to AbodeBase</h1>

        <p className="max-w-prose text-lg text-ink-muted">
          Clear, step-by-step lessons on building software, from the front end
          to the database.
        </p>
      </div>

      <Card
        as="section"
        tone="sand"
        aria-labelledby="start"
        className="flex flex-col gap-3"
      >
        <h2 id="start">Start with a lesson</h2>
        <p>
          Each lesson explains one idea and stands on its own, so you can go
          straight to the one you need. You don&apos;t need an account to read
          them. Courses that put lessons in order are on their way.
        </p>
        <p>
          <Link href="/lessons" className={buttonClasses("primary")}>
            Browse lessons
          </Link>
        </p>
      </Card>
    </div>
  );
}
