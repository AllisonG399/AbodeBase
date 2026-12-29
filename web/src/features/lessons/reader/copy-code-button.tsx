"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";

type CopyState = "idle" | "copied" | "failed";

const messages: Record<CopyState, string> = {
  idle: "",
  copied: "Copied",
  failed: "Couldn't copy. Select the code and copy it instead.",
};

/**
 * Copies a code example. The button keeps one name; what happened is said in a
 * status line next to it, which screen readers announce.
 */
export function CopyCodeButton({ code }: { code: string }) {
  const [state, setState] = useState<CopyState>("idle");

  async function copy() {
    setState("idle");
    try {
      await navigator.clipboard.writeText(code);
      setState("copied");
    } catch {
      setState("failed");
    }
  }

  return (
    <div className="flex flex-wrap items-center justify-end gap-2">
      <p role="status" className="text-sm text-ink-muted empty:hidden">
        {messages[state]}
      </p>
      <Button variant="plain" onClick={copy}>
        Copy code
      </Button>
    </div>
  );
}
