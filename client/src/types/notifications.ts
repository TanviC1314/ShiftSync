export type NotificationType = "SHIFT_PUBLISHED" | "LEAVE_APPROVED" | "LEAVE_REJECTED" | "SWAP_APPROVED" | "SWAP_REJECTED";

export interface AppNotification {
  id: number;
  type: NotificationType;
  message: string;
  read: boolean;
  createdAt: string;
}
