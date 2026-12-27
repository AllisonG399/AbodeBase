import { LoadingState } from "@/components/ui/loading-state";

/** Shown while a lesson's page waits for the API, as on the Learn page. */
export default function Loading() {
  return (
    <div className="mx-auto w-full max-w-page px-gutter py-8 md:py-12">
      <LoadingState label="Loading the lesson…" />
    </div>
  );
}
