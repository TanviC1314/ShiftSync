export interface WorkforceOverview {
  activeEmployees: number;
  locations: number;
  departments: number;
  upcomingPublishedShifts: number;
  pendingLeaveRequests: number;
  pendingSwapRequests: number;
}

export interface AttendanceSummary {
  windowDays: number;
  totalSessions: number;
  completedSessions: number;
  lateSessions: number;
  totalHoursWorked: number;
}

export interface LocationCost {
  locationName: string;
  hours: number;
  cost: number;
}

export interface LabourCost {
  windowDays: number;
  totalCost: number;
  byLocation: LocationCost[];
}
