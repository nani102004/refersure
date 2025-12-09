import { useQuery } from "@tanstack/react-query";
import { getCurrentSubscription, getSubscriptionPlans } from "./subscription.api";
import type { SubscriptionPlan, UserSubscriptionDTO } from "@/types/subscription";

export const useCurrentSubscription = () => {
  return useQuery<UserSubscriptionDTO>({
    queryKey: ["subscription"],
    queryFn: () => getCurrentSubscription(),
  })
}

export const useSubscriptionPlan = () => {
  return useQuery<SubscriptionPlan[]>({
    queryKey: ["subscriptionPlans"],
    queryFn: () => getSubscriptionPlans(),
  })
}