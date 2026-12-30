import type { NextConfig } from "next";
import { withSentryConfig } from "@sentry/nextjs/config";

// React uses eval for better error messages in development only.
const isDev = process.env.NODE_ENV === "development";

// The content security policy from ADR-0013: one rule per line.
const contentSecurityPolicy = [
  "default-src 'self'",
  `script-src 'self' 'unsafe-inline'${isDev ? " 'unsafe-eval'" : ""}`,
  "style-src 'self' 'unsafe-inline'",
  // Lesson images come from Cloudinary (ADR-0007).
  "img-src 'self' data: blob: https://res.cloudinary.com",
  "font-src 'self'",
  "connect-src 'self'",
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
  "upgrade-insecure-requests",
].join("; ");

// Sent with every response (ADR-0013).
const securityHeaders = [
  { key: "Content-Security-Policy", value: contentSecurityPolicy },
  // Always use HTTPS for the next two years, even if someone types http://.
  { key: "Strict-Transport-Security", value: "max-age=63072000" },
  // Never guess a file's type: treat it as what the server says it is.
  { key: "X-Content-Type-Options", value: "nosniff" },
  // Older browsers' version of frame-ancestors 'none'.
  { key: "X-Frame-Options", value: "DENY" },
  // Other sites see only "abodebase", never the full address a visitor came from.
  { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
  // The site never needs the camera, microphone or location, so no page can ask.
  {
    key: "Permissions-Policy",
    value: "camera=(), microphone=(), geolocation=(), browsing-topics=()",
  },
];

const nextConfig: NextConfig = {
  reactCompiler: true,
  // Don't tell every visitor which framework the site runs on.
  poweredByHeader: false,
  // Images are sized by Cloudinary, not by Next.js's own image service.
  images: {
    loader: "custom",
    loaderFile: "./src/lib/cloudinary-loader.ts",
  },
  // Every path gets the security headers.
  async headers() {
    return [{ source: "/:path*", headers: securityHeaders }];
  },
};

// Sentry's build step (ADR-0014).
export default withSentryConfig(nextConfig, {
  // No source maps yet: none are made or uploaded.
  sourcemaps: { upload: false },
  // Don't send Sentry's own build statistics to Sentry.
  telemetry: false,
});
