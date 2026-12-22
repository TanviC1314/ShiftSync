import { useEffect, useState } from "react";
import { Card } from "./ui/Card";
import { Button } from "./ui/Button";
import { Alert } from "./ui/Alert";
import { attendanceApi } from "@/api/attendanceApi";
import { extractErrorMessage } from "@/api/client";
import type { AttendanceRecord } from "@/types/requests";

export function ClockWidget() {
  const [records, setRecords] = useState<AttendanceRecord[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isBusy, setIsBusy] = useState(false);

  function refresh() {
    attendanceApi
      .mine()
      .then(setRecords)
      .catch(() => setError("Couldn't load your attendance."));
  }

  useEffect(refresh, []);

  const active = records?.find((r) => r.status === "ACTIVE");

  async function handleClockIn() {
    setError(null);
    setIsBusy(true);
    try {
      await attendanceApi.clockIn();
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsBusy(false);
    }
  }

  async function handleClockOut() {
    setError(null);
    setIsBusy(true);
    try {
      await attendanceApi.clockOut();
      refresh();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsBusy(false);
    }
  }

  return (
    <Card title="Attendance">
      {error && (
        <div className="mb-3">
          <Alert tone="error">{error}</Alert>
        </div>
      )}
      {active ? (
        <div className="flex items-center justify-between">
          <p className="text-sm text-slate-600">
            Clocked in since {new Date(active.clockInAt).toLocaleTimeString()}
          </p>
          <Button variant="secondary" onClick={handleClockOut} isLoading={isBusy}>
            Clock out
          </Button>
        </div>
      ) : (
        <div className="flex items-center justify-between">
          <p className="text-sm text-slate-600">You're not clocked in.</p>
          <Button onClick={handleClockIn} isLoading={isBusy}>
            Clock in
          </Button>
        </div>
      )}
    </Card>
  );
}
