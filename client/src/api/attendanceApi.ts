import { apiClient } from "./client";
import type { AttendanceRecord } from "@/types/requests";

export const attendanceApi = {
  mine: () => apiClient.get<AttendanceRecord[]>("/attendance/me").then((res) => res.data),
  all: () => apiClient.get<AttendanceRecord[]>("/attendance").then((res) => res.data),
  clockIn: (shiftId?: number) =>
    apiClient.post<AttendanceRecord>("/attendance/clock-in", shiftId ? { shiftId } : {}).then((res) => res.data),
  clockOut: () => apiClient.post<AttendanceRecord>("/attendance/clock-out").then((res) => res.data)
};
