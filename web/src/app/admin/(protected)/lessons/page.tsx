import type { Metadata } from "next";
import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { EmptyState } from "@/components/ui/empty-state";
import { requireAdmin } from "@/features/auth/session";
import { listAdminLessons } from "@/features/lessons/admin-lessons";
import { LessonTable } from "@/features/lessons/lesson-table";

export const metadata: Metadata = {
  title: "Lessons",
};

/** The admin's lesson library at /admin/lessons, one page at a time (?page=). */
export default async function AdminLessonsPage(
  props: PageProps<"/admin/lessons">,
) {
  // Checked here as well as in the layout: see the layout's comment.
  await requireAdmin();

  // A missing or nonsense ?page= becomes the first page, never an error.
  const query = await props.searchParams;
  const page = Math.max(0, Math.floor(Number(query.page)) || 0);
  const lessons = await listAdminLessons(page);

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-gutter py-8 md:py-12">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1>Lessons</h1>
        <Link href="/admin/lessons/new" className={buttonClasses("primary")}>
          New lesson
        </Link>
      </div>

      {lessons.totalItems === 0 ? (
        <EmptyState as="h2" title="No lessons yet">
          <p>
            Lessons are the building blocks of everything else. Write your first
            one; it stays a draft, hidden from visitors, until you publish it.
          </p>
        </EmptyState>
      ) : (
        <LessonTable lessons={lessons} />
      )}
    </div>
  );
}
