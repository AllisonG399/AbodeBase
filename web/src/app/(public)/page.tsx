import Link from "next/link";
import { connection } from "next/server";
import { Suspense } from "react";
import { EmptyState } from "@/components/ui/empty-state";
import { LoadingState } from "@/components/ui/loading-state";
import { HomeHero } from "@/features/home/home-hero";
import { NewHere } from "@/features/home/new-here";
import { NewestLessons } from "@/features/lessons/newest-lessons";
import {
  getLessonFilters,
  listNewestLessons,
} from "@/features/lessons/public-lessons";
import { SubjectLinks } from "@/features/lessons/subject-links";

// The API's answers are kept for a few minutes, then asked for again
// (lib/api/public.ts), so the page stays quick and survives the API sleeping.
export const revalidate = 300;

/** How many lessons "New on AbodeBase" shows: one large, three beneath it. */
const NEWEST = 4;

/**
 * The public home page: what AbodeBase is, the newest lessons and the
 * subjects to browse. The hero needs nothing from the API, so it shows at
 * once; the lessons follow when the API answers.
 */
export default function Home() {
  return (
    <>
      <HomeHero />
      {/* "See what's new" in the hero jumps here, whatever the lessons' state. */}
      <div
        id="new"
        className="mx-auto w-full max-w-page scroll-mt-4 px-gutter py-8 md:py-12"
      >
        <Suspense
          fallback={<LoadingState label="Loading the newest lessons…" />}
        >
          <HomeLessons />
        </Suspense>
      </div>
    </>
  );
}

async function HomeLessons() {
  // Wait for a visit, so the build never draws this in advance, which would
  // ask the API while building (and fail when it is asleep or unreachable).
  await connection();

  let lessons;
  let areas;
  try {
    [lessons, { areas }] = await Promise.all([
      listNewestLessons(NEWEST),
      getLessonFilters(),
    ]);
  } catch {
    // The free API may be waking up. The hero still shows, with a way on.
    return (
      <EmptyState as="h2" title="The newest lessons will be back shortly">
        <p>
          We couldn&apos;t load them just now. Try again in a minute, or{" "}
          <Link href="/lessons" className="font-bold text-palm underline">
            browse all lessons
          </Link>
          .
        </p>
      </EmptyState>
    );
  }

  if (lessons.length === 0) {
    return (
      <EmptyState as="h2" title="The first lessons are on their way">
        <p>
          AbodeBase is new, and lessons are being written now. Each one explains
          a single idea, with code you can copy and a quick check at the end.
          You won&apos;t need an account to read them.
        </p>
      </EmptyState>
    );
  }

  return (
    <div className="grid gap-8 xl:grid-cols-[minmax(0,1fr)_18.75rem] xl:items-start">
      <div className="flex min-w-0 flex-col gap-10">
        <section aria-labelledby="new-heading" className="flex flex-col gap-4">
          <div className="flex flex-wrap items-baseline justify-between gap-x-4">
            <h2 id="new-heading">New on AbodeBase</h2>
            <Link
              href="/lessons"
              className="inline-flex min-h-11 items-center font-bold text-palm underline"
            >
              View all lessons
            </Link>
          </div>
          <NewestLessons lessons={lessons} />
        </section>

        {areas.length > 0 && (
          <section
            aria-labelledby="subjects-heading"
            className="flex flex-col gap-4"
          >
            <h2 id="subjects-heading">Browse by subject</h2>
            <SubjectLinks areas={areas} />
          </section>
        )}
      </div>

      <NewHere />
    </div>
  );
}
