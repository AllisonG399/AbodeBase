import { useId, type ComponentProps } from "react";

type TextFieldProps = ComponentProps<"input"> & {
  /** Always visible. Never rely on a placeholder instead. */
  label: string;
  /** Read before typing, for example the password rules. */
  hint?: string;
  /** A list, because the API's fieldErrors give several messages per field. */
  error?: string | string[];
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
    <div
      className={["flex flex-col gap-1", className].filter(Boolean).join(" ")}
    >
      <label htmlFor={inputId} className="font-semibold text-ink">
        {label}
      </label>

      {hint && (
        <p id={hintId} className="text-sm text-ink-muted">
          {hint}
        </p>
      )}

      {/* text-base (16 px) stops iPhones zooming in on focus. */}
      <input
        id={inputId}
        aria-describedby={describedBy}
        aria-invalid={hasError || undefined}
        className={[
          "min-h-11 w-full rounded-md border bg-surface px-3 py-2 text-base text-ink",
          hasError ? "border-terracotta" : "border-ink-muted",
        ].join(" ")}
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
