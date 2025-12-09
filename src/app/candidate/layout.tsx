"use client";
import { NavigationLayout } from "@/components/layouts/navigation-layout";
import { ReactNode } from "react";
import AuthLayout from "@/components/layouts/auth-layout";

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <AuthLayout allowedRoles={["CANDIDATE"]}>
      <NavigationLayout isCandidate={true}>
        {children}
      </NavigationLayout>
    </AuthLayout>
  );
}
