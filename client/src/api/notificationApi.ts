import { apiClient } from "./client";
import type { AppNotification } from "@/types/notifications";

export const notificationApi = {
  mine: () => apiClient.get<AppNotification[]>("/notifications/me").then((res) => res.data),
  unreadCount: () =>
    apiClient.get<{ count: number }>("/notifications/me/unread-count").then((res) => res.data.count),
  markRead: (id: number) => apiClient.put<AppNotification>(`/notifications/${id}/read`).then((res) => res.data)
};
