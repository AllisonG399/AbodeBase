import type { Metadata } from "next";
import Link from "next/link";
import { EmptyState } from "@/components/ui/empty-state";
import { AreaFilter } from "@/features/lessons/area-filter";
import { areaLabels } from "@/features/lessons/labels";
import { LearnOptions } from "@/features/lessons/learn-options";
import { LessonCard } from "@/features/lessons/lesson-card";
import { learnHref, readLearnView } from "@/features/lessons/learn-view";
import {
  getLessonFilters,
  listPublishedLessons,
} from "@/features/lessons/public-lessons";

// The answers are kept for a few minutes, then asked for again (lib/api/public.ts).
export const revalidate = 300;

export const metadata: Metadata = {
  title: "Learn",
  description:
    "Every published lesson on AbodeBase, by area and by language or tool.",
};

const pageLinkClass =
  "inline-flex min-h-11 items-center rounded-md px-3 font-bold text-palm underline";

/**
 * The Learn page at /lessons: every published lesson as a card, whether or not
 * it is in a course (ADR-0015), filtered by area and by language or tool, newest
 * first or A to Z. Courses join this page in milestone 7.
 */
export default async function LearnPage(props: PageProps<"/lessons">) {
  // Read the address before anything else. It makes the page depend on each
  // visit, so the build never draws it in advance, which would ask the API
  // while building (and fail when the API is asleep or unreachable). The API's
  // answers are still kept for a few minutes.
  const query = await props.searchParams;

  // Only areas and topics that published lessons use are accepted.
  const filters = await getLessonFilters();
  const view = readLearnView(query, filters);
  const lessons = await listPublishedLessons(view);

  const nothingPublished =
    filters.areas.length === 0 && lessons.totalItems === 0;
  const topicName = filters.topics.find((t) => t.slug === view.topic)?.name;
  const which = [topicName, view.area && areaLabels[view.area]]
    .filter(Boolean)
    .join(" ");

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-8 px-gutter py-8 md:py-12">
      <div className="flex flex-col gap-3">
        <h1>Learn</h1>
        <p className="max-w-prose text-lg text-ink-muted">
          Go straight to the one lesson you need. Each one stands on its own.
        </p>
      </div>

      {nothingPublished ? (
        <EmptyState as="h2" title="The first lessons are on their way">
          <p>
            Lessons appear here as soon as they are published. You won&apos;t
            need an account to read them.
          </p>
        </EmptyState>
      ) : (
        <>
          <div className="flex flex-wrap items-end justify-between gap-4">
            <AreaFilter areas={filters.areas} view={view} />
            <LearnOptions view={view} topics={filters.topics} />
          </div>

          <section
            aria-labelledby="lesson-list"
            className="flex flex-col gap-4"
          >
            <div className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1">
              <h2 id="lesson-list">
                {which ? `${which} lessons` : "All lessons"}
              </h2>
              {/* Always on the page, so a change is announced. */}
              <p role="status" className="text-ink-muted">
                {lessons.totalItems === 1
                  ? "1 lesson"
                  : `${lessons.totalItems} lessons`}
              </p>
            </div>

            {lessons.totalItems === 0 ? (
              <EmptyState as="h3" title={`No ${which} lessons yet`}>
                <p>
                  Nothing has been published here so far.{" "}
                  <Link
                    href={learnHref({ sort: view.sort, page: 0 })}
                    className="font-bold text-palm underline"
                  >
                    Show all lessons
                  </Link>
                  .
                </p>
              </EmptyState>
            ) : (
              <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
                {lessons.items.map((lesson) => (
                  <li key={lesson.slug}>
                    <LessonCard lesson={lesson} />
                  </li>
                ))}
              </ul>
            )}

            {lessons.totalPages > 1 && (
              <nav
                aria-label="Pages"
                className="flex flex-wrap items-center gap-4"
              >
                {lessons.page > 0 && (
                  <Link
                    href={learnHref({ ...view, page: lessons.page - 1 })}
                    className={pageLinkClass}
                  >
                    Previous page
                  </Link>
                )}
                <span className="text-ink-muted">
                  Page {lessons.page + 1} of {lessons.totalPages}
                </span>
                {lessons.page < lessons.totalPages - 1 && (
                  <Link
                    href={learnHref({ ...view, page: lessons.page + 1 })}
                    className={pageLinkClass}
                  >
                    Next page
                  </Link>
                )}
              </nav>
            )}
          </section>
        </>
      )}
    </div>
  );
}
