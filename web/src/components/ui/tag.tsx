import type { ComponentProps } from "react";
import { cx } from "@/lib/cx";

export type TagTone = "palm" | "sand" | "seaglass";

// ===== Classes =====

const base = "inline-block rounded-sm px-2.5 py-0.5 text-sm text-ink";

const tones: Record<TagTone, string> = {
  palm: "bg-palm-tint",
  sand: "bg-sand",
  seaglass: "bg-seaglass",
};

// ===== Props =====

type TagProps = ComponentProps<"span"> & {
  tone?: TagTone;
};

// ===== Component =====

/** A short label such as "Beginner". The text carries the meaning, never only the color. */
export function Tag({ tone = "palm", className, ...props }: TagProps) {
  return <span className={cx(base, tones[tone], className)} {...props} />;
}
