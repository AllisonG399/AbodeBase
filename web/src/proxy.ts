import { NextResponse, type NextRequest } from "next/server";

const apiUrl = process.env.API_URL ?? "http://localhost:8080";

// Passes every /api request on to the Spring API.
export function proxy(request: NextRequest) {
  const { pathname, search } = request.nextUrl;

  return NextResponse.rewrite(new URL(pathname + search, apiUrl));
}

export const config = {
  matcher: "/api/:path*",
};