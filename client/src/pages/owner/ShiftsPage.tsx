import { useEffect, useState, type FormEvent } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Select } from "@/components/ui/Select";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Badge } from "@/components/ui/Badge";
import { Alert } from "@/components/ui/Alert";
import { shiftApi } from "@/api/shiftApi";
import { locationApi } from "@/api/locationApi";
import { departmentApi } from "@/api/departmentApi";
import { employeeApi } from "@/api/employeeApi";
import { extractErrorMessage } from "@/api/client";
import type { Shift } from "@/types/schedule";
import type { Department, Employee, Location } from "@/types/workforce";

const EMPTY_FORM = {
  locationId: "",
  departmentId: "",
  employeeId: "",
  startsAt: "",
  endsAt: "",
  notes: ""
};

function formatDateTime(value: string) {
  return new Date(value).toLocaleString(undefined, {
    weekday: "short",
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });
}

export function ShiftsPage() {
  const [shifts, setShifts] = useState<Shift[] | null>(null);
  const [locations, setLocations] = useState<Location[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function refresh() {
    Promise.all([shiftApi.list(), locationApi.list(), departmentApi.list(), employeeApi.list()])
      .then(([shiftList, locationList, departmentList, employeeList]) => {
        setShifts(shiftList);
        setLocations(locationList);
        setDepartments(departmentList);
        setEmployees(employeeList);
      })
      .catch(() => setLoadError("Couldn't load shifts."));
  }

  useEffect(refresh, []);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setFormError(null);
    setIsSubmitting(true);
    try {
      await shiftApi.create({
        locationId: Number(form.locationId),
        departmentId: form.departmentId ? Number(form.departmentId) : null,
        employeeId: form.employeeId ? Number(form.employeeId) : null,
        startsAt: new Date(form.startsAt).toISOString(),
        endsAt: new Date(form.endsAt).toISOString(),
        notes: form.notes || undefined
      });
      setIsModalOpen(false);
      setForm(EMPTY_FORM);
      refresh();
    } catch (err) {
      setFormError(extractErrorMessage(err));
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handlePublish(id: number) {
    await shiftApi.publish(id);
    refresh();
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-slate-900">Shifts</h1>
          <p className="text-sm text-slate-500">Create shifts, assign employees, and publish the rota.</p>
        </div>
        <Button onClick={() => setIsModalOpen(true)} disabled={locations.length === 0}>
          Add shift
        </Button>
      </div>

      {loadError && <Alert tone="error">{loadError}</Alert>}
      {locations.length === 0 && shifts && (
        <Alert tone="info">Add a location first before creating shifts.</Alert>
      )}

      {!shifts ? (
        <Spinner />
      ) : shifts.length === 0 ? (
        <EmptyState
          title="No shifts yet"
          description="Create your first shift and assign it to an employee."
        />
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-4 py-3">When</th>
                <th className="px-4 py-3">Location</th>
                <th className="px-4 py-3">Employee</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3" />
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {shifts.map((shift) => (
                <tr key={shift.id}>
                  <td className="px-4 py-3 text-slate-700">
                    {formatDateTime(shift.startsAt)} – {formatDateTime(shift.endsAt)}
                  </td>
                  <td className="px-4 py-3 text-slate-500">{shift.locationName}</td>
                  <td className="px-4 py-3 text-slate-500">{shift.employeeName ?? "Unassigned"}</td>
                  <td className="px-4 py-3">
                    <Badge tone={shift.status === "PUBLISHED" ? "success" : "neutral"}>{shift.status}</Badge>
                  </td>
                  <td className="px-4 py-3 text-right">
                    {shift.status === "DRAFT" && (
                      <Button variant="secondary" onClick={() => handlePublish(shift.id)}>
                        Publish
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal isOpen={isModalOpen} title="Add shift" onClose={() => setIsModalOpen(false)}>
        {formError && (
          <div className="mb-4">
            <Alert tone="error">{formError}</Alert>
          </div>
        )}
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <Select
            label="Location"
            required
            value={form.locationId}
            onChange={(e) => setForm({ ...form, locationId: e.target.value })}
          >
            <option value="">Select a location</option>
            {locations.map((location) => (
              <option key={location.id} value={location.id}>
                {location.name}
              </option>
            ))}
          </Select>
          <Select
            label="Department (optional)"
            value={form.departmentId}
            onChange={(e) => setForm({ ...form, departmentId: e.target.value })}
          >
            <option value="">Unassigned</option>
            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </Select>
          <Select
            label="Employee (optional)"
            value={form.employeeId}
            onChange={(e) => setForm({ ...form, employeeId: e.target.value })}
          >
            <option value="">Unassigned</option>
            {employees.map((employee) => (
              <option key={employee.id} value={employee.id}>
                {employee.fullName}
              </option>
            ))}
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Starts at"
              type="datetime-local"
              required
              value={form.startsAt}
              onChange={(e) => setForm({ ...form, startsAt: e.target.value })}
            />
            <Input
              label="Ends at"
              type="datetime-local"
              required
              value={form.endsAt}
              onChange={(e) => setForm({ ...form, endsAt: e.target.value })}
            />
          </div>
          <Input
            label="Notes (optional)"
            value={form.notes}
            onChange={(e) => setForm({ ...form, notes: e.target.value })}
          />
          <div className="mt-2 flex justify-end gap-2">
            <Button type="button" variant="secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Save shift
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
