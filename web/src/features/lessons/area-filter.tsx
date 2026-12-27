import Link from "next/link";
import { cx } from "@/lib/cx";
import { type Area, areaLabels } from "./labels";
import { type LearnView, learnHref } from "./learn-view";

/**
 * "All" and the areas that published lessons use, as links. Each keeps the
 * language or tool and the order, and starts again at the first page. The
 * chosen one is marked by aria-current, a filled pill and a tick, never by
 * color alone.
 */
export function AreaFilter({
  areas,
  view,
}: {
  areas: Area[];
  view: LearnView;
}) {
  // Always in the same order as the learning areas, whatever the API sends.
  const inUse = (Object.keys(areaLabels) as Area[]).filter((area) =>
    areas.includes(area),
  );
  const choices: { area?: Area; label: string }[] = [
    { label: "All" },
    ...inUse.map((area) => ({ area, label: areaLabels[area] })),
  ];

  return (
    <nav aria-label="Filter by area">
      <ul className="flex flex-wrap gap-2">
        {choices.map(({ area, label }) => {
          const current = view.area === area;

          return (
            <li key={label}>
              <Link
                href={learnHref({ ...view, area, page: 0 })}
                aria-current={current ? "page" : undefined}
                className={cx(
                  "inline-flex min-h-11 items-center gap-1.5 rounded-full border px-4 font-bold no-underline",
                  current
                    ? "border-palm bg-palm text-white"
                    : "border-palm-tint-line bg-surface text-palm",
                )}
              >
                {label}
                {current && <span aria-hidden="true">✓</span>}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
