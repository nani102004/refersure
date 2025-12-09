export interface NotificationAction {
  label: string;
  value: string;
  actionType: string;
  actionPayload: string;
}

export enum NotificationType {
  INFO = "INFO",
  SUCCESS = "SUCCESS",
  WARNING = "WARNING",
  ERROR = "ERROR",
  ACTION_REQUIRED = "ACTION_REQUIRED",
}

export interface NotificationDTO {
  notificationId: string;
  type: NotificationType;
  title: string;
  message: string;
  redirectUrl: string;
  isRead: boolean;
  actions: NotificationAction[];
  createdAt: string;
}
