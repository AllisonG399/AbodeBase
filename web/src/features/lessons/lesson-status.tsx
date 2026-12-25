import { cx } from "@/lib/cx";
import { statusLabels, type LessonStatus as Status } from "./labels";

// ===== Styles =====

// Each status has its own symbol as well as its color, so the color is never
// the only difference.
const styles: Record<Status, { symbol: string; className: string }> = {
  PUBLISHED: { symbol: "●", className: "border-palm-tint-line bg-palm-tint" },
  DRAFT: { symbol: "○", className: "border-sand-line bg-sand" },
  ARCHIVED: { symbol: "□", className: "border-line bg-linen text-ink-muted" },
};

// ===== Component =====

/** A lesson's status, shown by a word and a symbol. */
export function LessonStatus({ status }: { status: Status }) {
  const style = styles[status];

  return (
    <span
      className={cx(
        "inline-flex items-center gap-1.5 rounded-full border px-3 text-sm font-bold whitespace-nowrap text-ink",
        style.className,
      )}
    >
      {/* Hidden from screen readers, which say "Published", not "black circle". */}
      <span aria-hidden="true">{style.symbol}</span>
      {statusLabels[status]}
    </span>
  );
}
