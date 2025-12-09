"use client";

import { useCurrentUser } from "@/api/auth/auth.query";
import { useRouter } from "next/navigation";
import { ReactNode, useEffect } from "react";
import { UserRole } from "@/types/user";

type ExcludeRolesLayoutProps = {
  children: ReactNode;
  excludedRoles: UserRole[];
  redirectTo?: string;
};

export default function ExcludeRolesLayout({
                                             children,
                                             excludedRoles,
                                             redirectTo = "/",
                                           }: ExcludeRolesLayoutProps) {
  const router = useRouter();
  const { data: user, isLoading } = useCurrentUser();
  
  useEffect(() => {
    if (isLoading) return;
    
    if (!user) {
      router.push("/auth");
      return;
    }
    
    const roles = user.userRoles || [];
    
    const hasExcludedRole = excludedRoles.some((role) => roles.includes(role));
    
    if (hasExcludedRole) {
      router.push(redirectTo);
    }
  }, [user, isLoading, excludedRoles, redirectTo, router]);
  
  if (
    isLoading ||
    !user ||
    excludedRoles.some((role) => user.userRoles?.includes(role))
  ) {
    return null;
  }
  
  return <>{children}</>;
}
