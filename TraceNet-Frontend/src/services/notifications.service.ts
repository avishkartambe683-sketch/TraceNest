import { api } from "./api";

export interface AppNotification {
  id: string;
  type: string;
  title: string;
  body: string;
  reportId?: string;
  read: boolean;
  createdAt: string;
}

export interface NotificationsResponse {
  items: AppNotification[];
  unreadCount: number;
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export async function getNotifications(
  unreadOnly = false,
  page = 0,
  size = 30,
): Promise<NotificationsResponse> {
  const res = await api.get(`/notifications?unreadOnly=${unreadOnly}&page=${page}&size=${size}`);
  return res.data;
}

export async function markAsRead(id: string): Promise<void> {
  await api.post(`/notifications/${id}/read`);
}

export async function markAllAsRead(): Promise<void> {
  await api.post(`/notifications/read-all`);
}
