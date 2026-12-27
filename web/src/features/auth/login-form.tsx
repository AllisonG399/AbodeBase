"use client";

import { Button } from "@/components/ui/button";
import { PasswordField } from "@/components/ui/password-field";
import { TextField } from "@/components/ui/text-field";
import { api, ApiError, prepareCsrfToken, unwrap } from "@/lib/api/client";
import { useRouter } from "next/navigation";
import { useEffect, useRef, useState, type SubmitEvent } from "react";

type FieldErrors = { identifier?: string[]; password?: string[] };

const UNREACHABLE = "We couldn't reach AbodeBase. Please try again.";

/** The log in form: username or email, password and the Log in button. */
export function LoginForm() {
  const router = useRouter();

  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  const identifierRef = useRef<HTMLInputElement>(null);
  const passwordRef = useRef<HTMLInputElement>(null);

  // Ask for the CSRF token as soon as the page opens. This also wakes the
  // sleeping API host while the visitor types.
  useEffect(() => {
    prepareCsrfToken();
  }, []);

  // Shows errors under their fields and moves focus to the first of them.
  function showFieldErrors(errors: FieldErrors) {
    setFieldErrors(errors);

    if (errors.identifier) {
      identifierRef.current?.focus();
    } else if (errors.password) {
      passwordRef.current?.focus();
    }
  }

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault();

    // A second press while waiting must not send a second login.
    if (busy) {
      return;
    }

    // Clear old errors, so a repeated message is announced again.
    setFieldErrors({});
    setFormError("");

    // ===== Empty fields =====

    // The password is not trimmed: spaces can be part of it.
    const empty: FieldErrors = {};
    if (!identifier.trim()) {
      empty.identifier = ["Enter your username or email."];
    }
    if (!password) {
      empty.password = ["Enter your password."];
    }
    if (empty.identifier || empty.password) {
      showFieldErrors(empty);
      return;
    }

    // ===== Log in =====

    setBusy(true);

    try {
      await unwrap(
        api.POST("/api/auth/login", { body: { identifier, password } }),
      );

      // replace, not push: Back should not return to the log in page.
      router.replace("/admin");
      // The admin layout is not drawn again on its own; refresh it so the
      // header shows the menu and the log out button.
      router.refresh();
    } catch (error) {
      setBusy(false);

      // A network failure, the API still waking up, or a crash: never show the raw error.
      if (
        !(error instanceof ApiError) ||
        error.status === 0 ||
        error.status >= 500
      ) {
        setFormError(UNREACHABLE);
        return;
      }

      const { identifier: identifierErrors, password: passwordErrors } =
        error.fieldErrors;
      if (identifierErrors || passwordErrors) {
        showFieldErrors({
          identifier: identifierErrors,
          password: passwordErrors,
        });
        return;
      }

      // 401 and 429: the API's own message, the same for every failed login.
      setFormError(error.message);
    }
  }

  return (
    <form noValidate onSubmit={handleSubmit} className="flex flex-col gap-5">
      <TextField
        ref={identifierRef}
        label="Username or email"
        name="identifier"
        autoComplete="username"
        autoCapitalize="none"
        spellCheck={false}
        value={identifier}
        onChange={(event) => setIdentifier(event.target.value)}
        error={fieldErrors.identifier}
      />

      <PasswordField
        ref={passwordRef}
        label="Password"
        name="password"
        autoComplete="current-password"
        value={password}
        onChange={(event) => setPassword(event.target.value)}
        error={fieldErrors.password}
      />

      {/* Always on the page, so screen readers announce it when the text changes. */}
      <p
        role="alert"
        className="flex gap-1.5 text-sm text-terracotta empty:hidden"
      >
        {formError && (
          <>
            <span aria-hidden="true" className="font-bold">
              !
            </span>
            <span>{formError}</span>
          </>
        )}
      </p>

      {/* aria-disabled, not disabled, so keyboard focus stays on the button. */}
      <Button
        type="submit"
        className="w-full"
        aria-disabled={busy || undefined}
      >
        {busy ? "Logging in…" : "Log in"}
      </Button>
    </form>
  );
}
