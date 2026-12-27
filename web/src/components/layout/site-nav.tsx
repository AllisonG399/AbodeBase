"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useEffect, useId, useRef, useState } from "react";
import { cx } from "@/lib/cx";

// ===== Links =====

// Each page joins when it exists: Learning paths, Articles and Resources later.
const links = [{ href: "/lessons", label: "Learn" }];

// A link is current on its own page and the pages inside it.
function isCurrent(pathname: string, href: string) {
  return pathname === href || pathname.startsWith(`${href}/`);
}

const linkClass =
  "inline-flex min-h-11 w-full items-center rounded-md px-3.5 font-semibold text-ink hover:underline aria-[current=page]:bg-palm-tint aria-[current=page]:font-extrabold";

function NavLinks({ onChoose }: { onChoose?: () => void }) {
  const pathname = usePathname();

  return (
    <ul className="flex flex-col gap-1 xl:flex-row">
      {links.map((link) => (
        <li key={link.href}>
          <Link
            href={link.href}
            aria-current={isCurrent(pathname, link.href) ? "page" : undefined}
            className={linkClass}
            onClick={onChoose}
          >
            {link.label}
          </Link>
        </li>
      ))}
    </ul>
  );
}

// ===== Component =====

/**
 * The site's main links. From 1280 px they sit in the header; below that a
 * Menu button opens them in a panel under the header (not a drawer). Escape,
 * a click outside or choosing a link closes it, and Escape returns focus to
 * the button. Only one of the two is shown at a time, so each is "Main".
 */
export function SiteNav() {
  const [open, setOpen] = useState(false);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const panelRef = useRef<HTMLElement>(null);
  const panelId = useId();

  // Listening only while open, and stopping when it closes.
  useEffect(() => {
    if (!open) {
      return;
    }

    function onKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpen(false);
        buttonRef.current?.focus();
      }
    }

    function onPointerDown(event: PointerEvent) {
      const target = event.target as Node;
      if (
        !panelRef.current?.contains(target) &&
        !buttonRef.current?.contains(target)
      ) {
        setOpen(false);
      }
    }

    document.addEventListener("keydown", onKeyDown);
    document.addEventListener("pointerdown", onPointerDown);
    return () => {
      document.removeEventListener("keydown", onKeyDown);
      document.removeEventListener("pointerdown", onPointerDown);
    };
  }, [open]);

  return (
    <>
      {/* Beside the logo, as in the admin header; anything after it sits at the right. */}
      <nav aria-label="Main" className="hidden xl:mr-auto xl:block">
        <NavLinks />
      </nav>

      <button
        ref={buttonRef}
        type="button"
        aria-label="Menu"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={() => setOpen((isOpen) => !isOpen)}
        className={cx(
          "ml-auto inline-flex size-11 items-center justify-center rounded-md border xl:hidden",
          open
            ? "border-palm-tint-line bg-palm-tint text-ink"
            : "border-line bg-surface text-ink hover:bg-palm-tint",
        )}
      >
        <svg
          viewBox="0 0 24 24"
          width="24"
          height="24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          aria-hidden="true"
          focusable="false"
        >
          <path d="M4 7h16M4 12h16M4 17h16" />
        </svg>
      </button>

      {/* Right after the button, so Tab goes from the button into the links. */}
      <nav
        ref={panelRef}
        id={panelId}
        aria-label="Main"
        hidden={!open}
        className="absolute inset-x-0 top-full z-30 border-b border-line bg-surface px-gutter pt-2.5 pb-4 shadow-overlay xl:hidden"
      >
        <NavLinks onChoose={() => setOpen(false)} />
      </nav>
    </>
  );
}
