import { apiClient } from "./client";
import type { LeaveRequest, LeaveRequestPayload } from "@/types/requests";

export const leaveApi = {
  mine: () => apiClient.get<LeaveRequest[]>("/leave-requests/me").then((res) => res.data),
  all: () => apiClient.get<LeaveRequest[]>("/leave-requests").then((res) => res.data),
  create: (payload: LeaveRequestPayload) =>
    apiClient.post<LeaveRequest>("/leave-requests/me", payload).then((res) => res.data),
  approve: (id: number) => apiClient.put<LeaveRequest>(`/leave-requests/${id}/approve`).then((res) => res.data),
  reject: (id: number) => apiClient.put<LeaveRequest>(`/leave-requests/${id}/reject`).then((res) => res.data)
};
