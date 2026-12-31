import { apiClient } from "./client";
import type { MissedShift, Shift, ShiftPayload } from "@/types/schedule";

export const shiftApi = {
  list: () => apiClient.get<Shift[]>("/shifts").then((res) => res.data),
  mine: () => apiClient.get<Shift[]>("/shifts/me").then((res) => res.data),
  missed: () => apiClient.get<MissedShift[]>("/shifts/missed").then((res) => res.data),
  create: (payload: ShiftPayload) => apiClient.post<Shift>("/shifts", payload).then((res) => res.data),
  update: (id: number, payload: ShiftPayload) =>
    apiClient.put<Shift>(`/shifts/${id}`, payload).then((res) => res.data),
  publish: (id: number) => apiClient.put<Shift>(`/shifts/${id}/publish`).then((res) => res.data),
  remove: (id: number) => apiClient.delete(`/shifts/${id}`)
};
