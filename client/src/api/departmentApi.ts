import { apiClient } from "./client";
import type { Department, DepartmentPayload } from "@/types/workforce";

export const departmentApi = {
  list: () => apiClient.get<Department[]>("/departments").then((res) => res.data),
  create: (payload: DepartmentPayload) =>
    apiClient.post<Department>("/departments", payload).then((res) => res.data),
  update: (id: number, payload: DepartmentPayload) =>
    apiClient.put<Department>(`/departments/${id}`, payload).then((res) => res.data),
  remove: (id: number) => apiClient.delete(`/departments/${id}`)
};
