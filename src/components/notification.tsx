"use client";

import React, { useEffect, useRef, useTransition } from "react";
import {
  Bell,
  Info,
  CheckCircle,
  AlertTriangle,
  XCircle,
  AlertOctagon,
  Clock,
  X,
  RefreshCw,
} from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import {
  useNotifications,
  useMarkNotificationsAsRead,
} from "@/api/notification/notification.query";
import { NotificationType } from "@/types/notification";
import { useRouter } from "next/navigation";
import axios from "axios";

const typeStyles: Record<
  NotificationType,
  {
    icon: React.ElementType;
    variant: "info" | "success" | "warning" | "error";
    iconColor: string;
    bgColor: string;
    borderColor: string;
  }
> = {
  INFO: {
    icon: Info,
    variant: "info",
    iconColor: "text-blue-600",
    bgColor: "bg-blue-50",
    borderColor: "border-blue-200",
  },
  SUCCESS: {
    icon: CheckCircle,
    variant: "success",
    iconColor: "text-emerald-600",
    bgColor: "bg-emerald-50",
    borderColor: "border-emerald-200",
  },
  WARNING: {
    icon: AlertTriangle,
    variant: "warning",
    iconColor: "text-amber-600",
    bgColor: "bg-amber-50",
    borderColor: "border-amber-200",
  },
  ERROR: {
    icon: XCircle,
    variant: "error",
    iconColor: "text-rose-600",
    bgColor: "bg-rose-50",
    borderColor: "border-rose-200",
  },
  ACTION_REQUIRED: {
    icon: AlertOctagon,
    variant: "info",
    iconColor: "text-purple-600",
    bgColor: "bg-purple-50",
    borderColor: "border-purple-200",
  },
};

const sleep = (ms: number) => new Promise((res) => setTimeout(res, ms));

const formatTimeAgo = (dateString: string) => {
  const date = new Date(dateString);
  const now = new Date();
  const diffInHours = Math.floor((now.getTime() - date.getTime()) / (1000 * 60 * 60));
  
  if (diffInHours < 1) return "Just now";
  if (diffInHours < 24) return `${diffInHours}h ago`;
  if (diffInHours < 168) return `${Math.floor(diffInHours / 24)}d ago`;
  return date.toLocaleDateString();
};

