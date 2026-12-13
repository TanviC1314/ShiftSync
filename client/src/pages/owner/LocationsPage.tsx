import { useEffect, useState, type FormEvent } from "react";
import { Card } from "@/components/ui/Card";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { EmptyState } from "@/components/ui/EmptyState";
import { Alert } from "@/components/ui/Alert";
import { locationApi } from "@/api/locationApi";
import { extractErrorMessage } from "@/api/client";
import type { Location } from "@/types/workforce";

const EMPTY_FORM = { name: "", address: "", timezone: "" };

export function LocationsPage() {
  const [locations, setLocations] = useState<Location[] | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function refresh() {
    locationApi
      .list()
      .then(setLocations)
      .catch(() => setLoadError("Couldn't load locations."));
  }

  useEffect(refresh, []);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setFormError(null);
    setIsSubmitting(true);
    try {
      await locationApi.create({
        name: form.name,
        address: form.address || undefined,
        timezone: form.timezone || undefined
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
          <h1 className="text-xl font-bold text-slate-900">Locations</h1>
          <p className="text-sm text-slate-500">Every branch or site your business operates from.</p>
        </div>
        <Button onClick={() => setIsModalOpen(true)}>Add location</Button>
      </div>

      {loadError && <Alert tone="error">{loadError}</Alert>}

      {!locations ? (
        <Spinner />
      ) : locations.length === 0 ? (
        <EmptyState
          title="No locations yet"
          description="Add your first location to start organizing departments and shifts."
          action={<Button onClick={() => setIsModalOpen(true)}>Add location</Button>}
        />
      ) : (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {locations.map((location) => (
            <Card key={location.id} title={location.name}>
              <p className="text-sm text-slate-600">{location.address || "No address set"}</p>
              <p className="mt-2 text-xs text-slate-400">Timezone: {location.timezone}</p>
            </Card>
          ))}
        </div>
      )}

      <Modal isOpen={isModalOpen} title="Add location" onClose={() => setIsModalOpen(false)}>
        {formError && (
          <div className="mb-4">
            <Alert tone="error">{formError}</Alert>
          </div>
        )}
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <Input
            label="Name"
            required
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
          />
          <Input
            label="Address"
            value={form.address}
            onChange={(e) => setForm({ ...form, address: e.target.value })}
          />
          <Input
            label="Timezone (optional)"
            placeholder="e.g. Europe/London"
            value={form.timezone}
            onChange={(e) => setForm({ ...form, timezone: e.target.value })}
          />
          <div className="mt-2 flex justify-end gap-2">
            <Button type="button" variant="secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Save location
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
