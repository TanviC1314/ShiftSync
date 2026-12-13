import { useEffect, useState, type FormEvent } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Select } from "@/components/ui/Select";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Alert } from "@/components/ui/Alert";
import { departmentApi } from "@/api/departmentApi";
import { locationApi } from "@/api/locationApi";
import { extractErrorMessage } from "@/api/client";
import type { Department, Location } from "@/types/workforce";

export function DepartmentsPage() {
  const [departments, setDepartments] = useState<Department[] | null>(null);
  const [locations, setLocations] = useState<Location[]>([]);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [name, setName] = useState("");
  const [locationId, setLocationId] = useState<string>("");
  const [formError, setFormError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function refresh() {
    Promise.all([departmentApi.list(), locationApi.list()])
      .then(([departmentList, locationList]) => {
        setDepartments(departmentList);
        setLocations(locationList);
      })
      .catch(() => setLoadError("Couldn't load departments."));
  }

  useEffect(refresh, []);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setFormError(null);
    setIsSubmitting(true);
    try {
      await departmentApi.create({
        name,
        locationId: locationId ? Number(locationId) : null
      });
      setIsModalOpen(false);
      setName("");
      setLocationId("");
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
          <h1 className="text-xl font-bold text-slate-900">Departments</h1>
          <p className="text-sm text-slate-500">Group employees by function, like Kitchen or Front of House.</p>
        </div>
        <Button onClick={() => setIsModalOpen(true)}>Add department</Button>
      </div>

      {loadError && <Alert tone="error">{loadError}</Alert>}

      {!departments ? (
        <Spinner />
      ) : departments.length === 0 ? (
        <EmptyState
          title="No departments yet"
          description="Create departments to organize shifts and reporting."
          action={<Button onClick={() => setIsModalOpen(true)}>Add department</Button>}
        />
      ) : (
        <div className="overflow-hidden rounded-xl border border-slate-200 bg-white">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Location</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {departments.map((department) => (
                <tr key={department.id}>
                  <td className="px-4 py-3 font-medium text-slate-800">{department.name}</td>
                  <td className="px-4 py-3 text-slate-500">{department.locationName ?? "All locations"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal isOpen={isModalOpen} title="Add department" onClose={() => setIsModalOpen(false)}>
        {formError && (
          <div className="mb-4">
            <Alert tone="error">{formError}</Alert>
          </div>
        )}
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <Input label="Name" required value={name} onChange={(e) => setName(e.target.value)} />
          <Select
            label="Location (optional)"
            value={locationId}
            onChange={(e) => setLocationId(e.target.value)}
          >
            <option value="">All locations</option>
            {locations.map((location) => (
              <option key={location.id} value={location.id}>
                {location.name}
              </option>
            ))}
          </Select>
          <div className="mt-2 flex justify-end gap-2">
            <Button type="button" variant="secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Save department
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
