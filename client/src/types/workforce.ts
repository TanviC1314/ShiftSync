import type { RoleName } from "./auth";

export interface Location {
  id: number;
  name: string;
  address: string | null;
  timezone: string;
}

export interface LocationPayload {
  name: string;
  address?: string;
  timezone?: string;
}

export interface Department {
  id: number;
  name: string;
  locationId: number | null;
  locationName: string | null;
}

export interface DepartmentPayload {
  name: string;
  locationId?: number | null;
}

export type ContractType = "FULL_TIME" | "PART_TIME" | "CASUAL";
export type EmploymentStatus = "ACTIVE" | "INACTIVE";

export interface Employee {
  id: number;
  fullName: string;
  email: string;
  phone: string | null;
  role: RoleName;
  employmentStatus: EmploymentStatus;
  hireDate: string;
  locationId: number | null;
  locationName: string | null;
  departmentId: number | null;
  departmentName: string | null;
  hourlyRate: number | null;
  contractType: ContractType | null;
  weeklyContractedHours: number | null;
  maxWeeklyHours: number | null;
  minRestHours: number | null;
}

export interface EmployeeCreatePayload {
  fullName: string;
  email: string;
  phone?: string;
  temporaryPassword: string;
  role: RoleName;
  locationId?: number | null;
  departmentId?: number | null;
  contractType: ContractType;
  weeklyContractedHours: number;
  maxWeeklyHours?: number;
  minRestHours?: number;
  hourlyRate?: number;
}

export interface Business {
  id: number;
  name: string;
  slug: string;
  timezone: string;
}
