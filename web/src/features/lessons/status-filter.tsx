import Link from "next/link";
import { cx } from "@/lib/cx";
import type { components } from "@/lib/api/schema";
import { type LessonStatus, statusLabels } from "./labels";
import { type LibraryView, libraryHref } from "./library-view";

type LessonCounts = components["schemas"]["LessonCountsResponse"];

// The order in admin-lessons.html: everything first, then the statuses.
const choices: { status?: LessonStatus; label: string }[] = [
  { label: "All" },
  { status: "PUBLISHED", label: statusLabels.PUBLISHED },
  { status: "DRAFT", label: statusLabels.DRAFT },
  { status: "ARCHIVED", label: statusLabels.ARCHIVED },
];

function countFor(counts: LessonCounts, status?: LessonStatus): number {
  if (status === "PUBLISHED") return counts.published;
  if (status === "DRAFT") return counts.draft;
  if (status === "ARCHIVED") return counts.archived;
  return counts.all;
}

/**
 * Links that show one status at a time, each with how many lessons it holds.
 * Each keeps the search and starts again at the first page. The chosen one is
 * marked by aria-current, a filled pill and a tick, never by color alone.
 */
export function StatusFilter({
  counts,
  view,
}: {
  counts: LessonCounts;
  view: LibraryView;
}) {
  return (
    <nav aria-label="Filter by status">
      <ul className="flex flex-wrap gap-2">
        {choices.map(({ status, label }) => {
          const current = view.status === status;

          return (
            <li key={label}>
              <Link
                href={libraryHref({ ...view, status, page: 0 })}
                aria-current={current ? "page" : undefined}
                className={cx(
                  "inline-flex min-h-11 items-center gap-1.5 rounded-full border px-4 font-bold no-underline",
                  current
                    ? "border-palm bg-palm text-white"
                    : "border-palm-tint-line bg-surface text-palm",
                )}
              >
                {/* A real space, so it is read "Draft 3", not "Draft3". */}
                {label}{" "}
                <span className="font-semibold">
                  {countFor(counts, status)}
                </span>
                {current && <span aria-hidden="true">✓</span>}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
