import Link from "next/link";
import type { Area } from "./labels";
import { areaLabels } from "./labels";
import { learnHref } from "./learn-view";

/** The areas that have published lessons, each opening Learn filtered to it. */
export function SubjectLinks({ areas }: { areas: Area[] }) {
  return (
    <ul className="grid rounded-xl border border-line bg-surface px-5 shadow-card md:grid-cols-2 md:gap-x-10 md:px-7">
      {areas.map((area) => (
        // Two columns from tablets: the last row has no line under it.
        <li
          key={area}
          className="border-b border-line last:border-b-0 md:[&:nth-child(odd):nth-last-child(2)]:border-b-0"
        >
          <Link
            href={learnHref({ area, sort: "NEWEST", page: 0 })}
            className="flex min-h-14 items-center justify-between gap-3 font-heading text-xl text-ink no-underline hover:underline"
          >
            {areaLabels[area]}
            <span aria-hidden="true">→</span>
          </Link>
        </li>
      ))}
    </ul>
  );
}
