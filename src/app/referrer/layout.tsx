"use client";
import { NavigationLayout } from "@/components/layouts/navigation-layout";
import { ReactNode } from "react";
import AuthLayout from "@/components/layouts/auth-layout";

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <AuthLayout allowedRoles={["REFERRER"]}>
      <NavigationLayout isCandidate={false}>
        {children}
      </NavigationLayout>
    </AuthLayout>
  );
}
