"use client";

import { useCurrentUser } from "@/api/auth/auth.query";
import { useRouter } from "next/navigation";
import { ReactNode, useEffect } from "react";
import { UserRole } from "@/types/user";

type AuthLayoutProps = {
  children: ReactNode;
  allowedRoles: UserRole[];
};

export default function AuthLayout({ children, allowedRoles }: AuthLayoutProps) {
  const router = useRouter();
  const { data: user, isLoading } = useCurrentUser();
  
  useEffect(() => {
    if (isLoading) return;
    
    if (!user) {
      router.push("/auth");
      return;
    }
    
    const roles = user.userRoles || [];
    
    const hasAllowedRole = allowedRoles.some((role) => roles.includes(role));
    
    if (!hasAllowedRole) {
      if (roles.includes("CANDIDATE")) {
        router.push("/candidate");
      } else if (roles.includes("REFERRER")) {
        router.push("/referrer");
      } else {
        router.push("/onboarding");
      }
    }
  }, [user, isLoading, allowedRoles, router]);
  
  if (isLoading || !user || !allowedRoles.some((role) => user.userRoles?.includes(role))) {
    return null;
  }
  
  return <>{children}</>;
}
