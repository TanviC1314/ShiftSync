import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Spinner } from "@/components/ui/Spinner";
import { Alert } from "@/components/ui/Alert";
import { ClockWidget } from "@/components/ClockWidget";
import { employeeApi } from "@/api/employeeApi";
import { useAuth } from "@/context/AuthContext";
import type { Employee } from "@/types/workforce";

export function StaffDashboardPage() {
  const { session } = useAuth();
  const [profile, setProfile] = useState<Employee | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    employeeApi
      .me()
      .then(setProfile)
      .catch(() => setError("Couldn't load your profile."));
  }, []);

  return (
    <div className="flex flex-col gap-5">
      <div>
        <h1 className="text-xl font-bold text-slate-900">Hi {session?.fullName?.split(" ")[0]} 👋</h1>
        <p className="text-sm text-slate-500">{session?.businessName}</p>
      </div>

      {error && <Alert tone="error">{error}</Alert>}

      <ClockWidget />

      {!profile && !error ? (
        <Spinner />
      ) : (
        profile && (
          <Card title="Your details">
            <dl className="grid grid-cols-2 gap-3 text-sm">
              <div>
                <dt className="text-slate-400">Location</dt>
                <dd className="font-medium text-slate-800">{profile.locationName ?? "Unassigned"}</dd>
              </div>
              <div>
                <dt className="text-slate-400">Department</dt>
                <dd className="font-medium text-slate-800">{profile.departmentName ?? "Unassigned"}</dd>
              </div>
              <div>
                <dt className="text-slate-400">Contracted hours</dt>
                <dd className="font-medium text-slate-800">
                  {profile.weeklyContractedHours != null ? `${profile.weeklyContractedHours}h / week` : "—"}
                </dd>
              </div>
              <div>
                <dt className="text-slate-400">Contract type</dt>
                <dd className="font-medium text-slate-800">{profile.contractType ?? "—"}</dd>
              </div>
            </dl>
          </Card>
        )
      )}

      <Card title="Coming soon">
        <p className="text-sm text-slate-600">
          Your upcoming shifts, availability form, swap requests and clock in/out will appear here as soon as
          scheduling and attendance land in the next development chunks.
        </p>
      </Card>
    </div>
  );
}
