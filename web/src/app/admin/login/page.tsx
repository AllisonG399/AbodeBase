import type { Metadata } from "next";
import { LoginForm } from "@/features/auth/login-form";

export const metadata: Metadata = {
  title: "Log in",
};

/** The admin's sign-in page at /admin/login. Not linked from the public site. */
export default function AdminLoginPage() {
  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-3 px-gutter py-8 md:py-12">
      {/* "Welcome back" is a paragraph, so "Log in" stays the only heading. */}
      <p className="font-heading text-h2 text-ink">Welcome back</p>
      <h1>Log in</h1>
      <LoginForm />
    </div>
  );
}
