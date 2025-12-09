import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { submitFeedback, FeedbackFormValues } from "@/api/feedback/feedback.api";
import { toast } from "sonner";

export const useSubmitFeedback = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (data: FeedbackFormValues) => submitFeedback(data),
    onSuccess: () => {
      queryClient.invalidateQueries ({ queryKey: ["feedbacks"] });
      toast.success("Feedback submitted!");
    },
    onError: () => {
      toast.error("Failed to submit feedback. Please try again.");
    },
  });
};