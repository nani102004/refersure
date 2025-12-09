"use client";

import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { CheckCircle, X, Star, Zap, Crown } from "lucide-react";
import { motion } from "framer-motion";
import { useSubscriptionPlan } from "@/api/subscription/subscription.query";
import { SubscriptionPlan } from "@/types/subscription";
import { useState } from "react";

export default function PricingSection() {
 
  const { data: plans = [] } = useSubscriptionPlan();

  // Group plans by name (only include 1-month plans)
  const groupPlansByName = (plans: SubscriptionPlan[]) => {
    const grouped: Record<
      string,
      Omit<
        SubscriptionPlan,
        | "planId"
        | "validityInMonths"
        | "costInINR"
        | "costInUSD"
        | "oldCostInINR"
        | "oldCostInUSD"
      > & {
        options: {
          planId: string;
          validityInMonths: number;
          costInINR: number;
          oldCostInINR?: number;
        }[];
      }
    > = {};

    plans
      .filter((plan) => plan.validityInMonths === 1) 
      .forEach((plan) => {
        const {
          planId,
          validityInMonths,
          costInINR,
          oldCostInINR,
          ...sharedFields
        } = plan;
        if (!grouped[plan.planName]) {
          grouped[plan.planName] = {
            ...sharedFields,
            options: [{ planId, validityInMonths, costInINR, oldCostInINR }],
          };
        } else {
          grouped[plan.planName].options.push({
            planId,
            validityInMonths,
            costInINR,
            oldCostInINR,
          });
        }
      });

    return grouped;
  };

  const groupedPlans = groupPlansByName(plans);
  const planOrder: ("Basic" | "Pro" | "Ultra")[] = ["Basic", "Pro", "Ultra"];
  const sortedPlans = planOrder
    .map((name) => groupedPlans[name])
    .filter(Boolean);

  const formatPrice = (price: number) => price.toLocaleString("en-IN");
  const currencySymbol = "₹";

  return (
    <section id="pricing" className="py-20 bg-white dark:bg-slate-900">
      <div className="container mx-auto px-4">
        <div className="text-center mb-16">
          <h2 className="text-3xl md:text-4xl font-bold text-slate-900 dark:text-white mb-4">
            Simple Pricing
          </h2>
          <p className="text-xl text-slate-600 dark:text-slate-300">
            Choose the plan that works for you
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 max-w-5xl mx-auto">
          {sortedPlans.map((plan, index) => {
            const selectedOption = plan.options[0]; 

            const Icon =
              plan.planName === "Basic"
                ? Star
                : plan.planName === "Pro"
                ? Zap
                : Crown;
            const color =
              plan.planName === "Basic"
                ? "text-slate-600"
                : plan.planName === "Pro"
                ? "text-blue-600"
                : "text-purple-600";
            const bgColor =
              plan.planName === "Basic"
                ? "bg-slate-100"
                : plan.planName === "Pro"
                ? "bg-blue-100"
                : "bg-purple-100";

            return (
              <motion.div
                key={plan.planName}
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                whileHover={{ scale: 1.05 }} 
              >
                <Card
                  className={`p-6 relative h-full transition-all duration-300 ${
                    plan.planName === "Pro"
                      ? "border-2 border-blue-500 shadow-lg"
                      : "hover:shadow-lg"
                  }`}
                >
                  {plan.planName === "Pro" && (
                    <Badge className="absolute top-4 right-4 bg-blue-500 text-white">
                      Most Popular
                    </Badge>
                  )}

                  <CardContent className="p-0">
                    <div className="text-center mb-6">
                      <div
                        className={`w-14 h-14 ${bgColor} rounded-full flex items-center justify-center mx-auto mb-4 shadow-inner`}
                      >
                        <Icon className={`h-6 w-6 ${color}`} />
                      </div>
                      <h3 className="text-xl font-bold mb-2">
                        {plan.planName}
                      </h3>
                      <div className="text-3xl font-bold mb-2">
                        {currencySymbol}
                        {formatPrice(selectedOption.costInINR)}
                        <span className="text-sm text-slate-500 ml-1">
                          /month
                        </span>
                        {!!selectedOption.oldCostInINR && (
                          <span className="line-through ml-2 text-red-500 text-lg">
                            {currencySymbol}
                            {formatPrice(selectedOption.oldCostInINR)}
                          </span>
                        )}
                      </div>
                    </div>

                    <ul className="space-y-3 mb-6">
                      {[
                        ["Referral Requests", plan.monthlyReferrals],
                        ["Boosts", plan.monthlyBoosts],
                        ["Marketplace Quota", plan.monthlyMarketplaceQuota],
                        ["Resume Insights", plan.resumeInsights],
                      ].map(([label, value], featureIndex) => (
                        <li
                          key={featureIndex}
                          className="flex items-center justify-between"
                        >
                          <span className="text-sm">{label}</span>
                          <span className="text-sm text-slate-600 flex items-center gap-1">
                            {typeof value === "boolean" ? (
                              value ? (
                                <CheckCircle className="h-4 w-4 text-green-500" />
                              ) : (
                                <X className="h-4 w-4 text-red-500" />
                              )
                            ) : Number(value) > 0 ? (
                              value + " per month"
                            ) : (
                              <X className="h-4 w-4 text-red-500" />
                            )}
                          </span>
                        </li>
                      ))}
                    </ul>

                    <Button className="w-full" variant="default">
                      Get Started
                    </Button>
                  </CardContent>
                </Card>
              </motion.div>
            );
          })}
        </div>
      </div>
    </section>
  );
}
