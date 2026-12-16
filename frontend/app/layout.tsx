import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "ReLoop — Industrial Circular Economy & Waste Exchange OS",
  description: "Enterprise Multi-Tenant Circular Economy, Material Traceability & Resource Intelligence Platform",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
