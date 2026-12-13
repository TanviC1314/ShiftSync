import { apiClient } from "./client";
import type { Employee, EmployeeCreatePayload } from "@/types/workforce";

export const employeeApi = {
  list: () => apiClient.get<Employee[]>("/employees").then((res) => res.data),
  getOne: (id: number) => apiClient.get<Employee>(`/employees/${id}`).then((res) => res.data),
  me: () => apiClient.get<Employee>("/employees/me").then((res) => res.data),
  create: (payload: EmployeeCreatePayload) =>
    apiClient.post<Employee>("/employees", payload).then((res) => res.data)
};
