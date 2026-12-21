import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Alert } from "@/components/ui/Alert";
import { shiftApi } from "@/api/shiftApi";
import type { Shift } from "@/types/schedule";

function formatDateTime(value: string) {
  return new Date(value).toLocaleString(undefined, {
    weekday: "short",
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });
}

export function StaffSchedulePage() {
  const [shifts, setShifts] = useState<Shift[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    shiftApi
      .mine()
      .then(setShifts)
      .catch(() => setError("Couldn't load your schedule."));
  }, []);

  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-xl font-bold text-slate-900">Your schedule</h1>

      {error && <Alert tone="error">{error}</Alert>}

      {!shifts && !error ? (
        <Spinner />
      ) : shifts && shifts.length === 0 ? (
        <EmptyState title="No shifts yet" description="Your manager hasn't assigned you any shifts yet." />
      ) : (
        shifts?.map((shift) => (
          <Card key={shift.id}>
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-slate-800">
                  {formatDateTime(shift.startsAt)} – {formatDateTime(shift.endsAt)}
                </p>
                <p className="text-sm text-slate-500">
                  {shift.locationName}
                  {shift.departmentName ? ` · ${shift.departmentName}` : ""}
                </p>
              </div>
              <Badge tone={shift.status === "PUBLISHED" ? "success" : "neutral"}>{shift.status}</Badge>
            </div>
          </Card>
        ))
      )}
    </div>
  );
}
