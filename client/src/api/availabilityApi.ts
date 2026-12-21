import { apiClient } from "./client";
import type { AvailabilityDay } from "@/types/schedule";

export const availabilityApi = {
  mine: () => apiClient.get<AvailabilityDay[]>("/availability/me").then((res) => res.data),
  updateMine: (days: AvailabilityDay[]) =>
    apiClient.put<AvailabilityDay[]>("/availability/me", days).then((res) => res.data),
  forEmployee: (employeeId: number) =>
    apiClient.get<AvailabilityDay[]>(`/availability/employees/${employeeId}`).then((res) => res.data)
};
