"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

// ===== Links =====

const links = [
  { href: "/admin", label: "Home" },
  { href: "/admin/lessons", label: "Lessons" },
];

// Home is current only on /admin itself; Lessons also on its inner pages.
function isCurrent(pathname: string, href: string) {
  return href === "/admin"
    ? pathname === href
    : pathname === href || pathname.startsWith(`${href}/`);
}

// ===== Component =====

/** The admin's menu. A client component only because it reads the current path. */
export function AdminNav() {
  const pathname = usePathname();

  return (
    <nav aria-label="Admin">
      <ul className="flex flex-wrap gap-1">
        {links.map((link) => (
          <li key={link.href}>
            <Link
              href={link.href}
              aria-current={isCurrent(pathname, link.href) ? "page" : undefined}
              className="inline-flex min-h-11 items-center rounded-md px-3.5 font-semibold text-ink hover:underline aria-[current=page]:bg-palm-tint aria-[current=page]:font-extrabold"
            >
              {link.label}
            </Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}
