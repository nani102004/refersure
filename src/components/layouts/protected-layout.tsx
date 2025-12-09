"use client";

import { useCurrentUser } from "@/api/auth/auth.query";
import { useRouter } from "next/navigation";
import { ReactNode, useEffect } from "react";

type ProtectedLayoutProps = {
  children: ReactNode;
};

export default function ProtectedLayout({ children }: ProtectedLayoutProps) {
  const router = useRouter();
  const { data: user, isLoading } = useCurrentUser();
  
  useEffect(() => {
    if (isLoading) return;
    
    if (!user) {
      router.push("/auth");
    }
  }, [user, isLoading, router]);
  
  if (isLoading || !user) {
    return null;
  }
  
  return <>{children}</>;
}
