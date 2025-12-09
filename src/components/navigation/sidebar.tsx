"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { cn } from "@/lib/utils";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { X } from "lucide-react";
import type { NavItem } from "@/types/nav";

interface SidebarProps {
  sidebarOpen: boolean;
  setSidebarOpen: (open: boolean) => void;
  navigation: NavItem[];
}

export function Sidebar({ sidebarOpen, setSidebarOpen, navigation }: SidebarProps) {
  const pathname = usePathname();
  
  return (
    <>
      {/* Mobile sidebar */}
      <div className={cn("fixed inset-0 z-50 lg:hidden", sidebarOpen ? "block" : "hidden")}>
        <div className="fixed inset-0 bg-slate-600/75" onClick={() => setSidebarOpen(false)} />
        <div className="fixed inset-y-0 left-0 w-64 bg-white dark:bg-slate-800 shadow-xl">
          <div className="flex items-center justify-between p-4 border-b">
            <Logo />
            <Button variant="ghost" size="sm" onClick={() => setSidebarOpen(false)}>
              <X className="h-5 w-5" />
            </Button>
          </div>
          <NavLinks navigation={navigation} pathname={pathname} onLinkClick={() => setSidebarOpen(false)} />
        </div>
      </div>
      
      {/* Desktop sidebar */}
      <div className="hidden lg:fixed lg:inset-y-0 lg:left-0 lg:w-64 lg:block">
        <div
          className="flex flex-col h-full bg-white dark:bg-slate-800 border-r border-slate-200 dark:border-slate-700">
          <div className="flex items-center space-x-2 p-6 border-b">
            <Logo />
          </div>
          <NavLinks navigation={navigation} pathname={pathname} />
        </div>
      </div>
    </>
  );
}

function Logo() {
  return (
    <div className="flex items-center space-x-2">
      <div className="w-8 h-8 bg-gradient-to-r from-blue-600 to-purple-600 rounded-lg flex items-center justify-center">
        <span className="text-white font-bold text-sm">R</span>
      </div>
      <span className="text-xl font-bold">Refersure</span>
    </div>
  );
}

function NavLinks({
                    navigation,
                    pathname,
                    onLinkClick = () => {
                    },
                  }: {
  navigation: NavItem[]
  pathname: string
  onLinkClick?: () => void
}) {
  return (
    <nav className="p-4 space-y-2">
      {navigation.map((item) => (
        <Link
          key={item.name}
          href={item.href}
          className={cn(
            "flex items-center justify-between px-3 py-2 rounded-lg text-sm font-medium transition-colors",
            pathname === item.href
              ? "bg-blue-100 text-blue-700 dark:bg-blue-900 dark:text-blue-300"
              : "text-slate-600 hover:text-slate-900 hover:bg-slate-100 dark:text-slate-300 dark:hover:text-white dark:hover:bg-slate-700",
          )}
          onClick={onLinkClick}
        >
          <div className="flex items-center space-x-3">
            <item.icon className="h-5 w-5" />
            <span>{item.name}</span>
          </div>
          {item.badge && <Badge className="bg-red-500 text-white">{item.badge}</Badge>}
        </Link>
      ))}
    </nav>
  );
}
