import { LoadingState } from "@/components/ui/loading-state";

/** Shown while the admin check waits for the API, which can take up to a minute while it wakes. */
export default function Loading() {
  return (
    <div className="mx-auto w-full max-w-page px-gutter py-8 md:py-12">
      <LoadingState label="Checking that you're signed in…" />
    </div>
  );
}
