"use client";

import { Button } from "@/components/ui/button";
import { logout } from "@/lib/api/client";
import { useRouter } from "next/navigation";
import { useState } from "react";

/** Ends the session on the API, then goes back to the log in page. */
export function LogoutButton() {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function handleClick() {
    // A second press while waiting must not send a second logout.
    if (busy) {
      return;
    }

    setBusy(true);
    setError("");

    try {
      await logout();
      router.replace("/admin/login");
      // The admin layout is not drawn again on its own; refresh it so the
      // header drops the menu and this button.
      router.refresh();
    } catch {
      setBusy(false);
      setError("We couldn't log you out. Please try again.");
    }
  }

  return (
    <div className="flex flex-col items-start gap-2">
      <Button
        variant="plain"
        onClick={handleClick}
        aria-disabled={busy || undefined}
      >
        {busy ? "Logging out…" : "Log out"}
      </Button>

      {/* Always on the page, so screen readers announce it when the text changes. */}
      <p
        role="alert"
        className="flex gap-1.5 text-sm text-terracotta empty:hidden"
      >
        {error && (
          <>
            <span aria-hidden="true" className="font-bold">
              !
            </span>
            <span>{error}</span>
          </>
        )}
      </p>
    </div>
  );
}
