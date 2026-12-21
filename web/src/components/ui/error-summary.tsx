"use client";

import { useEffect, useId, useRef } from "react";

export type SummaryError = {
  message: string;
  /** The id of the field the error is about. Leave out for errors that belong to no field. */
  fieldId?: string;
};

type ErrorSummaryProps = {
  errors: SummaryError[];
  title?: string;
};

/**
 * The errors of a submitted form, focused as soon as it appears so screen
 * readers read it and keyboard users start there. The form passes a new `key`
 * on every submit, so a repeated failure focuses it again.
 */
export function ErrorSummary({
  errors,
  title = "There is a problem",
}: ErrorSummaryProps) {
  const ref = useRef<HTMLDivElement>(null);
  const headingId = useId();

  useEffect(() => {
    ref.current?.focus();
  }, []);

  if (errors.length === 0) {
    return null;
  }

  return (
    <div
      ref={ref}
      tabIndex={-1}
      aria-labelledby={headingId}
      className="rounded-lg border-2 border-terracotta bg-surface p-4"
    >
      <h2 id={headingId} className="flex items-center gap-2 text-xl">
        <span aria-hidden="true">!</span>
        {title}
      </h2>

      <ul className="mt-2 flex flex-col">
        {errors.map((error) => (
          <li key={error.message}>
            {error.fieldId ? (
              <a
                href={`#${error.fieldId}`}
                onClick={(event) => {
                  event.preventDefault();
                  document.getElementById(error.fieldId!)?.focus();
                }}
                className="inline-flex min-h-11 items-center text-terracotta underline"
              >
                {error.message}
              </a>
            ) : (
              <span className="text-ink">{error.message}</span>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
