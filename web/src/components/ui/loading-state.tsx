import { cx } from "@/lib/cx";

// ===== Props =====

type LoadingStateProps = {
  /** Say what is loading, for example "Loading courses…". */
  label?: string;
  className?: string;
};

// ===== Component =====

/**
 * A polite live region, so screen readers say the label without interrupting.
 * The text is always visible: a spinner alone means nothing to many people.
 * Under reduced motion the spinner stands still.
 */
export function LoadingState({
  label = "Loading…",
  className,
}: LoadingStateProps) {
  return (
    <div
      role="status"
      className={cx("flex items-center gap-3 text-ink-muted", className)}
    >
      <span
        aria-hidden="true"
        className="size-5 shrink-0 rounded-full border-2 border-palm-tint-line border-t-palm motion-safe:animate-spin"
      />
      <span>{label}</span>
    </div>
  );
}
