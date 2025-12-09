import axios from "@/lib/axios";
import { UserRole } from "@/types/user";
export interface FeedbackFormValues {
  feedback: string;
  userCurrentRole : string
}

export const submitFeedback = async (data: FeedbackFormValues): Promise<void> => {
  await axios.post("/feedback", data);
};