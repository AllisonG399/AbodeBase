import { cx } from "@/lib/cx";

// Redrawn from docs/design/abodebase-icon.svg. The Driftwood colors are final
// artwork, so they stay here rather than in the design tokens.

/**
 * The AbodeBase house icon. Hidden from screen readers: it always sits next
 * to the word "AbodeBase", which names the link.
 */
export function Logo({ className }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 552 590"
      fill="none"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      focusable="false"
      className={cx("shrink-0", className)}
    >
      <g stroke="#5a4232" strokeWidth="30">
        <path d="M25 241 275 18l250 223" />
        <path d="M84 196v282h382V196" />
        <path d="M406 52h66v118l-66-58z" fill="#5a4232" />
        <path d="M204 264l-54 54 54 55M346 264l54 54-54 55" strokeWidth="22" />
        <path d="M39 568h472" />
      </g>
      <path d="M80 520h390" stroke="#b76f4c" strokeWidth="31" />
      <g stroke="#5f7048" strokeWidth="10">
        <path d="M269 250v118q0 20-20 20h-8M293 358v28q0 18-16 20-15 3-15 18" />
        <circle cx="232" cy="389" r="10" />
        <circle cx="293" cy="345" r="10" />
        <circle cx="262" cy="434" r="10" />
      </g>
      <path
        d="M264 256c-10-46 18-66 46-76 22-8 36-22 43-40 6 60-10 118-70 120 2-30 14-50 34-68-26 14-42 34-46 64z"
        fill="#5f7048"
      />
    </svg>
  );
}
