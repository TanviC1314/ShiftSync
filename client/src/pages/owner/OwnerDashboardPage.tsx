import { useEffect, useState } from "react";
import { Card } from "@/components/ui/Card";
import { Spinner } from "@/components/ui/Spinner";
import { employeeApi } from "@/api/employeeApi";
import { locationApi } from "@/api/locationApi";
import { departmentApi } from "@/api/departmentApi";
import { useAuth } from "@/context/AuthContext";

export function OwnerDashboardPage() {
  const { session } = useAuth();
  const [counts, setCounts] = useState<{ employees: number; locations: number; departments: number } | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let isMounted = true;
    Promise.all([employeeApi.list(), locationApi.list(), departmentApi.list()])
      .then(([employees, locations, departments]) => {
        if (!isMounted) return;
        setCounts({ employees: employees.length, locations: locations.length, departments: departments.length });
      })
      .catch(() => {
        if (isMounted) setError("Couldn't load your workforce overview. Please refresh.");
      });
    return () => {
      isMounted = false;
    };
  }, []);

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h1 className="text-xl font-bold text-slate-900">Welcome back, {session?.fullName?.split(" ")[0]}</h1>
        <p className="text-sm text-slate-500">Here's what's happening at {session?.businessName}.</p>
      </div>

      {error && <p className="text-sm text-red-600">{error}</p>}

      {!counts && !error ? (
        <Spinner />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <Card title="Employees">
            <p className="text-3xl font-bold text-slate-900">{counts?.employees ?? "—"}</p>
            <p className="text-xs text-slate-500">Total staff on your roster</p>
          </Card>
          <Card title="Locations">
            <p className="text-3xl font-bold text-slate-900">{counts?.locations ?? "—"}</p>
            <p className="text-xs text-slate-500">Active business locations</p>
          </Card>
          <Card title="Departments">
            <p className="text-3xl font-bold text-slate-900">{counts?.departments ?? "—"}</p>
            <p className="text-xs text-slate-500">Departments across your business</p>
          </Card>
        </div>
      )}

      <Card title="What's next">
        <p className="text-sm text-slate-600">
          Shift scheduling, attendance tracking and analytics land in the upcoming chunks. For now, add your
          locations, departments and employees to get your business ready.
        </p>
      </Card>
    </div>
  );
}
