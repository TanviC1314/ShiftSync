export type ShiftStatus = "DRAFT" | "PUBLISHED";

export interface Shift {
  id: number;
  locationId: number;
  locationName: string;
  departmentId: number | null;
  departmentName: string | null;
  employeeId: number | null;
  employeeName: string | null;
  startsAt: string;
  endsAt: string;
  status: ShiftStatus;
  notes: string | null;
}

export interface ShiftPayload {
  locationId: number;
  departmentId?: number | null;
  employeeId?: number | null;
  startsAt: string;
  endsAt: string;
  notes?: string;
}

export interface AvailabilityDay {
  dayOfWeek: number;
  startTime: string | null;
  endTime: string | null;
  unavailable: boolean;
}

export const DAY_LABELS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];

export interface MissedShift {
  id: number;
  employeeId: number;
  employeeName: string;
  locationName: string;
  startsAt: string;
  endsAt: string;
}
