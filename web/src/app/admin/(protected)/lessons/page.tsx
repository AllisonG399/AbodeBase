import type { Metadata } from "next";
import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { EmptyState } from "@/components/ui/empty-state";
import { requireAdmin } from "@/features/auth/session";
import {
  countAdminLessons,
  listAdminLessons,
} from "@/features/lessons/admin-lessons";
import { LessonSearch } from "@/features/lessons/lesson-search";
import { LessonTable } from "@/features/lessons/lesson-table";
import { libraryHref, readLibraryView } from "@/features/lessons/library-view";
import { StatusFilter } from "@/features/lessons/status-filter";

export const metadata: Metadata = {
  title: "Lessons",
};

/**
 * The admin's lesson library at /admin/lessons, one page at a time, filtered
 * by ?status= and ?q= (see library-view.ts).
 */
export default async function AdminLessonsPage(
  props: PageProps<"/admin/lessons">,
) {
  // Checked here as well as in the layout: see the layout's comment.
  await requireAdmin();

  const view = readLibraryView(await props.searchParams);

  // Both requests at once, not one after the other.
  const [lessons, counts] = await Promise.all([
    listAdminLessons(view),
    countAdminLessons(),
  ]);

  const shown =
    lessons.totalItems === 0
      ? "No lessons match"
      : lessons.totalItems === 1
        ? "1 lesson"
        : `${lessons.totalItems} lessons`;

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-gutter py-8 md:py-12">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1>Lessons</h1>
        <Link href="/admin/lessons/new" className={buttonClasses("primary")}>
          New lesson
        </Link>
      </div>

      {/* Only when there are truly none: a filter that matches nothing is not this. */}
      {counts.all === 0 ? (
        <EmptyState as="h2" title="No lessons yet">
          <p>
            Lessons are the building blocks of everything else. Write your first
            one; it stays a draft, hidden from visitors, until you publish it.
          </p>
        </EmptyState>
      ) : (
        <>
          <div className="flex flex-wrap items-end justify-between gap-4">
            <StatusFilter counts={counts} view={view} />
            <LessonSearch view={view} />
          </div>

          {/* Always on the page, so a change is announced as the admin types. */}
          <p role="status" className="text-ink-muted">
            {shown}
          </p>

          {lessons.totalItems === 0 ? (
            <EmptyState as="h2" title="Nothing here">
              <p>
                No lessons fit this filter or search. Try other words, or{" "}
                <Link
                  href={libraryHref({ page: 0 })}
                  className="font-bold text-palm underline"
                >
                  show every lesson
                </Link>
                .
              </p>
            </EmptyState>
          ) : (
            <LessonTable lessons={lessons} view={view} />
          )}
        </>
      )}
    </div>
  );
}
