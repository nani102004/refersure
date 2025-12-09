"use client";

import { Building2, CreditCard, FileText, Menu, Settings } from "lucide-react";
import React, { useState } from "react";
import { Sidebar, UserMenu, FeedBack } from "@/components/navigation";
import { NavItem } from "@/types/nav";
import { Button } from "@/components/ui/button";
import { Notification } from "@/components/notification";
import { useCandidateApplications } from "@/api/application/application.query";
import { useCurrentUser } from "@/api/auth/auth.query";
import { useReferrerApplications } from "@/api/referrer-applications/applications.query";

interface CandidateLayoutProps {
  children: React.ReactNode,
  isCandidate: boolean,
}

export function NavigationLayout({ children, isCandidate = true }: CandidateLayoutProps) {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const { data: user } = useCurrentUser()
  const { data: candidateApplications = [] } = useCandidateApplications(user?.userId || "")
  const { data: referrerApplications = [] } = useReferrerApplications(user?.userId || "")

  const candidateNav: NavItem[] = [
    // { name: "Dashboard", href: "/candidate", icon: LayoutDashboard },
    {
      name: "Applications",
      href: "/candidate/applications",
      icon: FileText,
      badge: candidateApplications.filter(({ status }) => ["ASSIGNED", "MATCHING"].includes(status)).length || undefined
    },
    { name: "Company hub", href: "/candidate/company", icon: Building2 },
    { name: "Plans", href: "/candidate/plans", icon: CreditCard },
    { name: "Settings", href: "/candidate/settings", icon: Settings }
  ];

  const referrerNav: NavItem[] = [
    // { name: "Dashboard", href: "/referrer", icon: LayoutDashboard },
    {
      name: "Applications",
      href: "/referrer/applications",
      icon: FileText,
      badge: referrerApplications.filter(({ status }) => ["ASSIGNED", "MATCHING"].includes(status)).length || undefined
    },
    { name: "Marketplace", href: "/referrer/marketplace", icon: Building2 },
    { name: "Settings", href: "/referrer/settings", icon: Settings },
  ];

  return (
    <div className="min-h-dvh">
      <Sidebar sidebarOpen={sidebarOpen} setSidebarOpen={setSidebarOpen}
        navigation={isCandidate ? candidateNav : referrerNav} />
      <div className="lg:pl-64">
        <div className="sticky top-0 z-40 bg-white dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700">
          <div className="flex items-center justify-between px-4 py-4">
            <Button variant="secondary" size="icon" className="lg:hidden" onClick={() => setSidebarOpen(true)}>
              <Menu className="h-5 w-5" />
            </Button>
            <div className="ml-auto flex items-center space-x-4">
              <FeedBack isCandidate={isCandidate} />
              <Notification />
              <UserMenu isCandidate={isCandidate} />
            </div>
          </div>
        </div>
        <main className="p-6">{children}</main>
      </div>
    </div>
  );
}
