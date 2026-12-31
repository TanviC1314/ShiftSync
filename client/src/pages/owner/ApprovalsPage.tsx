import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Badge } from "@/components/ui/Badge";
import { Alert } from "@/components/ui/Alert";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { leaveApi } from "@/api/leaveApi";
import { swapApi } from "@/api/swapApi";
import { attendanceApi } from "@/api/attendanceApi";
import { shiftApi } from "@/api/shiftApi";
import { extractErrorMessage } from "@/api/client";
import type { AttendanceRecord, DecisionStatus, LeaveRequest, ShiftSwapRequest } from "@/types/requests";
import type { MissedShift } from "@/types/schedule";

const STATUS_TONE: Record<DecisionStatus, "warning" | "success" | "danger"> = {
  PENDING: "warning",
  APPROVED: "success",
  REJECTED: "danger"
};

export function ApprovalsPage() {
  const [leaveRequests, setLeaveRequests] = useState<LeaveRequest[] | null>(null);
  const [swapRequests, setSwapRequests] = useState<ShiftSwapRequest[] | null>(null);
  const [attendance, setAttendance] = useState<AttendanceRecord[] | null>(null);
  const [missedShifts, setMissedShifts] = useState<MissedShift[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  function refresh() {
    leaveApi.all().then(setLeaveRequests).catch(() => setError("Couldn't load leave requests."));
    swapApi.all().then(setSwapRequests).catch(() => setError("Couldn't load swap requests."));
    attendanceApi.all().then(setAttendance).catch(() => setError("Couldn't load attendance."));
    shiftApi.missed().then(setMissedShifts).catch(() => setError("Couldn't load missed shifts."));
  }

  useEffect(refresh, []);

  async function decideLeave(id: number, approve: boolean) {
    setError(null);
    setBusyId(`leave-${id}`);
    try {
      await (approve ? leaveApi.approve(id) : leaveApi.reject(id));
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  async function decideSwap(id: number, approve: boolean) {
    setError(null);
    setBusyId(`swap-${id}`);
    try {
      await (approve ? swapApi.approve(id) : swapApi.reject(id));
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <h1 className="text-xl font-bold text-slate-900">Approvals</h1>

      {error && <Alert tone="error">{error}</Alert>}

      <Card title="Leave requests">
        {!leaveRequests ? (
          <Spinner />
        ) : leaveRequests.length === 0 ? (
          <EmptyState title="No leave requests" />
        ) : (
          <ul className="flex flex-col gap-2">
            {leaveRequests.map((request) => (
              <li key={request.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <div>
                  <p className="font-medium text-slate-800">{request.employeeName}</p>
                  <p className="text-slate-500">
                    {request.startsOn} → {request.endsOn}
                    {request.reason && ` · ${request.reason}`}
                  </p>
                </div>
                {request.status === "PENDING" ? (
                  <div className="flex gap-2">
                    <Button
                      variant="secondary"
                      isLoading={busyId === `leave-${request.id}`}
                      onClick={() => decideLeave(request.id, true)}
                    >
                      Approve
                    </Button>
                    <Button
                      variant="danger"
                      isLoading={busyId === `leave-${request.id}`}
                      onClick={() => decideLeave(request.id, false)}
                    >
                      Reject
                    </Button>
                  </div>
                ) : (
                  <Badge tone={STATUS_TONE[request.status]}>{request.status}</Badge>
                )}
              </li>
            ))}
          </ul>
        )}
      </Card>

      <Card title="Shift swap requests">
        {!swapRequests ? (
          <Spinner />
        ) : swapRequests.length === 0 ? (
          <EmptyState title="No swap requests" />
        ) : (
          <ul className="flex flex-col gap-2">
            {swapRequests.map((request) => (
              <li key={request.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <div>
                  <p className="font-medium text-slate-800">
                    {request.requestingEmployeeName} · Shift #{request.shiftId}
                  </p>
                  {request.targetEmployeeName && (
                    <p className="text-slate-500">Offered to {request.targetEmployeeName}</p>
                  )}
                </div>
                {request.status === "PENDING" ? (
                  <div className="flex gap-2">
                    <Button
                      variant="secondary"
                      isLoading={busyId === `swap-${request.id}`}
                      onClick={() => decideSwap(request.id, true)}
                    >
                      Approve
                    </Button>
                    <Button
                      variant="danger"
                      isLoading={busyId === `swap-${request.id}`}
                      onClick={() => decideSwap(request.id, false)}
                    >
                      Reject
                    </Button>
                  </div>
                ) : (
                  <Badge tone={STATUS_TONE[request.status]}>{request.status}</Badge>
                )}
              </li>
            ))}
          </ul>
        )}
      </Card>

      <Card title="Missed shifts">
        {!missedShifts ? (
          <Spinner />
        ) : missedShifts.length === 0 ? (
          <EmptyState title="No missed shifts" />
        ) : (
          <ul className="flex flex-col gap-2">
            {missedShifts.map((shift) => (
              <li key={shift.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <span>
                  {shift.employeeName} · {shift.locationName} · {new Date(shift.startsAt).toLocaleString()}
                </span>
                <Badge tone="danger">Missed</Badge>
              </li>
            ))}
          </ul>
        )}
      </Card>

      <Card title="Recent attendance">
        {!attendance ? (
          <Spinner />
        ) : attendance.length === 0 ? (
          <EmptyState title="No attendance recorded yet" />
        ) : (
          <ul className="flex flex-col gap-2">
            {attendance.slice(0, 20).map((record) => (
              <li key={record.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <span>
                  {record.employeeName} · {new Date(record.clockInAt).toLocaleString()}
                  {record.clockOutAt && ` – ${new Date(record.clockOutAt).toLocaleTimeString()}`}
                </span>
                {record.late && <Badge tone="warning">Late</Badge>}
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  );
}
