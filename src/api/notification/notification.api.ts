import axios from "@/lib/axios";
import { NotificationDTO } from "@/types/notification";

export const fetchNotifications = async (): Promise<NotificationDTO[]> => {
  const response = await axios.get("/notification");
  return response.data;
};

export const markNotificationsAsRead = async (notificationIds: string[]) => {
  await axios.patch("/notification", notificationIds);
};
