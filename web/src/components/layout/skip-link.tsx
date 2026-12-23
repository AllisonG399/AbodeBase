/**
 * The first thing a keyboard reaches in every header. Hidden until focused,
 * then it floats just below the header, lined up with the logo. Its parent
 * must be `relative`.
 */
export function SkipLink() {
  return (
    <a
      href="#main"
      className="sr-only focus:not-sr-only focus:absolute focus:top-full focus:left-gutter focus:z-10 focus:mt-2 focus:inline-flex focus:min-h-11 focus:items-center focus:rounded-md focus:border focus:border-line focus:bg-surface focus:px-4 focus:font-semibold focus:text-palm focus:shadow-overlay"
    >
      Skip to content
    </a>
  );
}
