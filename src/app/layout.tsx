import type { Metadata } from "next";
import "./globals.css";
import React from "react";
import Providers from "@/providers/providers";
import { Poppins } from "next/font/google";
import { Toaster } from "@/components/ui/sonner";

export const metadata: Metadata = {
  title: "Refersure - Get Job Referrals & Earn Rewards | Professional Referral Platform",
  description: "Connect with employee referrers to land your dream job or earn rewards by referring candidates. Refersure makes job referrals simple, secure, and rewarding for everyone.",
  openGraph: {
    title: "Refersure - Professional Job Referral Platform",
    description: "Get referred to top companies or earn rewards by helping others. Join thousands of professionals using Refersure to advance their careers.",
    url: "https://refersure.com/",
    siteName: "Refersure",
    type: "website",
    locale: "en_US",
    images: [
      {
        url: `${process.env.NEXT_PUBLIC_BASE_URL}/og.png`,
        width: 1200,
        height: 630,
        alt: "Refersure - Professional Job Referral Platform",
        type: "image/png",
      },
    ],
  },
};

const poppins = Poppins({
  weight: ["100", "200", "300", "400", "500", "600", "700", "800", "900"],
  variable: "--font-poppins",
  subsets: ["latin"],
});

export default function RootLayout({
                                     children,
                                   }: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="en" suppressHydrationWarning>
    <body className={`mx-auto antialiased ${poppins.className} max-w-screen-presentation`}>
    <Providers>
      {children}
      <Toaster position="top-right" />
    </Providers>
    </body>
    </html>
  );
}
