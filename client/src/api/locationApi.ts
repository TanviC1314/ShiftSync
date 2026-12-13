import { apiClient } from "./client";
import type { Location, LocationPayload } from "@/types/workforce";

export const locationApi = {
  list: () => apiClient.get<Location[]>("/locations").then((res) => res.data),
  create: (payload: LocationPayload) =>
    apiClient.post<Location>("/locations", payload).then((res) => res.data),
  update: (id: number, payload: LocationPayload) =>
    apiClient.put<Location>(`/locations/${id}`, payload).then((res) => res.data),
  remove: (id: number) => apiClient.delete(`/locations/${id}`)
};
