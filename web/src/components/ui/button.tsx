import { cx } from "@/lib/cx";
import type { ComponentProps } from "react";

// No "use client": the button has no state of its own, so it works in server and client components.

export type ButtonVariant = "primary" | "flashcard" | "quiz" | "plain";

// ===== Classes =====

// min-h-11 is 44 px, the smallest comfortable touch target.
const base =
  "inline-flex min-h-11 items-center justify-center gap-2 px-4 py-2 font-semibold motion-safe:transition-colors disabled:cursor-not-allowed disabled:opacity-60 aria-disabled:cursor-not-allowed aria-disabled:opacity-60";

// Terracotta and sea glass have no darker token, so they darken with brightness on hover.
const variants: Record<ButtonVariant, string> = {
  primary: "rounded-full bg-palm text-white hover:bg-palm-deep",
  flashcard: "rounded-full bg-terracotta text-white hover:brightness-90",
  quiz: "rounded-full bg-seaglass-deep text-white hover:brightness-90",
  plain:
    "rounded-md border border-line bg-surface text-palm hover:bg-palm-tint",
};

/**
 * The classes for a button, for links that should look like one.
 * Pass layout classes such as `w-full` in `className`, never colors: that is what a variant is for.
 */
export function buttonClasses(
  variant: ButtonVariant = "primary",
  className?: string,
): string {
  return cx(base, variants[variant], className);
}

// ===== Component =====

type ButtonProps = ComponentProps<"button"> & {
  variant?: ButtonVariant;
};

/** A button that defaults to `type="button"`, so it never submits a form by accident. */
export function Button({
  variant = "primary",
  type = "button",
  className,
  ...props
}: ButtonProps) {
  return (
    <button
      type={type}
      className={buttonClasses(variant, className)}
      {...props}
    />
  );
}
