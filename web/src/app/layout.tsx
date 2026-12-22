import type { Metadata } from "next";
import { JetBrains_Mono, Marcellus, Mulish } from "next/font/google";
import "./globals.css";

// Marcellus has a single weight, so it must be named; the other two are variable fonts.
const marcellus = Marcellus({
  variable: "--font-marcellus",
  weight: "400",
  subsets: ["latin"],
});

const mulish = Mulish({
  variable: "--font-mulish",
  subsets: ["latin"],
});

const jetbrainsMono = JetBrains_Mono({
  variable: "--font-jetbrains-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: {
    template: "%s – AbodeBase",
    default: "AbodeBase: your home base for tech education",
  },
  description: "Your home base for tech education",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      className={`${marcellus.variable} ${mulish.variable} ${jetbrainsMono.variable} h-full antialiased`}
    >
      <body className="flex min-h-full flex-col">{children}</body>
    </html>
  );
}
