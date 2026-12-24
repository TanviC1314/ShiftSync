import { apiClient } from "./client";
import type { AttendanceSummary, LabourCost, WorkforceOverview } from "@/types/analytics";

export const analyticsApi = {
  overview: () => apiClient.get<WorkforceOverview>("/analytics/overview").then((res) => res.data),
  attendanceSummary: (windowDays = 30) =>
    apiClient.get<AttendanceSummary>("/analytics/attendance", { params: { windowDays } }).then((res) => res.data),
  labourCost: (windowDays = 30) =>
    apiClient.get<LabourCost>("/analytics/labour-cost", { params: { windowDays } }).then((res) => res.data)
};
