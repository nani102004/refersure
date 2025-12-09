export type PlanName = "Basic" | "Pro" | "Ultra";
export type SubscriptionStatus = "ACTIVE" | "EXPIRED";

export interface SubscriptionPlan {
  planId: string;
  planName: PlanName;
  validityInMonths: number;
  costInINR: number;
  costInUSD: number;
  oldCostInINR?: number;
  oldCostInUSD?: number;
  monthlyReferrals: number;
  monthlyBoosts: number;
  monthlyMarketplaceQuota: number;
  resumeInsights: boolean;
  isActive: boolean;
}

export interface UserSubscription {
  subscriptionId: string;
  userId: string;
  planId: string;
  startDate: string;
  endDate: string;
  status: SubscriptionStatus;
  remainingMonths: number;
  referrals: number;
  boosts: number;
  marketplaceQuota: number;
}

export interface UserSubscriptionDTO {
  userSubscription: UserSubscription;
  subscriptionPlan: SubscriptionPlan;
}