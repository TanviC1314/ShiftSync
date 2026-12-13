export type RoleName = "OWNER" | "MANAGER" | "STAFF";

export interface AuthResponse {
  accessToken: string;
  expiresInSeconds: number;
  userId: number;
  businessId: number;
  businessName: string;
  email: string;
  fullName: string;
  role: RoleName;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterBusinessPayload {
  businessName: string;
  ownerFullName: string;
  email: string;
  password: string;
  timezone?: string;
}
