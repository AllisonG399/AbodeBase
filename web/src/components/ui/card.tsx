import type { ComponentProps } from "react";
import { cx } from "@/lib/cx";

export type CardTone = "plain" | "palm" | "sand" | "seaglass";

// ===== Classes =====

const base = "rounded-xl border p-5 shadow-card md:p-7";

const tones: Record<CardTone, string> = {
  plain: "bg-surface border-line",
  palm: "bg-palm-tint border-palm-tint-line",
  sand: "bg-sand border-sand-line",
  seaglass: "bg-seaglass border-seaglass-line",
};

// ===== Props =====

type CardElement = "div" | "section" | "article" | "aside" | "header";

type CardProps = ComponentProps<"div"> & {
  tone?: CardTone;
  as?: CardElement;
};

// ===== Component =====

/** A rounded container. Use `as` when the box means something: aside, section, article or header. */
export function Card({
  tone = "plain",
  as = "div",
  className,
  ...props
}: CardProps) {
  const Element = as;

  return <Element className={cx(base, tones[tone], className)} {...props} />;
}