export const Notification = () => {
  const {
    data: notifications = [],
    refetch,
  } = useNotifications();
  const [isPending, startTransition] = useTransition();
  const { mutate: markAsRead } = useMarkNotificationsAsRead();
  const router = useRouter();
  const shownToastIds = useRef<Set<string>>(new Set());
  
  useEffect(() => {
    notifications?.forEach((n) => {
      if (!n.isRead && !shownToastIds.current.has(n.notificationId)) {
        shownToastIds.current.add(n.notificationId);
        const { variant } = typeStyles[n.type];
        toast[variant](n.title);
      }
    });
  }, [notifications]);
  
  const unread = notifications.filter((n) => !n.isRead);
  const hasUnread = unread.length > 0;
  
  const handleRedirect = (url: string) => {
    try {
      const isAbsolute = /^https?:\/\//i.test(url);
      if (isAbsolute) {
        window.open(url, "_blank");
      } else {
        router.push(url);
      }
    } catch {
      console.error("Invalid redirect URL:", url);
    }
  };
  
  const handleAction = async (actionUrl: string) => {
    try {
      await axios.post(actionUrl);
      toast.success("Action completed");
    } catch {
      toast.error("Action failed");
    }
  };
  
  return (
    <Popover>
      <PopoverTrigger asChild>
        <Button
          variant="ghost"
          size="icon"
          className="relative size-10 [&_svg]:size-[1.125rem] rounded-full hover:bg-slate-100 transition-all duration-200 group"
        >
          <Bell className="transition-transform group-hover:scale-110" />
          {hasUnread && (
            <>
              <span className="absolute -top-1 -right-1 inline-flex h-5 w-5 items-center justify-center rounded-full bg-gradient-to-r from-red-500 to-red-600 text-xs font-medium text-white shadow-lg">
                {unread.length > 9 ? "9+" : unread.length}
              </span>
              <span className="absolute -top-1 -right-1 inline-flex h-5 w-5 rounded-full bg-red-500 opacity-75 animate-ping" />
            </>
          )}
        </Button>
      </PopoverTrigger>
      
      <PopoverContent
        align="end"
        className="w-[420px] max-h-[600px] p-0 shadow-2xl border-0 bg-white/95 backdrop-blur-sm"
        sideOffset={8}
      >
        {/* Header */}
        <div className="flex items-center justify-between border-b border-slate-200/60 bg-gradient-to-r from-slate-50 to-slate-100/50 px-6 py-4">
          <div>
            <h4 className="text-lg font-semibold text-slate-900">Notifications</h4>
            <p className="text-sm text-slate-500 mt-0.5">
              {hasUnread ? `${unread.length} unread` : "All caught up"}
            </p>
          </div>
          
          <div className="flex gap-2 items-center">
            <Button
              size="sm"
              variant="outline"
              className="h-8 w-8 p-0 text-slate-600 hover:text-slate-800 hover:bg-white"
              onClick={() => {
                startTransition(async () => {
                  await Promise.all([
                    refetch(),
                    sleep(500),
                  ]);
                });
              }}
            >
              <RefreshCw className={`w-4 h-4 transition-transform ${isPending ? "animate-spin" : ""}`} />
            </Button>
            
            {hasUnread && (
              <Button
                variant="outline"
                size="sm"
                className="text-xs font-medium bg-white/80 hover:bg-white border-slate-200 text-slate-700 hover:text-slate-900 transition-all duration-200"
                onClick={() => markAsRead(unread.map((n) => n.notificationId))}
              >
                Mark all read
              </Button>
            )}
          </div>
        </div>
        
        {/* Notification List */}
        <div className="max-h-[500px] overflow-y-auto px-4 py-3 space-y-3">
          {notifications.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-12 px-6">
              <div className="w-16 h-16 bg-slate-100 rounded-full flex items-center justify-center mb-4">
                <Bell className="h-8 w-8 text-slate-400" />
              </div>
              <h3 className="text-lg font-medium text-slate-900 mb-2">No notifications</h3>
              <p className="text-sm text-slate-500 text-center">
                You&#39;re all caught up! New notifications will appear here.
              </p>
            </div>
          ) : (
            notifications.map((n) => {
              const { icon: Icon, iconColor, bgColor, borderColor } = typeStyles[n.type];
              const isUnread = !n.isRead;
              
              return (
                <div
                  key={n.notificationId}
                  onClick={() => {
                    if (n.redirectUrl) handleRedirect(n.redirectUrl);
                  }}
                  className={`flex flex-col gap-2 p-4 rounded-md border shadow-sm cursor-pointer hover:shadow-md transition
                    ${bgColor} ${borderColor}
                  `}
                >
                  <div className="flex items-start gap-3">
                    <div className={`w-8 h-8 rounded-full border ${bgColor} ${borderColor} flex items-center justify-center`}>
                      <Icon className={`h-5 w-5 ${iconColor}`} />
                    </div>
                    
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between gap-2">
                        <p className="text-sm font-semibold text-slate-900">{n.title}</p>
                        {isUnread && (
                          <button
                            onClick={(e) => {
                              e.stopPropagation();
                              markAsRead([n.notificationId]);
                            }}
                            className="text-slate-400 hover:text-slate-600"
                          >
                            <X className="w-4 h-4" />
                          </button>
                        )}
                      </div>
                      <p className="text-sm text-slate-600 mt-1">{n.message}</p>
                      <div className="flex items-center gap-1 mt-2">
                        <Clock className="w-3 h-3 text-slate-400" />
                        <span className="text-xs text-slate-500">{formatTimeAgo(n.createdAt)}</span>
                      </div>
                      
                      {n.actions?.length > 0 && (
                        <div className="mt-3 flex flex-wrap gap-2">
                          {n.actions.map((action) => (
                            <Button
                              key={action.value}
                              variant="outline"
                              size="sm"
                              className="h-8 px-3 text-xs font-medium bg-white hover:bg-slate-50 border-slate-200 transition-all duration-200 hover:border-slate-300"
                              onClick={async (e) => {
                                e.stopPropagation();
                                await handleAction(action.actionPayload);
                              }}
                            >
                              {action.label}
                            </Button>
                          ))}
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </div>
      </PopoverContent>
    </Popover>
  );
};
