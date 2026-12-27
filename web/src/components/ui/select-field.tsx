import { cx } from "@/lib/cx";
import { useId, type ComponentProps } from "react";

type SelectFieldProps = ComponentProps<"select"> & {
  /** Always visible. */
  label: string;
  /** Read before choosing. */
  hint?: string;
  /** A list, because the API's fieldErrors give several messages per field. */
  error?: string | string[];
};

/**
 * A labelled choice from a list, with its hint and error linked by
 * aria-describedby, styled like TextField. Pass the <option>s as children.
 */
export function SelectField({
  label,
  hint,
  error,
  id,
  className,
  children,
  ...props
}: SelectFieldProps) {
  const generatedId = useId();
  const selectId = id ?? generatedId;
  const hintId = `${selectId}-hint`;
  const errorId = `${selectId}-error`;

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
    <div className={cx("flex flex-col gap-1", className)}>
      <label htmlFor={selectId} className="font-semibold text-ink">
        {label}
      </label>

      {hint && (
        <p id={hintId} className="text-sm text-ink-muted">
          {hint}
        </p>
      )}

      {/* text-base (16 px) stops iPhones zooming in on focus. */}
      <select
        id={selectId}
        aria-describedby={describedBy}
        aria-invalid={hasError || undefined}
        className={cx(
          "min-h-11 w-full rounded-md border bg-surface px-3 py-2 text-base text-ink",
          hasError ? "border-terracotta" : "border-ink-muted",
        )}
        {...props}
      >
        {children}
      </select>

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
