import { cx } from "@/lib/cx";
import { useId, type ComponentProps } from "react";

type TextAreaFieldProps = ComponentProps<"textarea"> & {
  /** Always visible. Never rely on a placeholder instead. */
  label: string;
  /** Read before typing. */
  hint?: string;
  /** A list, because the API's fieldErrors give several messages per field. */
  error?: string | string[];
};

/**
 * A labelled box for several lines of text, such as a text or code block,
 * with its hint and error linked by aria-describedby, styled like TextField.
 */
export function TextAreaField({
  label,
  hint,
  error,
  id,
  className,
  ...props
}: TextAreaFieldProps) {
  const generatedId = useId();
  const areaId = id ?? generatedId;
  const hintId = `${areaId}-hint`;
  const errorId = `${areaId}-error`;

  const errors = (Array.isArray(error) ? error : [error]).filter(
    (message): message is string => Boolean(message),
  );
  const hasError = errors.length > 0;

  // Only IDs that exist: an empty or broken aria-describedby is an axe error.
  const describedBy =
    [hint ? hintId : null, hasError ? errorId : null]
      .filter(Boolean)
      .join(" ") || undefined;

  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={areaId} className="font-semibold text-ink">
        {label}
      </label>

      {hint && (
        <p id={hintId} className="text-sm text-ink-muted">
          {hint}
        </p>
      )}

      {/* text-base (16 px) stops iPhones zooming in on focus. */}
      <textarea
        id={areaId}
        aria-describedby={describedBy}
        aria-invalid={hasError || undefined}
        className={cx(
          "min-h-11 w-full rounded-md border bg-surface px-3 py-2 text-base text-ink",
          hasError ? "border-terracotta" : "border-ink-muted",
          className,
        )}
        {...props}
      />

      {hasError && (
        <ul
          id={errorId}
          className="flex flex-col gap-0.5 text-sm text-terracotta"
        >
          {errors.map((message) => (
            <li key={message} className="flex gap-1.5">
              <span aria-hidden="true" className="font-bold">
                !
              </span>
              <span>
                <span className="sr-only">Error: </span>
                {message}
              </span>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
