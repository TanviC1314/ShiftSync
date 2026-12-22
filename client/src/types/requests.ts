export type AttendanceStatus = "ACTIVE" | "COMPLETED";

export interface AttendanceRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  shiftId: number | null;
  scheduledStartsAt: string | null;
  clockInAt: string;
  clockOutAt: string | null;
  status: AttendanceStatus;
  late: boolean;
}

export type DecisionStatus = "PENDING" | "APPROVED" | "REJECTED";

export interface LeaveRequest {
  id: number;
  employeeId: number;
  employeeName: string;
  startsOn: string;
  endsOn: string;
  reason: string | null;
  status: DecisionStatus;
}

export interface LeaveRequestPayload {
  startsOn: string;
  endsOn: string;
  reason?: string;
}

export interface ShiftSwapRequest {
  id: number;
  shiftId: number;
  requestingEmployeeId: number;
  requestingEmployeeName: string;
  targetEmployeeId: number | null;
  targetEmployeeName: string | null;
  status: DecisionStatus;
}

export interface ShiftSwapPayload {
  shiftId: number;
  targetEmployeeId?: number | null;
}
