import type { ReactNode } from "react";
import { Card } from "@/components/ui/card";
import { cx } from "@/lib/cx";

// ===== Props =====

type EmptyStateProps = {
  title: string;
  /** A friendly message, and a link if there is somewhere useful to go. */
  children?: ReactNode;
  /** h2 inside a page that has its own h1; h1 when the empty state is the page. */
  as?: "h1" | "h2" | "h3";
  className?: string;
};

const headingSizes = {
  h1: "text-3xl",
  h2: "text-2xl",
  h3: "text-xl",
};

// ===== Component =====

/** Shown when there is nothing to list yet. Write the message warmly, never "No data". */
export function EmptyState({
  title,
  children,
  as = "h2",
  className,
}: EmptyStateProps) {
  const Heading = as;

  return (
    <Card tone="sand" className={cx("flex flex-col gap-3", className)}>
      <Heading className={headingSizes[as]}>{title}</Heading>
      {children}
    </Card>
  );
}
