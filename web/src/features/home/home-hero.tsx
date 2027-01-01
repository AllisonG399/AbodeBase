import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { WallLight } from "./wall-light";

// Three things that are true today, so the page promises nothing the site lacks.
const facts = [
  ["One idea", "in each lesson"],
  ["Quick checks", "as you read"],
  ["Free", "to read, no account"],
];

/**
 * The top of the home page: what AbodeBase is, in a card on the sand wall.
 * Kept short so the newest lessons show without much scrolling. Signed-in
 * learners get their own overview here once accounts exist (milestone 11).
 */
export function HomeHero() {
  return (
    <div className="relative overflow-hidden bg-wall">
      <WallLight className="absolute inset-0 size-full" />
      <div className="relative mx-auto w-full max-w-page px-gutter py-6 md:py-9">
        <div className="max-w-4xl rounded-2xl border border-line bg-surface/95 p-5 shadow-overlay md:p-8">
          <p className="mb-2 text-sm font-bold tracking-wide text-ink-muted uppercase">
            Your home base for tech education
          </p>
          <h1 className="mb-3">Learn tech, one clear lesson at a time</h1>
          <p className="max-w-prose text-lg">
            Short lessons on building software, from the front end to the
            database: code you can copy, key words explained, and a quick check
            at the end.
          </p>
          <div className="mt-5 flex flex-wrap gap-3">
            <Link href="/lessons" className={buttonClasses("primary")}>
              Browse lessons
            </Link>
            <Link href="#new" className={buttonClasses("plain")}>
              See what&apos;s new
            </Link>
          </div>
          <ul className="mt-5 flex flex-wrap gap-x-6 gap-y-2 text-sm">
            {facts.map(([strong, rest]) => (
              <li key={strong} className="flex items-center gap-2">
                <span
                  aria-hidden="true"
                  className="size-2 shrink-0 rounded-full bg-palm"
                />
                <span>
                  <strong>{strong}</strong> {rest}
                </span>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}
