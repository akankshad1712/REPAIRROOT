import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "REPAIRROOT — Product Trust Passport",
  description: "Portable product identity and verifiable repair history."
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body>{children}</body></html>;
}
