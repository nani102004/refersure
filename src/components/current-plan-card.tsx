"use client";

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { useRouter } from "next/navigation";
import { Building, Crown, Rocket, Star, Users, Zap } from "lucide-react";
import { useCurrentSubscription } from "@/api/subscription/subscription.query";
import { useCurrentUser } from "@/api/auth/auth.query";

export function CurrentPlanCard() {
  const router = useRouter();
  const { data: user } = useCurrentUser();
  const { data } = useCurrentSubscription();
  
  const subscription = data?.userSubscription;
  const plan = data?.subscriptionPlan;
  
  const isPlanBasic = !plan || plan?.planName === "Basic";
  const isPlanPro = plan?.planName === "Pro";
  const isPlanUltra = plan?.planName === "Ultra";
  
  const usageStats = [
    {
      label: "Referral Requests",
      used: user?.referralQuota ?? 0,
      total: subscription?.referrals ?? 0,
      color: "bg-blue-600",
      icon: <Users className="h-4 w-4 text-blue-600" />,
    },
    {
      label: "Marketplace Quota",
      used: user?.marketplaceQuota ?? 0,
      total: subscription?.marketplaceQuota ?? 0,
      color: "bg-green-600",
      icon: <Building className="h-4 w-4 text-green-600" />,
    },
    {
      label: "Boosts",
      used: user?.boostQuota ?? 0,
      total: subscription?.boosts ?? 0,
      color: "bg-purple-600",
      icon: <Rocket className="h-4 w-4 text-purple-600" />,
    },
  ];
  
  return (
    <Card className="shadow-lg border border-slate-200 dark:border-slate-800">
      <CardHeader className="flex flex-col md:flex-row md:items-center justify-between">
        <div>
          <CardTitle className="flex items-center space-x-2 text-lg md:text-xl">
            {isPlanBasic ? (
              <Star className="h-5 w-5 text-slate-600" />
            ) : isPlanPro ? (
              <Zap className="h-5 w-5 text-blue-600" />
            ) : (
              <Crown className="h-5 w-5 text-purple-600" />
            )}
            <span>{isPlanBasic ? "Basic" : plan?.planName} Plan</span>
          </CardTitle>
          <CardDescription>Your subscription usage and details</CardDescription>
        </div>
        
        <Button
          onClick={() => router.push("/candidate/plans")}
          disabled={isPlanUltra}
          className="bg-gradient-to-r from-blue-500 to-purple-500 hover:from-purple-600 hover:to-blue-600 text-white"
        >
          <Crown className="h-4 w-4 mr-2" />
          {isPlanUltra ? "Ultimate Plan" : "Upgrade Plan"}
        </Button>
      </CardHeader>
      
      <CardContent className="space-y-6">
        {/* Expiry */}
        {subscription?.endDate && (
          <div className="p-3 rounded-lg bg-slate-50 dark:bg-slate-800 flex flex-wrap items-center w-fit gap-4">
            <div className="flex items-center gap-2">
              <span className="text-sm font-medium text-slate-600 dark:text-slate-300">
                Plan Expires On:
              </span>
              <span className="font-semibold text-slate-900 dark:text-white">
                {new Date(subscription.endDate).toLocaleDateString("en-US", {
                  year: "numeric",
                  month: "short",
                  day: "numeric",
                })}
              </span>
            </div>
            {subscription?.remainingMonths !== undefined && (
              <span
                className="px-3 py-1 rounded-full text-xs font-medium bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-300">
                {subscription.remainingMonths}{" "}
                {subscription.remainingMonths === 1 ? "month" : "months"} left
              </span>
            )}
          </div>
        )}
        
        {/* Usage Stats */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {usageStats.map((stat) => {
            const percent =
              stat.total > 0 ? Math.min(100, Math.round((stat.used / stat.total) * 100)) : 0;
            
            return (
              <div
                key={stat.label}
                className="p-4 border rounded-lg bg-white dark:bg-slate-900 shadow-sm"
              >
                <div className="flex items-center justify-between mb-2 text-sm">
                  <span className="flex items-center gap-1 font-medium">
                    {stat.icon}
                    {stat.label}
                  </span>
                  <span className="text-slate-600">
                    {stat.used}/{stat.total}
                  </span>
                </div>
                <div className="w-full bg-slate-200 dark:bg-slate-700 rounded-full h-2">
                  <div
                    className={`${stat.color} h-2 rounded-full transition-all`}
                    style={{ width: `${percent}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </CardContent>
    </Card>
  );
}
