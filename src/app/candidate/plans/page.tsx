"use client";

import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { ArrowRight, CheckCircle, Crown, Star, X, Zap } from "lucide-react";
import { motion } from "framer-motion";
import { useCurrentSubscription, useSubscriptionPlan } from "@/api/subscription/subscription.query";
import { SubscriptionPlan } from "@/types/subscription";
import { Badge } from "@/components/ui/badge";
import { Accordion, AccordionContent, AccordionItem, AccordionTrigger } from "@/components/ui/accordion";
import { useCreatePayment, useVerifyPayment } from "@/api/payment/payment.query";
import { useQueryClient } from "@tanstack/react-query";
import Script from "next/script";
import { toast } from "sonner";
import { useCurrentUser } from "@/api/auth/auth.query";

export default function PlansPage() {
  const [selectedMonths, setSelectedMonths] = useState<number>(1);
  
  const { data: plans = [] } = useSubscriptionPlan();
  const { data: current } = useCurrentSubscription();
  
  const currentPlanId = current?.subscriptionPlan?.planId || "FREE_TIER";
  
  // Group plans by planName
  const groupPlansByName = (plans: SubscriptionPlan[]) => {
    const grouped: Record<
      string,
      Omit<SubscriptionPlan, "planId" | "validityInMonths" | "costInINR" | "costInUSD" | "oldCostInINR" | "oldCostInUSD"> & {
      options: { planId: string; validityInMonths: number; costInINR: number; oldCostInINR?: number }[];
    }
    > = {};
    
    plans.forEach((plan) => {
      const { planId, validityInMonths, costInINR, oldCostInINR, ...sharedFields } = plan;
      if (!grouped[plan.planName]) {
        grouped[plan.planName] = { ...sharedFields, options: [{ planId, validityInMonths, costInINR,  oldCostInINR}] };
      } else {
        grouped[plan.planName].options.push({ planId, validityInMonths, costInINR,  oldCostInINR });
      }
    });
    
    return grouped;
  };
  
  const groupedPlans = groupPlansByName(plans);
  const planOrder: ("Basic" | "Pro" | "Ultra")[] = ["Basic", "Pro", "Ultra"];
  const sortedPlans = planOrder.map((name) => groupedPlans[name]).filter(Boolean);
  
  const formatPrice = (price: number) => price.toLocaleString("en-IN");
  const currencySymbol = "₹";
  
  const faqs = [
    {
      q: "Can I cancel my plan anytime?",
      a: "Since these are one-time purchase plans, there is no recurring subscription to cancel. Once purchased, the plan remains active until it expires.",
    },
    {
      q: "Do you offer refunds?",
      a: "No, we do not provide refunds for one-time plan purchases. Please review the plan details carefully before purchasing.",
    },
    {
      q: "What happens if I upgrade to a new plan?",
      a: "When you upgrade, your old plan will automatically expire and the new plan will become active immediately.",
    },
    {
      q: "Is my payment information secure?",
      a: "Yes, all payments are processed through secure and trusted payment gateways with industry-standard encryption.",
    },
    {
      q: "Do unused benefits carry over to the next month?",
      a: "No, benefits such as referrals, boosts, or marketplace quota reset every month and do not carry over.",
    },
    {
      q: "Can I use multiple plans at the same time?",
      a: "No, only one plan can be active per account. Upgrading replaces your current plan with the new one.",
    },
    {
      q: "What happens when my plan expires?",
      a: "Once your plan reaches its end date, your account will revert to the free tier unless you purchase another plan.",
    },
  ];
  
  const queryClient = useQueryClient();
  const createPayment = useCreatePayment();
  const verifyPayment = useVerifyPayment();
  const { data: user } = useCurrentUser();
  
  const handleUpgrade = async (planId: string, international: boolean = false) => {
    try {
      const order = await createPayment.mutateAsync({ planId, international });
      
      const options = {
        key: order.key,
        amount: order.amount,
        currency: order.currency,
        name: "ReferMart",
        order_id: order.orderId,
        // @ts-expect-error razorpay response
        handler: async function(response) {
          const success = await verifyPayment.mutateAsync({
            razorpay_payment_id: response.razorpay_payment_id,
            razorpay_order_id: response.razorpay_order_id,
            razorpay_signature: response.razorpay_signature,
          });
          
          if (success) {
            await queryClient.invalidateQueries({ queryKey: ["subscription"] });
            await queryClient.invalidateQueries({ queryKey: ["user"] });
            toast.success("Payment Successful");
          } else {
            toast.error("Payment failed");
          }
        },
        prefill: {
          name: user?.name,
          email: user?.emailId,
          contact: user?.phoneNumber,
        },
        theme: { color: "#6366f1" },
      };
      
      // @ts-expect-error window object
      const razorpay = new (window as unknown).Razorpay(options);
      razorpay.open();
    } catch (err) {
      console.error("Upgrade failed:", err);
    }
  };
  
  
  return (
    <>
      <Script src="https://checkout.razorpay.com/v1/checkout.js" />
    <div className="space-y-16">
      {/* Pricing Plans */}
      <div className="space-y-8">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="text-center"
        >
          <h1 className="text-3xl font-bold text-slate-900 dark:text-white mb-4">
            Choose Your Plan
          </h1>
          <p className="text-xl text-slate-600 dark:text-slate-300 mb-8">
            Unlock more opportunities and accelerate your job search
          </p>
          
          {/* Global Months Toggle */}
          <div className="flex items-center justify-center space-x-4 mb-8">
            <span className="text-sm font-medium">Duration:</span>
            {[1, 3].map((month) => (
              <button
                key={month}
                onClick={() => setSelectedMonths(month)}
                className={`px-3 py-1 rounded text-sm ${
                  selectedMonths === month
                    ? "bg-blue-100 text-blue-700 font-medium"
                    : "text-slate-500"
                }`}
              >
                {month} {month === 1 ? "month" : "months"}
              </button>
            ))}
          </div>
        </motion.div>
        
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {sortedPlans.map((plan, index) => {
            const selectedOption =
              plan.options.find((opt) => opt.validityInMonths === selectedMonths) ||
              plan.options[0];
            
            const Icon =
              plan.planName === "Basic" ? Star : plan.planName === "Pro" ? Zap : Crown;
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
            
            const totalPrice = selectedOption.costInINR;
            const oldCost = selectedOption?.oldCostInINR;
            const isCurrentPlan = selectedOption.planId === currentPlanId;
            
            return (
              <motion.div
                key={plan.planName}
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5, delay: 0.2 + index * 0.1 }}
              >
                <Card
                  className={`relative h-full flex flex-col transition-transform duration-300 hover:scale-105 shadow-md hover:shadow-xl ${
                    plan.planName === "Pro" ? "border-2 border-blue-500" : ""
                  }`}
                >
                  {/* Current Plan Badge */}
                  {isCurrentPlan && (
                    <Badge
                      className="absolute top-3 right-3 bg-green-100 text-green-700 border border-green-400"
                      variant="secondary"
                    >
                      Current Plan
                    </Badge>
                  )}
                  
                  <CardHeader className="text-center">
                    <div
                      className={`w-14 h-14 ${bgColor} rounded-full flex items-center justify-center mx-auto mb-4 shadow-inner`}
                    >
                      <Icon className={`h-6 w-6 ${color}`} />
                    </div>
                    <CardTitle className="text-2xl font-semibold">{plan.planName}</CardTitle>
                    <div className="text-3xl font-bold mt-4 flex items-center justify-center space-x-2">
                      <span>
                        {currencySymbol}
                        {formatPrice(totalPrice)}
                      </span>
                      {!!oldCost && (
                        <span className="line-through font-normal text-red-500 text-lg">
                          {currencySymbol}
                          {formatPrice(oldCost)}
                        </span>
                      )}
                    </div>
                    <div className="mx-auto flex gap-2">
                      {plan.planName === "Pro" && (
                        <span
                          className="inline-block mt-1 w-fit bg-blue-100 text-blue-700 text-xs px-2 py-0.5 rounded-full font-medium">
                          Most Popular
                        </span>
                      )}
                      {plan.planName !== "Basic" ? (
                        <Badge variant="secondary" className="w-fit">
                          {selectedOption.validityInMonths}{" "}
                          {selectedOption.validityInMonths === 1 ? "month" : "months"}
                        </Badge>
                      ) : (
                        <Badge variant="secondary" className="w-fit">
                          lifetime
                        </Badge>
                      )}
                    </div>
                  </CardHeader>
                  
                  <CardContent className="flex-1 mt-auto flex flex-col">
                    <div className="space-y-4 flex-1">
                      {[
                        ["Referral Requests", plan.monthlyReferrals],
                        ["Boosts", plan.monthlyBoosts],
                        ["Companies Registrations", plan.monthlyMarketplaceQuota],
                        ["Resume Insights", plan.resumeInsights],
                      ].map(([label, value]) => (
                        <div
                          key={label as string}
                          className="flex items-center justify-between p-3 bg-white dark:bg-slate-800 rounded-lg shadow-sm"
                        >
                          <span className="font-medium text-sm">{label}</span>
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
                        </div>
                      ))}
                    </div>
                    
                    <div className="pt-6 mt-auto">
                      <Button
                        className="w-full bg-gradient-to-r from-blue-500 to-purple-500 hover:from-purple-500 hover:to-blue-500 text-white font-semibold transition-all"
                        disabled={selectedOption.planId === "FREE_TIER" || isCurrentPlan || createPayment.isPending || verifyPayment.isPending}
                        onClick={() => handleUpgrade(selectedOption.planId)}
                      >
                        {isCurrentPlan ? "Your Current Plan" : "Upgrade"}
                        {!isCurrentPlan && <ArrowRight className="h-4 w-4 ml-2" />}
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              </motion.div>
            );
          })}
        </div>
      </div>
      
      {/* FAQ Section */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5, delay: 0.6 }}
      >
        <Card className="shadow-lg border border-slate-200 dark:border-slate-800">
          <CardHeader className="text-center">
            <CardTitle className="text-2xl font-bold">Frequently Asked Questions</CardTitle>
            <p className="text-sm text-slate-600 dark:text-slate-400 mt-2">
              Find quick answers to the most common questions about our subscription plans
            </p>
          </CardHeader>
          <CardContent>
            <Accordion type="single" collapsible className="w-full">
              {faqs.map((faq, i) => (
                <AccordionItem
                  key={i}
                  value={`faq-${i}`}
                  className="border-b last:border-none"
                >
                  <AccordionTrigger
                    className="text-left font-medium text-slate-900 dark:text-slate-100 hover:text-blue-600 transition-colors">
                    {faq.q}
                  </AccordionTrigger>
                  <AccordionContent className="text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
                    {faq.a}
                  </AccordionContent>
                </AccordionItem>
              ))}
            </Accordion>
          </CardContent>
        </Card>
      </motion.div>
    </div>
    </>
  );
}
