import { useEffect, useState, type FormEvent } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Select } from "@/components/ui/Select";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Badge } from "@/components/ui/Badge";
import { Alert } from "@/components/ui/Alert";
import { employeeApi } from "@/api/employeeApi";
import { locationApi } from "@/api/locationApi";
import { departmentApi } from "@/api/departmentApi";
import { extractErrorMessage } from "@/api/client";
import type { ContractType, Department, Employee, Location } from "@/types/workforce";
import type { RoleName } from "@/types/auth";

const EMPTY_FORM = {
  fullName: "",
  email: "",
  phone: "",
  temporaryPassword: "",
  role: "STAFF" as RoleName,
  locationId: "",
  departmentId: "",
  contractType: "PART_TIME" as ContractType,
  weeklyContractedHours: "20",
  hourlyRate: ""
};

function roleTone(role: RoleName) {
  if (role === "OWNER") return "info" as const;
  if (role === "MANAGER") return "warning" as const;
  return "neutral" as const;
}

export function EmployeesPage() {
  const [employees, setEmployees] = useState<Employee[] | null>(null);
  const [locations, setLocations] = useState<Location[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function refresh() {
    Promise.all([employeeApi.list(), locationApi.list(), departmentApi.list()])
      .then(([employeeList, locationList, departmentList]) => {
        setEmployees(employeeList);
        setLocations(locationList);
        setDepartments(departmentList);
      })
      .catch(() => setLoadError("Couldn't load employees."));
  }

  useEffect(refresh, []);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setFormError(null);
    setIsSubmitting(true);
    try {
      await employeeApi.create({
        fullName: form.fullName,
        email: form.email,
        phone: form.phone || undefined,
        temporaryPassword: form.temporaryPassword,
        role: form.role,
        locationId: form.locationId ? Number(form.locationId) : null,
        departmentId: form.departmentId ? Number(form.departmentId) : null,
        contractType: form.contractType,
        weeklyContractedHours: Number(form.weeklyContractedHours),
        hourlyRate: form.hourlyRate ? Number(form.hourlyRate) : undefined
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

  return (
    <div className="flex flex-col gap-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-bold text-slate-900">Employees</h1>
          <p className="text-sm text-slate-500">Add staff, assign roles and set their contracted hours.</p>
        </div>
        <Button onClick={() => setIsModalOpen(true)}>Add employee</Button>
      </div>

      {loadError && <Alert tone="error">{loadError}</Alert>}

      {!employees ? (
        <Spinner />
      ) : employees.length === 0 ? (
        <EmptyState
          title="No employees yet"
          description="Add your first employee to start building your team."
          action={<Button onClick={() => setIsModalOpen(true)}>Add employee</Button>}
        />
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Location</th>
                <th className="px-4 py-3">Department</th>
                <th className="px-4 py-3">Contract</th>
                <th className="px-4 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {employees.map((employee) => (
                <tr key={employee.id}>
                  <td className="px-4 py-3">
                    <p className="font-medium text-slate-800">{employee.fullName}</p>
                    <p className="text-xs text-slate-500">{employee.email}</p>
                  </td>
                  <td className="px-4 py-3">
                    <Badge tone={roleTone(employee.role)}>{employee.role}</Badge>
                  </td>
                  <td className="px-4 py-3 text-slate-500">{employee.locationName ?? "—"}</td>
                  <td className="px-4 py-3 text-slate-500">{employee.departmentName ?? "—"}</td>
                  <td className="px-4 py-3 text-slate-500">
                    {employee.weeklyContractedHours != null
                      ? `${employee.weeklyContractedHours}h/wk (${employee.contractType})`
                      : "—"}
                  </td>
                  <td className="px-4 py-3">
                    <Badge tone={employee.employmentStatus === "ACTIVE" ? "success" : "neutral"}>
                      {employee.employmentStatus}
                    </Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal isOpen={isModalOpen} title="Add employee" onClose={() => setIsModalOpen(false)}>
        {formError && (
          <div className="mb-4">
            <Alert tone="error">{formError}</Alert>
          </div>
        )}
        <form onSubmit={handleSubmit} className="flex max-h-[70vh] flex-col gap-4 overflow-y-auto pr-1">
          <Input
            label="Full name"
            required
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
          />
          <Input
            label="Email"
            type="email"
            required
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
          />
          <Input label="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <Input
            label="Temporary password"
            type="text"
            required
            minLength={8}
            helpText="Shared with the employee to log in for the first time."
            value={form.temporaryPassword}
            onChange={(e) => setForm({ ...form, temporaryPassword: e.target.value })}
          />
          <Select
            label="Role"
            value={form.role}
            onChange={(e) => setForm({ ...form, role: e.target.value as RoleName })}
          >
            <option value="STAFF">Staff</option>
            <option value="MANAGER">Manager</option>
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Select
              label="Location"
              value={form.locationId}
              onChange={(e) => setForm({ ...form, locationId: e.target.value })}
            >
              <option value="">Unassigned</option>
              {locations.map((location) => (
                <option key={location.id} value={location.id}>
                  {location.name}
                </option>
              ))}
            </Select>
            <Select
              label="Department"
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
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Select
              label="Contract type"
              value={form.contractType}
              onChange={(e) => setForm({ ...form, contractType: e.target.value as ContractType })}
            >
              <option value="FULL_TIME">Full time</option>
              <option value="PART_TIME">Part time</option>
              <option value="CASUAL">Casual</option>
            </Select>
            <Input
              label="Contracted hours / week"
              type="number"
              min={1}
              max={80}
              required
              value={form.weeklyContractedHours}
              onChange={(e) => setForm({ ...form, weeklyContractedHours: e.target.value })}
            />
          </div>
          <Input
            label="Hourly rate (optional)"
            type="number"
            min={0}
            step="0.01"
            value={form.hourlyRate}
            onChange={(e) => setForm({ ...form, hourlyRate: e.target.value })}
          />
          <div className="mt-2 flex justify-end gap-2">
            <Button type="button" variant="secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Add employee
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
