import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import {
  fetchNotifications,
  markNotificationsAsRead,
} from "@/api/notification/notification.api";
import { toast } from "sonner";
import { getErrorMessage } from "@/utils/get-error-message";

export const useNotifications = () => {
  return useQuery({
    queryKey: ["notifications"],
    queryFn: fetchNotifications,
    staleTime: 60 * 1000,
  });
};

export const useMarkNotificationsAsRead = () => {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: markNotificationsAsRead,
    onSuccess: async () => {
      toast.success("Notifications marked as read.");
      await queryClient.invalidateQueries({ queryKey: ["notifications"] });
    },
    onError: (error) => {
      toast.error(getErrorMessage(error, "Failed to mark notifications as read."));
    },
  });
};
