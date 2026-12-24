import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Spinner } from "@/components/ui/Spinner";
import { Alert } from "@/components/ui/Alert";
import { EmptyState } from "@/components/ui/EmptyState";
import { analyticsApi } from "@/api/analyticsApi";
import { downloadCsv } from "@/lib/csv";
import type { AttendanceSummary, LabourCost, WorkforceOverview } from "@/types/analytics";

const WINDOW_DAYS = 30;

export function InsightsPage() {
  const [overview, setOverview] = useState<WorkforceOverview | null>(null);
  const [attendance, setAttendance] = useState<AttendanceSummary | null>(null);
  const [labourCost, setLabourCost] = useState<LabourCost | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      analyticsApi.overview(),
      analyticsApi.attendanceSummary(WINDOW_DAYS),
      analyticsApi.labourCost(WINDOW_DAYS)
    ])
      .then(([overviewData, attendanceData, labourCostData]) => {
        setOverview(overviewData);
        setAttendance(attendanceData);
        setLabourCost(labourCostData);
      })
      .catch(() => setError("Couldn't load analytics. Please refresh."));
  }, []);

  const isLoading = !overview && !attendance && !labourCost && !error;

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h1 className="text-xl font-bold text-slate-900">Insights</h1>
        <p className="text-sm text-slate-500">Workforce, attendance and labour cost over the last {WINDOW_DAYS} days.</p>
      </div>

      {error && <Alert tone="error">{error}</Alert>}

      {isLoading ? (
        <Spinner />
      ) : (
        <>
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            <StatCard label="Active employees" value={overview?.activeEmployees} />
            <StatCard label="Locations" value={overview?.locations} />
            <StatCard label="Departments" value={overview?.departments} />
            <StatCard label="Upcoming shifts" value={overview?.upcomingPublishedShifts} />
            <StatCard label="Pending leave" value={overview?.pendingLeaveRequests} />
            <StatCard label="Pending swaps" value={overview?.pendingSwapRequests} />
          </div>

          <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
            <Card title="Attendance">
              <dl className="grid grid-cols-2 gap-3 text-sm">
                <Stat label="Clock-ins" value={attendance?.totalSessions} />
                <Stat label="Completed" value={attendance?.completedSessions} />
                <Stat label="Late arrivals" value={attendance?.lateSessions} />
                <Stat label="Hours worked" value={attendance?.totalHoursWorked} suffix="h" />
              </dl>
            </Card>

            <Card title="Labour cost">
              <div className="mb-3 flex items-center justify-between">
                <p className="text-2xl font-bold text-slate-900">${labourCost?.totalCost.toFixed(2) ?? "0.00"}</p>
                {labourCost && labourCost.byLocation.length > 0 && (
                  <Button variant="secondary" onClick={() => exportLabourCostCsv(labourCost)}>
                    Export CSV
                  </Button>
                )}
              </div>
              {!labourCost || labourCost.byLocation.length === 0 ? (
                <EmptyState title="No completed shifts yet" />
              ) : (
                <ul className="flex flex-col gap-2">
                  {labourCost.byLocation.map((row) => (
                    <li key={row.locationName} className="flex items-center justify-between text-sm">
                      <span className="text-slate-700">{row.locationName}</span>
                      <span className="text-slate-500">
                        {row.hours.toFixed(1)}h · ${row.cost.toFixed(2)}
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </Card>
          </div>
        </>
      )}
    </div>
  );
}

function exportLabourCostCsv(labourCost: LabourCost) {
  downloadCsv(
    `labour-cost-last-${labourCost.windowDays}-days.csv`,
    ["Location", "Hours", "Cost"],
    labourCost.byLocation.map((row) => [row.locationName, row.hours.toFixed(1), row.cost.toFixed(2)])
  );
}

function StatCard({ label, value }: { label: string; value: number | undefined }) {
  return (
    <Card>
      <p className="text-2xl font-bold text-slate-900">{value ?? "—"}</p>
      <p className="text-xs text-slate-500">{label}</p>
    </Card>
  );
}

function Stat({ label, value, suffix }: { label: string; value: number | undefined; suffix?: string }) {
  return (
    <div>
      <dt className="text-slate-400">{label}</dt>
      <dd className="font-medium text-slate-800">
        {value != null ? `${suffix === "h" ? value.toFixed(1) : value}${suffix ?? ""}` : "—"}
      </dd>
    </div>
  );
}
