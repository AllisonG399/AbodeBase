import { LoadingState } from "@/components/ui/loading-state";

/**
 * Shown while the Learn page waits for the API. Usually that is a moment, but
 * the free API can take a minute to wake when no answer is kept yet.
 */
export default function Loading() {
  return (
    <div className="mx-auto w-full max-w-page px-gutter py-8 md:py-12">
      <LoadingState label="Loading lessons…" />
    </div>
  );
}
