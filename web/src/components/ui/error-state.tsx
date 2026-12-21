import type { ReactNode } from "react";
import { Button } from "@/components/ui/button";
import { cx } from "@/lib/cx";

// No "use client": imported by a client component such as error.tsx it runs in
// the browser and onRetry works; a server component can use it without onRetry.

// ===== Props =====

type ErrorStateProps = {
  title?: string;
  /** Friendly text written for the reader. Never show a raw error message. */
  children?: ReactNode;
  /** Shows a "Try again" button when given. */
  onRetry?: () => void;
  /** h2 inside a page that has its own h1; h1 when the error is the page. */
  as?: "h1" | "h2" | "h3";
  className?: string;
};

const headingSizes = {
  h1: "text-3xl",
  h2: "text-2xl",
  h3: "text-xl",
};

// ===== Component =====

/**
 * Something failed to load. role="alert" makes screen readers say it at once,
 * because this box does not take focus (unlike ErrorSummary, which does).
 */
export function ErrorState({
  title = "Something went wrong",
  children,
  onRetry,
  as = "h2",
  className,
}: ErrorStateProps) {
  const Heading = as;

  return (
    <div
      role="alert"
      className={cx(
        "flex flex-col items-start gap-3 rounded-xl border-2 border-terracotta bg-surface p-5 md:p-7",
        className,
      )}
    >
      <Heading className={cx("flex items-center gap-2", headingSizes[as])}>
        <span aria-hidden="true">!</span>
        {title}
      </Heading>
      {children}
      {onRetry && (
        <Button variant="plain" onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  );
}
