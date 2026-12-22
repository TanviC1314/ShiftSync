import { apiClient } from "./client";
import type { ShiftSwapPayload, ShiftSwapRequest } from "@/types/requests";

export const swapApi = {
  mine: () => apiClient.get<ShiftSwapRequest[]>("/shift-swaps/me").then((res) => res.data),
  all: () => apiClient.get<ShiftSwapRequest[]>("/shift-swaps").then((res) => res.data),
  create: (payload: ShiftSwapPayload) =>
    apiClient.post<ShiftSwapRequest>("/shift-swaps/me", payload).then((res) => res.data),
  approve: (id: number) => apiClient.put<ShiftSwapRequest>(`/shift-swaps/${id}/approve`).then((res) => res.data),
  reject: (id: number) => apiClient.put<ShiftSwapRequest>(`/shift-swaps/${id}/reject`).then((res) => res.data)
};
