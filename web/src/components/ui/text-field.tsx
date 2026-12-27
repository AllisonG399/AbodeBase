import { cx } from "@/lib/cx";
import { type ReactNode, useId, type ComponentProps } from "react";

type TextFieldProps = ComponentProps<"input"> & {
  /** Always visible. Never rely on a placeholder instead. */
  label: string;
  /** Read before typing, for example the password rules. */
  hint?: string;
  /** A list, because the API's fieldErrors give several messages per field. */
  error?: string | string[];
  /** A control shown inside the right end of the input, such as a show password button. */
  trailing?: ReactNode;
};

/**
 * A labelled input. The hint and error are linked with aria-describedby, so
 * screen readers read them with the field. Errors are not announced here:
 * the form announces them once, on submit.
 */
export function TextField({
  label,
  hint,
  error,
  trailing,
  id,
  className,
  ...props
}: TextFieldProps) {
  const generatedId = useId();
  const inputId = id ?? generatedId;
  const hintId = `${inputId}-hint`;
  const errorId = `${inputId}-error`;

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
      <label htmlFor={inputId} className="font-semibold text-ink">
        {label}
      </label>

      {hint && (
        <p id={hintId} className="text-sm text-ink-muted">
          {hint}
        </p>
      )}

      {/* text-base (16 px) stops iPhones zooming in on focus. A field that can't
          be changed (readOnly or disabled) looks it: linen and muted text, with
          the border kept at 3:1 so the box is still clear. */}
      <div className="relative">
        <input
          id={inputId}
          aria-describedby={describedBy}
          aria-invalid={hasError || undefined}
          className={cx(
            "min-h-11 w-full rounded-md border bg-surface px-3 py-2 text-base text-ink read-only:cursor-default read-only:bg-linen read-only:text-ink-muted",
            hasError ? "border-terracotta" : "border-ink-muted",
            trailing ? "pr-12" : "",
          )}
          {...props}
        />
        {trailing && (
          <div className="absolute inset-y-0 right-0 flex items-center">
            {trailing}
          </div>
        )}
      </div>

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
