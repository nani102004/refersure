import ProtectedLayout from "@/components/layouts/protected-layout";
import React from "react";

export default function Layout({ children }: { children: React.ReactNode }) {
  return <ProtectedLayout>{children}</ProtectedLayout>;
}
