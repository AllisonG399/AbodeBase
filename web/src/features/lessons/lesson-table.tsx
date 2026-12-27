import Link from "next/link";
import { Card } from "@/components/ui/card";
import { Tag } from "@/components/ui/tag";
import type { components } from "@/lib/api/schema";
import { areaLabels, formatDate } from "./labels";
import { LessonStatus } from "./lesson-status";
import { type LibraryView, libraryHref } from "./library-view";

type LessonPage = components["schemas"]["PageResponseAdminLessonResponse"];
type Lesson = components["schemas"]["AdminLessonResponse"];

// ===== Pieces =====

function Topics({ lesson }: { lesson: Lesson }) {
  if (lesson.topics.length === 0) {
    return <span className="text-ink-muted">None</span>;
  }

  return (
    <span className="flex flex-wrap gap-1.5">
      {lesson.topics.map((topic) => (
        <Tag key={topic}>{topic}</Tag>
      ))}
    </span>
  );
}

function Area({ lesson }: { lesson: Lesson }) {
  return lesson.area ? (
    areaLabels[lesson.area]
  ) : (
    <span className="text-ink-muted">None</span>
  );
}

function TitleLink({ lesson }: { lesson: Lesson }) {
  return (
    <>
      <Link
        href={`/admin/lessons/${lesson.id}`}
        className="inline-flex min-h-11 items-center font-bold text-ink underline"
      >
        {lesson.title}
      </Link>
      <span className="block font-mono text-sm text-ink-muted">
        /lessons/{lesson.slug}
      </span>
    </>
  );
}

// Each link keeps the status and search, and changes only the page.
function Pages({ lessons, view }: { lessons: LessonPage; view: LibraryView }) {
  if (lessons.totalPages <= 1) {
    return null;
  }

  const linkClass =
    "inline-flex min-h-11 items-center rounded-md px-3 font-bold text-palm underline";

  return (
    <nav aria-label="Pages" className="flex flex-wrap items-center gap-4">
      {lessons.page > 0 && (
        <Link
          href={libraryHref({ ...view, page: lessons.page - 1 })}
          className={linkClass}
        >
          Previous page
        </Link>
      )}
      <span className="text-ink-muted">
        Page {lessons.page + 1} of {lessons.totalPages}
      </span>
      {lessons.page < lessons.totalPages - 1 && (
        <Link
          href={libraryHref({ ...view, page: lessons.page + 1 })}
          className={linkClass}
        >
          Next page
        </Link>
      )}
    </nav>
  );
}

// ===== Component =====

/**
 * The lesson library: a table on tablets and up, stacked cards on phones,
 * where a table would not fit. Only one of the two is shown at a time.
 */
export function LessonTable({
  lessons,
  view,
}: {
  lessons: LessonPage;
  view: LibraryView;
}) {
  return (
    <div className="flex flex-col gap-4">
      <p className="text-ink-muted">
        {lessons.totalItems === 1
          ? "1 lesson"
          : `${lessons.totalItems} lessons`}
      </p>

      <Card className="hidden md:block">
        <table className="w-full border-collapse text-left">
          <thead>
            <tr className="border-b border-line text-sm text-ink-muted">
              <th scope="col" className="px-3 py-2 font-bold">
                Lesson
              </th>
              <th scope="col" className="px-3 py-2 font-bold">
                Status
              </th>
              <th scope="col" className="px-3 py-2 font-bold">
                Area
              </th>
              <th scope="col" className="px-3 py-2 font-bold">
                Languages and tools
              </th>
              <th scope="col" className="px-3 py-2 font-bold">
                Updated
              </th>
            </tr>
          </thead>
          <tbody>
            {lessons.items.map((lesson) => (
              <tr
                key={lesson.id}
                className="border-b border-line last:border-b-0"
              >
                <td className="px-3 py-3 align-middle">
                  <TitleLink lesson={lesson} />
                </td>
                <td className="px-3 py-3 align-middle">
                  <LessonStatus status={lesson.status} />
                </td>
                <td className="px-3 py-3 align-middle">
                  <Area lesson={lesson} />
                </td>
                <td className="px-3 py-3 align-middle">
                  <Topics lesson={lesson} />
                </td>
                <td className="px-3 py-3 align-middle whitespace-nowrap">
                  {formatDate(lesson.updatedAt)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      <ul className="flex flex-col gap-3 md:hidden">
        {lessons.items.map((lesson) => (
          <li key={lesson.id}>
            <Card className="flex flex-col gap-2">
              <div>
                <TitleLink lesson={lesson} />
              </div>
              <dl className="grid grid-cols-[auto_minmax(0,1fr)] items-center gap-x-3 gap-y-2 text-base">
                <dt className="text-sm font-bold text-ink-muted">Status</dt>
                <dd>
                  <LessonStatus status={lesson.status} />
                </dd>
                <dt className="text-sm font-bold text-ink-muted">Area</dt>
                <dd>
                  <Area lesson={lesson} />
                </dd>
                <dt className="text-sm font-bold text-ink-muted">Languages</dt>
                <dd>
                  <Topics lesson={lesson} />
                </dd>
                <dt className="text-sm font-bold text-ink-muted">Updated</dt>
                <dd>{formatDate(lesson.updatedAt)}</dd>
              </dl>
            </Card>
          </li>
        ))}
      </ul>

      <Pages lessons={lessons} view={view} />
    </div>
  );
}
