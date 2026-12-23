import { requireAdmin } from "@/features/auth/session";

/**
 * Every page in this group is for the admin only. This check covers the first
 * visit; each page also calls requireAdmin(), because a layout does not run
 * again when moving between the pages inside it.
 */
export default async function ProtectedAdminLayout({
  children,
}: LayoutProps<"/admin">) {
  await requireAdmin();

  return children;
}
