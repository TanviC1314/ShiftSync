import { apiClient } from "./client";
import type { AuthResponse, LoginPayload, RegisterBusinessPayload } from "@/types/auth";

export const authApi = {
  register: (payload: RegisterBusinessPayload) =>
    apiClient.post<AuthResponse>("/auth/register", payload).then((res) => res.data),
  login: (payload: LoginPayload) =>
    apiClient.post<AuthResponse>("/auth/login", payload).then((res) => res.data)
};
