import { useEffect, useState, type FormEvent } from "react";
import { Card } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Badge } from "@/components/ui/Badge";
import { Alert } from "@/components/ui/Alert";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Select } from "@/components/ui/Select";
import { leaveApi } from "@/api/leaveApi";
import { swapApi } from "@/api/swapApi";
import { shiftApi } from "@/api/shiftApi";
import { extractErrorMessage } from "@/api/client";
import type { DecisionStatus, LeaveRequest, ShiftSwapRequest } from "@/types/requests";
import type { Shift } from "@/types/schedule";

const STATUS_TONE: Record<DecisionStatus, "warning" | "success" | "danger"> = {
  PENDING: "warning",
  APPROVED: "success",
  REJECTED: "danger"
};

export function StaffRequestsPage() {
  const [leaveRequests, setLeaveRequests] = useState<LeaveRequest[] | null>(null);
  const [swapRequests, setSwapRequests] = useState<ShiftSwapRequest[] | null>(null);
  const [myShifts, setMyShifts] = useState<Shift[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [startsOn, setStartsOn] = useState("");
  const [endsOn, setEndsOn] = useState("");
  const [reason, setReason] = useState("");
  const [isSubmittingLeave, setIsSubmittingLeave] = useState(false);

  const [swapShiftId, setSwapShiftId] = useState("");
  const [targetEmployeeId, setTargetEmployeeId] = useState("");
  const [isSubmittingSwap, setIsSubmittingSwap] = useState(false);

  function refresh() {
    leaveApi.mine().then(setLeaveRequests).catch(() => setError("Couldn't load your leave requests."));
    swapApi.mine().then(setSwapRequests).catch(() => setError("Couldn't load your swap requests."));
    shiftApi.mine().then(setMyShifts).catch(() => undefined);
  }

  useEffect(refresh, []);

  async function handleLeaveSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsSubmittingLeave(true);
    try {
      await leaveApi.create({ startsOn, endsOn, reason: reason || undefined });
      setStartsOn("");
      setEndsOn("");
      setReason("");
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsSubmittingLeave(false);
    }
  }

  async function handleSwapSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsSubmittingSwap(true);
    try {
      await swapApi.create({
        shiftId: Number(swapShiftId),
        targetEmployeeId: targetEmployeeId ? Number(targetEmployeeId) : undefined
      });
      setSwapShiftId("");
      setTargetEmployeeId("");
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsSubmittingSwap(false);
    }
  }

  return (
    <div className="flex flex-col gap-5">
      <h1 className="text-xl font-bold text-slate-900">Requests</h1>

      {error && <Alert tone="error">{error}</Alert>}

      <Card title="Request leave">
        <form onSubmit={handleLeaveSubmit} className="flex flex-col gap-3">
          <div className="grid grid-cols-2 gap-3">
            <Input
              type="date"
              label="Starts on"
              value={startsOn}
              onChange={(e) => setStartsOn(e.target.value)}
              required
            />
            <Input type="date" label="Ends on" value={endsOn} onChange={(e) => setEndsOn(e.target.value)} required />
          </div>
          <Input
            label="Reason (optional)"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            placeholder="e.g. family trip"
          />
          <Button type="submit" isLoading={isSubmittingLeave} className="self-start">
            Submit leave request
          </Button>
        </form>
      </Card>

      <Card title="Your leave requests">
        {!leaveRequests ? (
          <Spinner />
        ) : leaveRequests.length === 0 ? (
          <EmptyState title="No leave requests yet" />
        ) : (
          <ul className="flex flex-col gap-2">
            {leaveRequests.map((request) => (
              <li key={request.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <span>
                  {request.startsOn} → {request.endsOn}
                  {request.reason && <span className="text-slate-400"> · {request.reason}</span>}
                </span>
                <Badge tone={STATUS_TONE[request.status]}>{request.status}</Badge>
              </li>
            ))}
          </ul>
        )}
      </Card>

      <Card title="Request a shift swap">
        {myShifts.length === 0 ? (
          <p className="text-sm text-slate-500">You have no assigned shifts to swap.</p>
        ) : (
          <form onSubmit={handleSwapSubmit} className="flex flex-col gap-3">
            <Select
              label="Shift to give up"
              value={swapShiftId}
              onChange={(e) => setSwapShiftId(e.target.value)}
              required
            >
              <option value="">Select a shift</option>
              {myShifts.map((shift) => (
                <option key={shift.id} value={shift.id}>
                  {new Date(shift.startsAt).toLocaleString()} – {new Date(shift.endsAt).toLocaleTimeString()}
                </option>
              ))}
            </Select>
            <Input
              label="Colleague's employee ID (optional)"
              helpText="Leave blank to offer the shift to anyone a manager picks"
              value={targetEmployeeId}
              onChange={(e) => setTargetEmployeeId(e.target.value)}
            />
            <Button type="submit" isLoading={isSubmittingSwap} className="self-start">
              Submit swap request
            </Button>
          </form>
        )}
      </Card>

      <Card title="Your swap requests">
        {!swapRequests ? (
          <Spinner />
        ) : swapRequests.length === 0 ? (
          <EmptyState title="No swap requests yet" />
        ) : (
          <ul className="flex flex-col gap-2">
            {swapRequests.map((request) => (
              <li key={request.id} className="flex items-center justify-between rounded-lg border border-slate-200 p-3 text-sm">
                <span>
                  Shift #{request.shiftId}
                  {request.targetEmployeeName && <span className="text-slate-400"> → {request.targetEmployeeName}</span>}
                </span>
                <Badge tone={STATUS_TONE[request.status]}>{request.status}</Badge>
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  );
}
