import type { Metadata } from "next";
import { LoginForm } from "@/features/auth/login-form";

export const metadata: Metadata = {
  title: "Log in",
};

/** The admin's sign-in page at /admin/login. Not linked from the public site. */
export default function AdminLoginPage() {
  return (
    // Phones: no side padding, so the band reaches both edges of the screen.
    <div className="flex flex-1 flex-col pb-8 md:items-center md:justify-center md:px-gutter md:py-12">
      <div className="grid w-full md:max-w-4xl md:grid-cols-[1.1fr_1fr] md:overflow-hidden md:rounded-xl md:border md:border-line md:bg-surface md:shadow-overlay">
        {/* First in the code, so it is first on phones and for screen readers. */}
        <div className="flex flex-col items-center justify-center gap-2 rounded-band bg-wall px-6 py-7 text-center shadow-band md:col-start-2 md:row-start-1 md:rounded-panel md:px-10 md:py-14 md:pl-14 md:shadow-panel">
          {/* "Welcome back" is a paragraph, so "Log in" stays the only heading. */}
          <p className="font-heading text-h1 text-ink">Welcome back</p>
          <p className="text-ink">Your home base for tech education</p>
        </div>

        <div className="flex w-full max-w-md flex-col gap-5 justify-self-center px-gutter pt-7 md:col-start-1 md:row-start-1 md:p-12">
          <h1 className="text-center">Log in</h1>
          <LoginForm />
        </div>
      </div>
    </div>
  );
}
