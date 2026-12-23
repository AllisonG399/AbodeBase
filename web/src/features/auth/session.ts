// Who is signed in, checked on the server. Admin pages call requireAdmin()
// before showing anything. The API still checks every admin request itself:
// this only decides which page a visitor sees.
import "server-only";

import { redirect } from "next/navigation";
import { cache } from "react";

import type { components } from "@/lib/api/schema";
import { serverApi } from "@/lib/api/server";

type CurrentUser = components["schemas"]["CurrentUserResponse"];

/** The signed-in user, or null when nobody is signed in. */
export const getCurrentUser = cache(async (): Promise<CurrentUser | null> => {
  const api = await serverApi();
  const { data, response } = await api.GET("/api/auth/me");

  // 401 is the API's normal answer for "nobody is signed in".
  if (response.status === 401) {
    return null;
  }

  // Anything else unexpected is a real fault: error.tsx shows a friendly page.
  if (!response.ok || !data) {
    throw new Error(
      `Checking the session failed with status ${response.status}.`,
    );
  }

  return data;
});

/** The admin, or a redirect to the log in page for anyone else. */
export const requireAdmin = cache(async (): Promise<CurrentUser> => {
  const user = await getCurrentUser();

  if (!user || !user.roles.includes("ADMIN")) {
    redirect("/admin/login");
  }

  return user;
});
