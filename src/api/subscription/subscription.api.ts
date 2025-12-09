import axios from "@/lib/axios";
import { SubscriptionPlan, UserSubscriptionDTO } from "@/types/subscription";

export const getCurrentSubscription = async (): Promise<UserSubscriptionDTO> => {
  const response = await axios.get(`/subscription/user`);
  return response.data;
};

export const getSubscriptionPlans = async (): Promise<SubscriptionPlan[]> => {
  const response = await axios.get(`/public/subscription`);
  return response.data
}