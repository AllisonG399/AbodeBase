"use client";

import { useEffect, useRef, type ReactNode } from "react";

// The xl breakpoint in globals.css.
const WIDE = "(min-width: 80rem)";

/**
 * A box that folds up below 1280 px, so it doesn't push the page's content
 * down, and opens by itself from 1280 px, where it sits beside the content.
 *
 * It is the browser's own <details>: screen readers hear its title as a
 * button that is collapsed or expanded, and it works by keyboard and touch.
 * Without JavaScript it starts closed at every width and still opens. Give it
 * padding-free surroundings: the title bar and the content pad themselves.
 */
export function FoldBelowWide({
  title,
  children,
}: {
  title: string;
  children: ReactNode;
}) {
  const ref = useRef<HTMLDetailsElement>(null);

  // Follows the width: open from 1280 px, closed below, also when the window
  // is resized across that edge. In between, the visitor opens and closes it.
  useEffect(() => {
    const wide = window.matchMedia(WIDE);
    const follow = () => {
      if (ref.current) {
        ref.current.open = wide.matches;
      }
    };
    follow();
    wide.addEventListener("change", follow);
    return () => wide.removeEventListener("change", follow);
  }, []);

  return (
    <details ref={ref} className="group">
      <summary className="flex min-h-12 cursor-pointer list-none items-center justify-between gap-3 rounded-xl px-5 font-bold [&::-webkit-details-marker]:hidden">
        {title}
        <svg
          aria-hidden="true"
          viewBox="0 0 24 24"
          className="size-5 shrink-0 group-open:rotate-180 motion-safe:transition-transform"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="m6 9 6 6 6-6" />
        </svg>
      </summary>
      <div className="px-5 pb-5">{children}</div>
    </details>
  );
}
