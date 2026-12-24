import { NextResponse, type NextRequest } from "next/server";

const apiUrl = process.env.API_URL ?? "http://localhost:8080";
const proxySecret = process.env.ABODEBASE_PROXY_SECRET;

// Passes every /api request on to the Spring API.
export function proxy(request: NextRequest) {
  const { pathname, search } = request.nextUrl;
  const headers = new Headers(request.headers);

  // Never pass on values the browser sent for these.
  headers.delete("x-client-ip");
  headers.delete("x-proxy-secret");

  // A new ID for each request, so the API's log lines for it can be found
  // together. It replaces any ID the browser sent.
  headers.set("x-request-id", crypto.randomUUID());

  const clientIp = request.headers.get("x-forwarded-for")?.split(",")[0].trim();

  if (proxySecret && clientIp) {
    headers.set("x-client-ip", clientIp);
    headers.set("x-proxy-secret", proxySecret);
  }

  return NextResponse.rewrite(new URL(pathname + search, apiUrl), {
    request: { headers },
  });
}

export const config = {
  matcher: "/api/:path*",
};
